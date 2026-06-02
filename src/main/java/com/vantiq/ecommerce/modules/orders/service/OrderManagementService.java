package com.vantiq.ecommerce.modules.orders.service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vantiq.ecommerce.modules.orders.OrderStatus;
import com.vantiq.ecommerce.modules.orders.dto.OrderItemResponse;
import com.vantiq.ecommerce.modules.orders.dto.OrderResponse;
import com.vantiq.ecommerce.modules.orders.dto.OrderStatusUpdateRequest;
import com.vantiq.ecommerce.modules.orders.entity.Order;
import com.vantiq.ecommerce.modules.orders.repository.OrderRepository;
import com.vantiq.ecommerce.modules.tenants.service.TenantService;
import com.vantiq.ecommerce.modules.users.entity.AppUser;
import com.vantiq.ecommerce.shared.exception.BusinessException;

@Service
public class OrderManagementService {

    private static final Set<OrderStatus> OPERATOR_STATUSES = Set.of(
            OrderStatus.PREPARING,
            OrderStatus.DISPATCHED,
            OrderStatus.DELIVERED,
            OrderStatus.CANCELLED
    );

    private final OrderRepository orderRepository;
    private final TenantService tenantService;

    public OrderManagementService(OrderRepository orderRepository, TenantService tenantService) {
        this.orderRepository = orderRepository;
        this.tenantService = tenantService;
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findCurrentUserOrders(AppUser user) {
        var tenantId = tenantService.getCurrentTenant().getId();
        return orderRepository.findByTenantIdAndUserIdOrderByCreatedAtDesc(tenantId, user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public OrderResponse updateStatus(UUID orderId, OrderStatusUpdateRequest request) {
        if (!OPERATOR_STATUSES.contains(request.status())) {
            throw new BusinessException("ORDER_STATUS_NOT_ALLOWED", "Estado de pedido no permitido para gestion manual", HttpStatus.BAD_REQUEST);
        }
        var tenantId = tenantService.getCurrentTenant().getId();
        Order order = orderRepository.findById(orderId)
                .filter(candidate -> candidate.getUser().getTenant().getId().equals(tenantId))
                .orElseThrow(() -> new BusinessException("ORDER_NOT_FOUND", "Pedido no encontrado", HttpStatus.NOT_FOUND));
        order.updateStatus(request.status());
        return toResponse(orderRepository.save(order));
    }

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getId().toString(),
                order.getOrderNumber(),
                order.getUser().getEmail(),
                order.getCustomerName(),
                order.getCustomerRut(),
                order.getCustomerPhone(),
                order.getShippingMethod(),
                order.getShippingAddress(),
                order.getStatus().name(),
                order.getTotal(),
                order.getCreatedAt(),
                order.getItems().stream()
                        .map(item -> new OrderItemResponse(item.getProductName(), item.getSku(), item.getUnitPrice(),
                                item.getQuantity(), item.getLineTotal()))
                        .toList()
        );
    }
}
