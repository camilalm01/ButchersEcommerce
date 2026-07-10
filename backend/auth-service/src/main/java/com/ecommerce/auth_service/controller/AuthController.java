package com.ecommerce.auth_service.controller;


import com.ecommerce.auth_service.dto.RegisterRequest;
import com.ecommerce.auth_service.service.AuthService;
import com.ecommerce.auth_service.dto.LoginRequest;
import com.ecommerce.auth_service.dto.AuthResult;
import com.ecommerce.auth_service.security.CookieService;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Cookie;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CookieValue;


@RestController
@RequestMapping("/auth")
public class AuthController {


    private final AuthService authService;
    private final CookieService cookieService;



    public AuthController(AuthService authService, CookieService cookieService){

        this.authService = authService;
        this.cookieService = cookieService;

    }



    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterRequest request
    ){
        authService.register(request);
        return ResponseEntity.ok(
                "Usuario registrado correctamente"
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ){
        
        AuthResult authResult =
                authService.login(
                        request.email(),
                        request.password(),
                        httpRequest
                );
        httpResponse.addCookie(
                cookieService.createRefreshTokenCookie(
                        authResult.refreshToken()
                )
        );

        return ResponseEntity.ok(
                new AuthResult(
                        authResult.accessToken(),
                        authResult.refreshToken()
                )
        );

    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
        @CookieValue("refresh_token") String token,
        HttpServletResponse httpResponse

    ){
        AuthResult authResult =
        authService.refresh(token);

        httpResponse.addCookie(
                cookieService.createRefreshTokenCookie(
                        authResult.refreshToken()
                )
        );      

        return ResponseEntity.ok(
                new AuthResult(
                        authResult.accessToken(),
                        authResult.refreshToken()
                )
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
        @CookieValue("refresh_token") String token,
        HttpServletResponse response
    ){
        authService.logout(token);
        response.addCookie(
                cookieService.deleteRefreshTokenCookie()
        );

        return ResponseEntity.ok(
                "Sesión cerrada correctamente"
        );
     }


    


}