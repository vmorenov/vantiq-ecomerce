package com.vantiq.ecommerce.modules.products.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductRequest(
        @NotBlank String categoryId,
        @NotBlank @Size(max = 180) String name,
        @NotBlank @Size(max = 1000) String description,
        @NotBlank @Size(max = 80) String sku,
        @NotBlank @Size(max = 120) String brand,
        @NotNull @Positive BigDecimal price,
        @NotNull @PositiveOrZero Integer stock,
        @NotBlank String imageUrl,
        @Size(max = 180) String seoTitle,
        @Size(max = 300) String seoDescription,
        boolean active
) {
}
