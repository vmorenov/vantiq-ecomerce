package com.vantiq.ecommerce.modules.auth.dto;

public record PasswordRecoveryResponse(
        String message,
        String resetToken
) {
}

