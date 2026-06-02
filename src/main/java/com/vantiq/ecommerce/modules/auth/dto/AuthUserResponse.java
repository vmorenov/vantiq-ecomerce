package com.vantiq.ecommerce.modules.auth.dto;

import java.util.List;

import com.vantiq.ecommerce.modules.tenants.dto.TenantResponse;

public record AuthUserResponse(
        String id,
        String email,
        String name,
        String lastName,
        List<String> roles,
        TenantResponse tenant
) {
}
