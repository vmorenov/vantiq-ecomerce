package com.vantiq.ecommerce.modules.tenants.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vantiq.ecommerce.modules.tenants.entity.Tenant;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {

    Optional<Tenant> findByCodeAndActiveTrue(String code);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByDomainIgnoreCase(String domain);
}
