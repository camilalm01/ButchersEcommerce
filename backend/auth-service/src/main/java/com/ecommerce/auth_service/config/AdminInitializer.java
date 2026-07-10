package com.ecommerce.auth_service.config;


import com.ecommerce.auth_service.model.Role;
import com.ecommerce.auth_service.model.User;
import com.ecommerce.auth_service.repository.RoleRepository;
import com.ecommerce.auth_service.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;


import java.time.LocalDateTime;
import java.util.Set;



@Component
public class AdminInitializer implements CommandLineRunner {


    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;


    private final String adminEmail;
    private final String adminPassword;


    public AdminInitializer(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder
    ){

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;


        this.adminEmail =
                System.getenv("ADMIN_EMAIL");

        this.adminPassword =
                System.getenv("ADMIN_PASSWORD");

    }

    @Override
    public void run(String... args){

        if(adminEmail == null || adminPassword == null){

            System.out.println(
                "Variables ADMIN no configuradas"
            );

            return;
        }

        if(userRepository.existsByEmail(adminEmail)){

            System.out.println(
                "Administrador ya existe"
            );

            return;
        }


        Role adminRole =
                roleRepository.findByName(
                    "ADMINISTRADOR"
                )
                .orElseThrow(
                    () -> new RuntimeException(
                    "No existe rol ADMINISTRADOR"
                    )
                );


        User admin =
                User.builder()
                .email(adminEmail)
                .password(
                    passwordEncoder.encode(
                        adminPassword
                    )
                )
                .enabled(true)
                .failedAttempts(0)
                .createdAt(LocalDateTime.now())
                .roles(
                    Set.of(adminRole)
                )
                .build();

        userRepository.save(admin);

        System.out.println(
            "Administrador creado correctamente"
        );

    }

}