package com.vantiq.ecommerce.modules.payments.dto;

public record PaymentConfirmResponse(
        String orderNumber,
        String status,
        String authorizationCode,
        String paymentTypeCode,
        String cardLastDigits
) {
}

