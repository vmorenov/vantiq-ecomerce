package com.vantiq.ecommerce.modules.users.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.vantiq.ecommerce.modules.users.dto.RoleResponse;
import com.vantiq.ecommerce.modules.users.repository.RoleRepository;

@Service
public class RoleService {

    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public List<RoleResponse> findRoles() {
        return roleRepository.findAll().stream()
                .map(role -> new RoleResponse(role.getId().toString(), role.getName()))
                .sorted(java.util.Comparator.comparing(RoleResponse::name))
                .toList();
    }
}

