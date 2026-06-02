package com.vantiq.ecommerce.modules.checkout.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CheckoutRequest(
        @NotNull @Valid CheckoutCustomerRequest customer,
        @NotNull @Valid CheckoutShippingRequest shipping,
        @NotEmpty List<@Valid CheckoutItemRequest> items
) {
}
