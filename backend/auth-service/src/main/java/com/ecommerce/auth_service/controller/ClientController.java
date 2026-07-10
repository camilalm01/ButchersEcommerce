package com.ecommerce.auth_service.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ClientController {

    @GetMapping("/client/test")
    @PreAuthorize("hasRole('CLIENTE')")
    public String clientTest() {
        return "Acceso autorizado a CLIENTE";
    }
}