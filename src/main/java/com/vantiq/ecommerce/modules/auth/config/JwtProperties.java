package com.vantiq.ecommerce.modules.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "vantiq.security.jwt")
public record JwtProperties(
        String secret,
        long accessTokenSeconds,
        long refreshTokenSeconds,
        long passwordResetSeconds
) {
}

