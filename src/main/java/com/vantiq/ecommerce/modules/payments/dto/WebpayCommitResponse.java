package com.vantiq.ecommerce.modules.payments.dto;

import java.math.BigDecimal;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WebpayCommitResponse(
        String vci,
        BigDecimal amount,
        String status,
        @JsonProperty("buy_order") String buyOrder,
        @JsonProperty("session_id") String sessionId,
        @JsonProperty("card_detail") Map<String, String> cardDetail,
        @JsonProperty("accounting_date") String accountingDate,
        @JsonProperty("transaction_date") String transactionDate,
        @JsonProperty("authorization_code") String authorizationCode,
        @JsonProperty("payment_type_code") String paymentTypeCode,
        @JsonProperty("response_code") Integer responseCode,
        @JsonProperty("installments_number") Integer installmentsNumber
) {
}

