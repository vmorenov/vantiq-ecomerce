package com.vantiq.ecommerce.modules.orders.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vantiq.ecommerce.modules.orders.dto.OrderItemResponse;
import com.vantiq.ecommerce.modules.orders.dto.OrderResponse;
import com.vantiq.ecommerce.modules.orders.dto.SalesSummaryResponse;
import com.vantiq.ecommerce.modules.orders.entity.Order;
import com.vantiq.ecommerce.modules.orders.repository.OrderRepository;
import com.vantiq.ecommerce.modules.tenants.service.TenantService;

@Service
public class OrderReportService {

    private final OrderRepository orderRepository;
    private final TenantService tenantService;

    public OrderReportService(OrderRepository orderRepository, TenantService tenantService) {
        this.orderRepository = orderRepository;
        this.tenantService = tenantService;
    }

    @Transactional(readOnly = true)
    public SalesSummaryResponse salesSummary() {
        var tenantId = tenantService.getCurrentTenant().getId();
        List<Order> orderEntities = orderRepository.findByTenantIdOrderByCreatedAtDesc(tenantId);
        List<OrderResponse> orders = orderEntities.stream()
                .map(this::toResponse)
                .toList();
        List<Order> paidOrders = orderEntities.stream()
                .filter(order -> order.getStatus() == com.vantiq.ecommerce.modules.orders.OrderStatus.PAID)
                .toList();
        BigDecimal totalPaidSales = orderRepository.sumPaidSales(tenantId);
        return new SalesSummaryResponse(
                totalPaidSales,
                sumPaidSalesForDate(paidOrders, LocalDate.now()),
                sumPaidSalesForMonth(paidOrders, LocalDate.now()),
                averageTicket(totalPaidSales, paidOrders.size()),
                soldProducts(paidOrders),
                orderRepository.countByTenantId(tenantId),
                orders
        );
    }

    @Transactional(readOnly = true)
    public String exportSalesCsv() {
        var tenantId = tenantService.getCurrentTenant().getId();
        StringBuilder csv = new StringBuilder();
        csv.append("orderNumber,status,customerEmail,customerName,total,createdAt,items\n");
        orderRepository.findByTenantIdOrderByCreatedAtDesc(tenantId)
                .forEach(order -> csv.append(csv(order.getOrderNumber())).append(',')
                        .append(csv(order.getStatus().name())).append(',')
                        .append(csv(order.getUser().getEmail())).append(',')
                        .append(csv(order.getCustomerName())).append(',')
                        .append(order.getTotal()).append(',')
                        .append(csv(order.getCreatedAt().toString())).append(',')
                        .append(csv(order.getItems().stream()
                                .map(item -> item.getProductName() + " x" + item.getQuantity())
                                .collect(java.util.stream.Collectors.joining(" | "))))
                        .append('\n'));
        return csv.toString();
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

    private BigDecimal sumPaidSalesForDate(List<Order> paidOrders, LocalDate date) {
        return paidOrders.stream()
                .filter(order -> toLocalDate(order).isEqual(date))
                .map(Order::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumPaidSalesForMonth(List<Order> paidOrders, LocalDate date) {
        return paidOrders.stream()
                .filter(order -> {
                    LocalDate orderDate = toLocalDate(order);
                    return orderDate.getYear() == date.getYear() && orderDate.getMonth() == date.getMonth();
                })
                .map(Order::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal averageTicket(BigDecimal totalPaidSales, int paidOrderCount) {
        if (paidOrderCount == 0) {
            return BigDecimal.ZERO;
        }
        return totalPaidSales.divide(BigDecimal.valueOf(paidOrderCount), 2, RoundingMode.HALF_UP);
    }

    private long soldProducts(List<Order> paidOrders) {
        return paidOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .mapToLong(item -> item.getQuantity())
                .sum();
    }

    private LocalDate toLocalDate(Order order) {
        return order.getCreatedAt().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
