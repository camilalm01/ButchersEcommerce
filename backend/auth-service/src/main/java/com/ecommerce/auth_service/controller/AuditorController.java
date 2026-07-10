package com.ecommerce.auth_service.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuditorController {

    @GetMapping("/auditor/test")
    @PreAuthorize("hasRole('AUDITOR')")
    public String auditorTest() {
        return "Acceso autorizado a AUDITOR";
    }
}