package com.vantiq.ecommerce.modules.bff.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.vantiq.ecommerce.modules.auth.service.AuthService;
import com.vantiq.ecommerce.modules.checkout.dto.CheckoutRequest;
import com.vantiq.ecommerce.modules.checkout.dto.CheckoutResponse;
import com.vantiq.ecommerce.modules.checkout.service.CheckoutService;

import jakarta.validation.Valid;

@RestController
public class CheckoutController {

    private final AuthService authService;
    private final CheckoutService checkoutService;

    public CheckoutController(AuthService authService, CheckoutService checkoutService) {
        this.authService = authService;
        this.checkoutService = checkoutService;
    }

    @PostMapping("/api/checkout")
    public CheckoutResponse checkout(@RequestHeader(name = "Authorization", required = false) String authorization,
                                     @Valid @RequestBody CheckoutRequest request) {
        return checkoutService.checkout(authService.requireUser(authorization), request);
    }
}

