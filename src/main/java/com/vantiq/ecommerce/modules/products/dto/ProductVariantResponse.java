package com.vantiq.ecommerce.modules.products.dto;

import java.math.BigDecimal;

public record ProductVariantResponse(
        String id,
        String productId,
        String name,
        String value,
        String sku,
        BigDecimal priceDelta,
        int stock,
        boolean active
) {
}
