package com.vantiq.ecommerce.modules.bff.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vantiq.ecommerce.modules.tenants.dto.TenantResponse;
import com.vantiq.ecommerce.modules.tenants.service.TenantService;

@RestController
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    @GetMapping("/api/tenants/current")
    public TenantResponse currentTenant() {
        return tenantService.getCurrentTenantResponse();
    }
}
