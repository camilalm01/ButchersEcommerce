package com.ecommerce.auth_service.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import com.ecommerce.auth_service.security.JwtService;
import com.ecommerce.auth_service.dto.RegisterRequest;
import com.ecommerce.auth_service.model.Role;
import com.ecommerce.auth_service.model.User;
import com.ecommerce.auth_service.repository.UserRepository;
import com.ecommerce.auth_service.dto.AuthResult;
import com.ecommerce.auth_service.model.RefreshToken;
import com.ecommerce.auth_service.repository.RoleRepository;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Set;


@Service
public class AuthService {


    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    private final AuditService auditService;
    private final RefreshTokenService refreshTokenService;


   public AuthService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        RoleRepository roleRepository,
        AuthenticationManager authenticationManager,
        JwtService jwtService,
        AuditService auditService,
        RefreshTokenService refreshTokenService
    ){

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.auditService = auditService;
        this.refreshTokenService = refreshTokenService;

    }

    public void register(RegisterRequest request){

        if(userRepository.existsByEmail(request.email())){

            throw new RuntimeException(
                    "El correo ya está registrado"
            );
        }

        Role clienteRole =
            roleRepository.findByName("CLIENTE")
            .orElseThrow(
                () -> new RuntimeException(
                    "Rol CLIENTE no encontrado"
                )
            );

        User user = User.builder()
                .email(request.email())
                .password(
                    passwordEncoder.encode(
                        request.password()
                    )
                )
                .enabled(true)
                .failedAttempts(0)
                .roles(
                    java.util.Set.of(clienteRole)
                )
                .createdAt(LocalDateTime.now())
                .build();
        userRepository.save(user);

    }

    public AuthResult login(
        String email,
        String password,
        HttpServletRequest request
    ){

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                    () -> new BadCredentialsException(
                        "Credenciales inválidas"
                    )
                );

        if(isAccountLocked(user)){
            throw new BadCredentialsException(
                    "Cuenta temporalmente bloqueada"
            );

        }

        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        password
                )
            );
            resetFailedAttempts(user);

            auditService.save(user,"LOGIN_SUCCESS",request.getRemoteAddr());

            String accessToken =
                    jwtService.generateToken(email);

            RefreshToken refreshToken =
                    refreshTokenService.create(user);

            return new AuthResult(
                    accessToken,
                    refreshToken.getToken()
            );
        } catch(Exception e){

            increaseFailedAttempts(user);
            auditService.save(user,"LOGIN_FAILED",request.getRemoteAddr());
            throw new BadCredentialsException( "Credenciales inválidas");

        }

    }

    private boolean isAccountLocked(User user){

        if(!user.isAccountLocked()){
            return false;
        }

        if(user.getLockedUntil() != null &&
        user.getLockedUntil().isBefore(LocalDateTime.now())){

            user.setAccountLocked(false);
            user.setFailedAttempts(0);
            user.setLockedUntil(null);

            userRepository.save(user);

            return false;
        }
        return true;
    }

    //Manejo de intentos fallidos
    private void increaseFailedAttempts(User user){

    int attempts = user.getFailedAttempts()+1;
    user.setFailedAttempts(attempts);

    if(attempts >= 5){

        user.setAccountLocked(true);
        user.setLockedUntil(
            LocalDateTime.now()
            .plusMinutes(15)
        );

        auditService.save(user,"ACCOUNT_LOCKED",null);
    }
    userRepository.save(user);
    }
    
    private void resetFailedAttempts(User user){
        user.setFailedAttempts(0);
        user.setAccountLocked(false);
        user.setLockedUntil(null);
        userRepository.save(user);
    }

    public AuthResult refresh(String token){

        RefreshToken refreshToken =
                refreshTokenService.validate(token);
        RefreshToken newRefreshToken =
                refreshTokenService.rotate(refreshToken);

        User user =
                refreshToken.getUser();

        String accessToken =
                jwtService.generateToken(
                        user.getEmail()
                );
        return new AuthResult(
                accessToken,
                newRefreshToken.getToken()
        );
    }

    public void logout(String token){
        RefreshToken refreshToken =
                refreshTokenService.validate(token);
        refreshTokenService.revoke(refreshToken);

    }

}