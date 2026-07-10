package com.ecommerce.auth_service.security;


import com.ecommerce.auth_service.model.User;
import com.ecommerce.auth_service.repository.UserRepository;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;


@Service
public class CustomUserDetailsService 
        implements UserDetailsService {


    private final UserRepository userRepository;


    public CustomUserDetailsService(
            UserRepository userRepository) {

        this.userRepository = userRepository;
    }



    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {


        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                    () -> new UsernameNotFoundException(
                        "Usuario no encontrado"
                    )
                );


        return new CustomUserDetails(user);
    }
}