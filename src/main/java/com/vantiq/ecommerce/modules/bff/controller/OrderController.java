package com.vantiq.ecommerce.modules.bff.controller;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.vantiq.ecommerce.modules.auth.service.AuthService;
import com.vantiq.ecommerce.modules.orders.dto.OrderResponse;
import com.vantiq.ecommerce.modules.orders.dto.OrderStatusUpdateRequest;
import com.vantiq.ecommerce.modules.orders.service.OrderManagementService;
import com.vantiq.ecommerce.shared.response.ItemsResponse;

import jakarta.validation.Valid;

@RestController
public class OrderController {

    private final AuthService authService;
    private final OrderManagementService orderManagementService;

    public OrderController(AuthService authService, OrderManagementService orderManagementService) {
        this.authService = authService;
        this.orderManagementService = orderManagementService;
    }

    @GetMapping("/api/orders/me")
    public ItemsResponse<OrderResponse> myOrders(@RequestHeader(name = "Authorization", required = false) String authorization) {
        return new ItemsResponse<>(orderManagementService.findCurrentUserOrders(authService.requireUser(authorization)));
    }

    @PutMapping("/api/admin/orders/{id}/status")
    public OrderResponse updateStatus(@RequestHeader(name = "Authorization", required = false) String authorization,
                                      @PathVariable UUID id,
                                      @Valid @RequestBody OrderStatusUpdateRequest request) {
        authService.requireAdmin(authorization);
        return orderManagementService.updateStatus(id, request);
    }
}
