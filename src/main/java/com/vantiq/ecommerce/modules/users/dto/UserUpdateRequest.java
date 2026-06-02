package com.vantiq.ecommerce.modules.users.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserUpdateRequest(
        @NotBlank @Size(max = 140) String name,
        @NotBlank @Size(max = 140) String lastName,
        boolean active
) {
}
