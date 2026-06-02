package com.vantiq.ecommerce.modules.payments.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WebpayCreateRequest(
        @JsonProperty("buy_order") String buyOrder,
        @JsonProperty("session_id") String sessionId,
        BigDecimal amount,
        @JsonProperty("return_url") String returnUrl
) {
}

