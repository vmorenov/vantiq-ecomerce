package com.vantiq.ecommerce.modules.bff.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vantiq.ecommerce.modules.payments.dto.PaymentConfirmRequest;
import com.vantiq.ecommerce.modules.payments.dto.PaymentConfirmResponse;
import com.vantiq.ecommerce.modules.payments.service.PaymentService;

import jakarta.validation.Valid;

@RestController
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/api/payments/confirm")
    public PaymentConfirmResponse confirm(@Valid @RequestBody PaymentConfirmRequest request) {
        return paymentService.confirm(request.token());
    }

    @GetMapping("/api/payments/return")
    public PaymentConfirmResponse webpayReturn(@RequestParam("token_ws") String token) {
        return paymentService.confirm(token);
    }

    @PostMapping("/api/payments/return")
    public PaymentConfirmResponse webpayReturnPost(@RequestParam("token_ws") String token) {
        return paymentService.confirm(token);
    }
}
