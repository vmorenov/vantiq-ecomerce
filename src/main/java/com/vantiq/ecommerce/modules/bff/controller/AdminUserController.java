package com.vantiq.ecommerce.modules.bff.controller;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.vantiq.ecommerce.modules.auth.service.AuthService;
import com.vantiq.ecommerce.modules.users.dto.UserResponse;
import com.vantiq.ecommerce.modules.users.dto.RoleResponse;
import com.vantiq.ecommerce.modules.users.dto.UserRolesUpdateRequest;
import com.vantiq.ecommerce.modules.users.dto.UserUpdateRequest;
import com.vantiq.ecommerce.modules.users.service.RoleService;
import com.vantiq.ecommerce.modules.users.service.UserService;
import com.vantiq.ecommerce.shared.response.ItemsResponse;

import jakarta.validation.Valid;

@RestController
public class AdminUserController {

    private final AuthService authService;
    private final UserService userService;
    private final RoleService roleService;

    public AdminUserController(AuthService authService, UserService userService, RoleService roleService) {
        this.authService = authService;
        this.userService = userService;
        this.roleService = roleService;
    }

    @GetMapping("/api/admin/users")
    public ItemsResponse<UserResponse> users(@RequestHeader(name = "Authorization", required = false) String authorization) {
        authService.requireAdmin(authorization);
        return new ItemsResponse<>(userService.findUsers());
    }

    @PutMapping("/api/admin/users/{id}")
    public UserResponse updateUser(@RequestHeader(name = "Authorization", required = false) String authorization,
                                   @PathVariable UUID id,
                                   @Valid @RequestBody UserUpdateRequest request) {
        authService.requireAdmin(authorization);
        return userService.updateUser(id, request);
    }

    @GetMapping("/api/admin/roles")
    public ItemsResponse<RoleResponse> roles(@RequestHeader(name = "Authorization", required = false) String authorization) {
        authService.requireAdmin(authorization);
        return new ItemsResponse<>(roleService.findRoles());
    }

    @PutMapping("/api/admin/users/{id}/roles")
    public UserResponse updateRoles(@RequestHeader(name = "Authorization", required = false) String authorization,
                                    @PathVariable UUID id,
                                    @Valid @RequestBody UserRolesUpdateRequest request) {
        authService.requireAdmin(authorization);
        return userService.updateRoles(id, request);
    }
}
