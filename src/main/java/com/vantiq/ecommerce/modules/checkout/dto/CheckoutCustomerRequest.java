package com.vantiq.ecommerce.modules.checkout.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CheckoutCustomerRequest(
        @NotBlank @Size(max = 180) String name,
        @NotBlank @Pattern(regexp = "^[0-9kK.\\-]{7,14}$") String rut,
        @NotBlank @Size(max = 40) String phone
) {
}
