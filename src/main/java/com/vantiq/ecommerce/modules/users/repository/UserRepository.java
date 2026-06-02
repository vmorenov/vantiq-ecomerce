package com.vantiq.ecommerce.modules.users.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vantiq.ecommerce.modules.users.entity.AppUser;

public interface UserRepository extends JpaRepository<AppUser, UUID> {

    Optional<AppUser> findByEmailIgnoreCaseAndActiveTrue(String email);

    boolean existsByEmailIgnoreCase(String email);

    java.util.List<AppUser> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);

    Optional<AppUser> findByIdAndTenantId(UUID id, UUID tenantId);
}
