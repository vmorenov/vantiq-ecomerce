package com.vantiq.ecommerce.modules.orders.dto;

import com.vantiq.ecommerce.modules.orders.OrderStatus;

import jakarta.validation.constraints.NotNull;

public record OrderStatusUpdateRequest(
        @NotNull OrderStatus status
) {
}
