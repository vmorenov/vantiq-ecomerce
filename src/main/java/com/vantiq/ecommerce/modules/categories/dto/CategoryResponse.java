package com.vantiq.ecommerce.modules.categories.dto;

public record CategoryResponse(
        String id,
        String name,
        String description,
        boolean active
) {
}

