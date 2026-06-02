package com.vantiq.ecommerce.modules.bff.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.vantiq.ecommerce.modules.auth.service.AuthService;
import com.vantiq.ecommerce.modules.orders.dto.SalesSummaryResponse;
import com.vantiq.ecommerce.modules.orders.service.OrderReportService;
import com.vantiq.ecommerce.modules.payments.dto.AccountingSummaryResponse;
import com.vantiq.ecommerce.modules.payments.service.PaymentService;

@RestController
public class AdminReportController {

    private final AuthService authService;
    private final OrderReportService orderReportService;
    private final PaymentService paymentService;

    public AdminReportController(AuthService authService, OrderReportService orderReportService, PaymentService paymentService) {
        this.authService = authService;
        this.orderReportService = orderReportService;
        this.paymentService = paymentService;
    }

    @GetMapping("/api/admin/sales")
    public SalesSummaryResponse sales(@RequestHeader(name = "Authorization", required = false) String authorization) {
        authService.requireAdmin(authorization);
        return orderReportService.salesSummary();
    }

    @GetMapping("/api/admin/sales/export")
    public ResponseEntity<String> exportSales(@RequestHeader(name = "Authorization", required = false) String authorization) {
        authService.requireAdmin(authorization);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=vantiq-sales.csv")
                .contentType(new MediaType("text", "csv"))
                .body(orderReportService.exportSalesCsv());
    }

    @GetMapping("/api/admin/payments/accounting-summary")
    public AccountingSummaryResponse accounting(@RequestHeader(name = "Authorization", required = false) String authorization) {
        authService.requireAdmin(authorization);
        return paymentService.accountingSummary();
    }
}
