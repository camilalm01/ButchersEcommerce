package com.ecommerce.auth_service.service;


import com.ecommerce.auth_service.model.RefreshToken;
import com.ecommerce.auth_service.model.User;
import com.ecommerce.auth_service.repository.RefreshTokenRepository;

import org.springframework.stereotype.Service;


import java.time.LocalDateTime;
import java.util.UUID;



@Service
public class RefreshTokenService {

    private final RefreshTokenRepository repository;

    public RefreshTokenService(
            RefreshTokenRepository repository
    ){
        this.repository = repository;

    }

    public RefreshToken create(User user){
        System.out.println("CREANDO REFRESH TOKEN PARA: "
        + user.getEmail());

        RefreshToken refreshToken =
                RefreshToken.builder()

                .user(user)

                .token(
                    UUID.randomUUID()
                    .toString()
                )

                .expiresAt(
                    LocalDateTime.now()
                    .plusDays(7)
                )

                .revoked(false)

                .createdAt(
                    LocalDateTime.now()
                )
                .build();
                System.out.println("TOKEN GENERADO: "+ refreshToken.getToken());

        return repository.save(refreshToken);

    }

    public RefreshToken validate(
            String token
    ){

        RefreshToken refreshToken =
                repository.findByToken(token)
                .orElseThrow(
                    () -> 
                    new RuntimeException(
                    "Refresh token inválido"
                    )
                );

        if(refreshToken.isRevoked()){

            throw new RuntimeException(
                "Refresh token revocado"
            );

        }

        if(refreshToken.getExpiresAt()
                .isBefore(LocalDateTime.now())){

            throw new RuntimeException(
                "Refresh token expirado"
            );

        }
        return refreshToken;

    }

    public void revoke(
            RefreshToken token
    ){
        token.setRevoked(true);
        repository.save(token);

    }
    public RefreshToken rotate(
            RefreshToken oldToken
    ){
        oldToken.setRevoked(true);
        repository.save(oldToken);
        return create(
                oldToken.getUser()
        );

    }

}