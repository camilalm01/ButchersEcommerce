package com.ecommerce.auth_service.exception;


import java.time.LocalDateTime;

public record ErrorResponse(
        String message,
        LocalDateTime timestamp

) {}