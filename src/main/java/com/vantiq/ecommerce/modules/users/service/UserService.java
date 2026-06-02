package com.vantiq.ecommerce.modules.users.service;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.vantiq.ecommerce.modules.tenants.service.TenantService;
import com.vantiq.ecommerce.modules.users.dto.UserResponse;
import com.vantiq.ecommerce.modules.users.dto.UserRolesUpdateRequest;
import com.vantiq.ecommerce.modules.users.dto.UserUpdateRequest;
import com.vantiq.ecommerce.modules.users.entity.AppUser;
import com.vantiq.ecommerce.modules.users.entity.Role;
import com.vantiq.ecommerce.modules.users.repository.UserRepository;
import com.vantiq.ecommerce.modules.users.repository.RoleRepository;
import com.vantiq.ecommerce.shared.exception.BusinessException;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final TenantService tenantService;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, TenantService tenantService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.tenantService = tenantService;
    }

    public List<UserResponse> findUsers() {
        return userRepository.findByTenantIdOrderByCreatedAtDesc(tenantService.getCurrentTenant().getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public UserResponse updateUser(UUID userId, UserUpdateRequest request) {
        AppUser user = userRepository.findByIdAndTenantId(userId, tenantService.getCurrentTenant().getId())
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "Usuario no encontrado", HttpStatus.NOT_FOUND));
        user.updateProfile(request.name(), request.lastName(), request.active());
        return toResponse(userRepository.save(user));
    }

    public UserResponse updateRoles(UUID userId, UserRolesUpdateRequest request) {
        AppUser user = userRepository.findByIdAndTenantId(userId, tenantService.getCurrentTenant().getId())
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "Usuario no encontrado", HttpStatus.NOT_FOUND));
        Set<Role> roles = new HashSet<>(roleRepository.findByNameIn(request.roles()));
        if (roles.size() != request.roles().size()) {
            throw new BusinessException("ROLE_NOT_FOUND", "Uno o mas roles no existen", HttpStatus.BAD_REQUEST);
        }
        user.replaceRoles(roles);
        return toResponse(userRepository.save(user));
    }

    private UserResponse toResponse(AppUser user) {
        return new UserResponse(
                user.getId().toString(),
                user.getEmail(),
                user.getName(),
                user.getLastName(),
                user.isActive(),
                user.getRoles().stream().map(Role::getName).sorted(Comparator.naturalOrder()).toList()
        );
    }
}
