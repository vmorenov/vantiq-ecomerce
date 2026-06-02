package com.vantiq.ecommerce.modules.payments.dto;

import java.math.BigDecimal;

public record AccountingSummaryResponse(
        BigDecimal authorizedAmount,
        BigDecimal rejectedAmount,
        long authorizedPayments,
        long rejectedPayments
) {
}

