package com.vantiq.ecommerce.modules.users.dto;

import java.util.Set;

import jakarta.validation.constraints.NotEmpty;

public record UserRolesUpdateRequest(
        @NotEmpty Set<String> roles
) {
}

