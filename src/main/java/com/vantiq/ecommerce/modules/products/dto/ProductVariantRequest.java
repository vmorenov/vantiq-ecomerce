package com.vantiq.ecommerce.modules.products.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductVariantRequest(
        @NotBlank @Size(max = 80) String name,
        @NotBlank @Size(max = 120) String value,
        @NotBlank @Size(max = 100) String sku,
        @NotNull BigDecimal priceDelta,
        @NotNull @PositiveOrZero Integer stock,
        boolean active
) {
}
