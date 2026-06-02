package com.vantiq.ecommerce.modules.checkout.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CheckoutItemRequest(
        @NotBlank String productId,
        @Min(1) @Max(10) int quantity
) {
}

