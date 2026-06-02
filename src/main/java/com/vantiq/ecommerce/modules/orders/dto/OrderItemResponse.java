package com.vantiq.ecommerce.modules.orders.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        String productName,
        String sku,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal lineTotal
) {
}

