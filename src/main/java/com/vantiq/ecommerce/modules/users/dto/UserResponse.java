package com.vantiq.ecommerce.modules.users.dto;

import java.util.List;

public record UserResponse(
        String id,
        String email,
        String name,
        String lastName,
        boolean active,
        List<String> roles
) {
}
