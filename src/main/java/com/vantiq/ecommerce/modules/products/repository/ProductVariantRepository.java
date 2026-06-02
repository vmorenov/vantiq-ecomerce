package com.vantiq.ecommerce.modules.products.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vantiq.ecommerce.modules.products.entity.ProductVariant;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, UUID> {

    List<ProductVariant> findByTenantIdAndProductIdOrderByNameAscValueAsc(UUID tenantId, UUID productId);

    Optional<ProductVariant> findByIdAndTenantId(UUID id, UUID tenantId);

    boolean existsBySkuIgnoreCaseAndTenantId(String sku, UUID tenantId);
}
