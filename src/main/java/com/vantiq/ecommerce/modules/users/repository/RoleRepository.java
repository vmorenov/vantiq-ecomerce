package com.vantiq.ecommerce.modules.users.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vantiq.ecommerce.modules.users.entity.Role;

public interface RoleRepository extends JpaRepository<Role, UUID> {

    Optional<Role> findByName(String name);

    java.util.List<Role> findByNameIn(java.util.Collection<String> names);
}
