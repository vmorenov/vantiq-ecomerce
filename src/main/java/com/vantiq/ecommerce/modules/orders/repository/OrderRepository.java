package com.vantiq.ecommerce.modules.orders.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.vantiq.ecommerce.modules.orders.entity.Order;

public interface OrderRepository extends JpaRepository<Order, UUID> {

    List<Order> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);

    List<Order> findByTenantIdAndUserIdOrderByCreatedAtDesc(UUID tenantId, UUID userId);

    @Query("select coalesce(sum(o.total), 0) from Order o where o.tenant.id = :tenantId and o.status = com.vantiq.ecommerce.modules.orders.OrderStatus.PAID")
    BigDecimal sumPaidSales(UUID tenantId);

    long countByTenantId(UUID tenantId);
}
