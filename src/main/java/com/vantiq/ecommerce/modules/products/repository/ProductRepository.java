package com.vantiq.ecommerce.modules.products.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vantiq.ecommerce.modules.products.entity.Product;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    List<Product> findByTenantIdAndActiveTrueOrderByNameAsc(UUID tenantId);

    List<Product> findByTenantIdOrderByNameAsc(UUID tenantId);

    Optional<Product> findByIdAndTenantIdAndActiveTrue(UUID id, UUID tenantId);

    Optional<Product> findByIdAndTenantId(UUID id, UUID tenantId);

    boolean existsBySkuIgnoreCaseAndTenantId(String sku, UUID tenantId);
}
