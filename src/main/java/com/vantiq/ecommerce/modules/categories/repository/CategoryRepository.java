package com.vantiq.ecommerce.modules.categories.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vantiq.ecommerce.modules.categories.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

    List<Category> findByTenantIdAndActiveTrueOrderByNameAsc(UUID tenantId);

    List<Category> findByTenantIdOrderByNameAsc(UUID tenantId);

    Optional<Category> findByIdAndTenantId(UUID id, UUID tenantId);

    boolean existsByNameIgnoreCaseAndTenantId(String name, UUID tenantId);
}
