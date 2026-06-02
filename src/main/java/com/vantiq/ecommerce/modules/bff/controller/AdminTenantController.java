package com.vantiq.ecommerce.modules.bff.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.vantiq.ecommerce.modules.auth.service.AuthService;
import com.vantiq.ecommerce.modules.tenants.dto.TenantRequest;
import com.vantiq.ecommerce.modules.tenants.dto.TenantResponse;
import com.vantiq.ecommerce.modules.tenants.service.TenantService;

import jakarta.validation.Valid;

@RestController
public class AdminTenantController {

    private final AuthService authService;
    private final TenantService tenantService;

    public AdminTenantController(AuthService authService, TenantService tenantService) {
        this.authService = authService;
        this.tenantService = tenantService;
    }

    @PostMapping("/api/admin/tenants")
    public TenantResponse createTenant(@RequestHeader(name = "Authorization", required = false) String authorization,
                                       @Valid @RequestBody TenantRequest request) {
        authService.requireAdmin(authorization);
        return tenantService.createTenant(request);
    }

    @PutMapping("/api/admin/tenants/current")
    public TenantResponse updateCurrentTenant(@RequestHeader(name = "Authorization", required = false) String authorization,
                                              @Valid @RequestBody TenantRequest request) {
        authService.requireAdmin(authorization);
        return tenantService.updateCurrentTenant(request);
    }
}

