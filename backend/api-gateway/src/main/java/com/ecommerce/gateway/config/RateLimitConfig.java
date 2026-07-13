package com.ecommerce.gateway.config;

import java.net.InetSocketAddress;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.*;
import reactor.core.publisher.Mono;

@Configuration
public class RateLimitConfig {
    @Bean
    KeyResolver ipKeyResolver() {
        return e -> {
            InetSocketAddress a = e.getRequest().getRemoteAddress();
            return Mono.just(a == null ? "unknown" : a.getAddress().getHostAddress());
        };
    }

    @Bean
    KeyResolver userKeyResolver() {
        return e -> e.getPrincipal().map(p -> p.getName()).defaultIfEmpty("anonymous");
    }
}
