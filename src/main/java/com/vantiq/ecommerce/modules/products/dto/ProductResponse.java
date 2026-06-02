package com.vantiq.ecommerce.modules.products.dto;

import java.math.BigDecimal;

public record ProductResponse(
        String id,
        String categoryId,
        String name,
        String description,
        String sku,
        String brand,
        BigDecimal price,
        int stock,
        String imageUrl,
        String seoTitle,
        String seoDescription,
        boolean active
) {
}
