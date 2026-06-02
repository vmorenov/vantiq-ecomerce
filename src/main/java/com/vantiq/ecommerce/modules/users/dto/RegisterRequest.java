package com.vantiq.ecommerce.modules.users.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 3, max = 140) String name,
        @NotBlank @Size(min = 2, max = 140) String lastName,
        @NotBlank @Size(min = 6, max = 80) String password
) {
}
