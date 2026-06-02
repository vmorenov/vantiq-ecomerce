package com.vantiq.ecommerce.modules.orders;

public enum OrderStatus {
    CREATED,
    PENDING_PAYMENT,
    PAID,
    PREPARING,
    DISPATCHED,
    DELIVERED,
    CANCELLED,
    FAILED
}
