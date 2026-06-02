package com.vantiq.ecommerce.modules.checkout.dto;

import jakarta.validation.constraints.Size;

public record CheckoutShippingRequest(
        ShippingMethod method,
        @Size(max = 500) String address
) {
}
