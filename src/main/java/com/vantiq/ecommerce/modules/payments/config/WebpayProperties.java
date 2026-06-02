package com.vantiq.ecommerce.modules.payments.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "vantiq.payments.webpay")
public record WebpayProperties(
        String host,
        String commerceCode,
        String apiKey,
        String returnUrl
) {
}

