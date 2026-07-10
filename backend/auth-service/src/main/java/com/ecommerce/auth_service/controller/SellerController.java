package com.ecommerce.auth_service.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SellerController {

    @GetMapping("/seller/test")
    @PreAuthorize("hasRole('VENDEDOR')")
    public String sellerTest() {
        return "Acceso autorizado a VENDEDOR";
    }
}