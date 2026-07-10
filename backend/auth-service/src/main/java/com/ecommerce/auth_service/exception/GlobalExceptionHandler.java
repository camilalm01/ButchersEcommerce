package com.ecommerce.auth_service.exception;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import org.springframework.security.authentication.BadCredentialsException;


import java.time.LocalDateTime;



@RestControllerAdvice
public class GlobalExceptionHandler {



    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(
            BadCredentialsException ex
    ){

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(
                    new ErrorResponse(
                        ex.getMessage(),
                        LocalDateTime.now()
                    )
                );

    }




    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntime(
            RuntimeException ex
    ){

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(
                    new ErrorResponse(
                        ex.getMessage(),
                        LocalDateTime.now()
                    )
                );

    }

}