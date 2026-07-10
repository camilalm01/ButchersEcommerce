package com.ecommerce.auth_service.security;


import io.github.bucket4j.*;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class RateLimitFilter extends OncePerRequestFilter {


    private final Map<String, Bucket> buckets =
            new ConcurrentHashMap<>();



    private Bucket createBucket(){


        Bandwidth limit =
                Bandwidth.builder()
                .capacity(10)
                .refillGreedy(
                        10,
                        Duration.ofMinutes(1)
                )

                .build();

        return Bucket.builder()
                .addLimit(limit)
                .build();

    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    )
            throws ServletException, IOException {

        String ip =
                request.getRemoteAddr();

        Bucket bucket =
                buckets.computeIfAbsent(
                        ip,
                        key -> createBucket()
                );

        if(bucket.tryConsume(1)){

            filterChain.doFilter(
                    request,
                    response
            );

        }else{

            response.setStatus(
                    429
            );

            response.getWriter()
                    .write(
                    "Demasiadas solicitudes. Intente nuevamente."
                    );
        }

    }

}