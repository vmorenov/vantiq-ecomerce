package com.vantiq.ecommerce.modules.payments.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.vantiq.ecommerce.modules.payments.PaymentStatus;
import com.vantiq.ecommerce.modules.payments.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    Optional<Payment> findByToken(String token);

    List<Payment> findByOrderTenantIdOrderByCreatedAtDesc(UUID tenantId);

    long countByOrderTenantIdAndStatus(UUID tenantId, PaymentStatus status);

    @Query("select coalesce(sum(p.amount), 0) from Payment p where p.order.tenant.id = :tenantId and p.status = :status")
    BigDecimal sumByTenantAndStatus(UUID tenantId, PaymentStatus status);
}

