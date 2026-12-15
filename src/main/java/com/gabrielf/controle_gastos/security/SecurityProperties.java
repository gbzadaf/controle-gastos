package com.gabrielf.controle_gastos.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security")
public record SecurityProperties(
        String username,
        String password,
        String jwtSecret,
        long jwtExpirationMinutes
) {
}
