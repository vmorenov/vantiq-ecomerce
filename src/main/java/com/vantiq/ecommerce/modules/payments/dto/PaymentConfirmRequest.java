package com.vantiq.ecommerce.modules.payments.dto;

import jakarta.validation.constraints.NotBlank;

public record PaymentConfirmRequest(@NotBlank String token) {
}

