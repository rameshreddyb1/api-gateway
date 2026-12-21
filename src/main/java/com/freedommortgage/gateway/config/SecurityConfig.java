package com.freedommortgage.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http) {

        return http

                // Disable CSRF for REST APIs
                .csrf(ServerHttpSecurity.CsrfSpec::disable)

                // Configure authorization
                .authorizeExchange(exchange -> exchange

                        // Public endpoints
                        .pathMatchers(
                                "/api/auth/login",
                                "/api/auth/register",
                                "/actuator/health"
                        ).permitAll()

                        // Everything else requires JWT
                        .anyExchange()
                        .authenticated()
                )

                // JWT validation
                .oauth2ResourceServer(
                        oauth2 -> oauth2.jwt()
                )

                .build();
    }
}