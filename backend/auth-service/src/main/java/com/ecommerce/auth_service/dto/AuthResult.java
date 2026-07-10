package com.ecommerce.auth_service.dto;


public record AuthResult(

        String accessToken,

        String refreshToken

) {}
