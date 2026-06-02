package com.vantiq.ecommerce.modules.checkout.dto;

public record CheckoutResponse(
        String orderId,
        String orderNumber,
        String paymentId,
        String provider,
        String redirectUrl,
        String token
) {
}

