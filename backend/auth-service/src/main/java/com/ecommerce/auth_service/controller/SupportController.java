package com.ecommerce.auth_service.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SupportController {

    @GetMapping("/support/test")
    @PreAuthorize("hasRole('SOPORTE')")
    public String supportTest() {
        return "Acceso autorizado a SOPORTE";
    }
}