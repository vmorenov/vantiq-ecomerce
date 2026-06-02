package com.vantiq.ecommerce.modules.products.inventory;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryMovementRepository extends JpaRepository<InventoryMovement, UUID> {

    List<InventoryMovement> findTop100ByTenantIdOrderByCreatedAtDesc(UUID tenantId);
}
