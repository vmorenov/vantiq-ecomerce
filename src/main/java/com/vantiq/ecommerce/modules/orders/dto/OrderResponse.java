package com.vantiq.ecommerce.modules.orders.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        String id,
        String orderNumber,
        String customerEmail,
        String customerName,
        String customerRut,
        String customerPhone,
        String shippingMethod,
        String shippingAddress,
        String status,
        BigDecimal total,
        Instant createdAt,
        List<OrderItemResponse> items
) {
}
