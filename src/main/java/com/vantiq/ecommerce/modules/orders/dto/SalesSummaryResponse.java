package com.vantiq.ecommerce.modules.orders.dto;

import java.math.BigDecimal;
import java.util.List;

public record SalesSummaryResponse(
        BigDecimal totalPaidSales,
        BigDecimal todayPaidSales,
        BigDecimal monthPaidSales,
        BigDecimal averageTicket,
        long soldProducts,
        long totalOrders,
        List<OrderResponse> orders
) {
}
