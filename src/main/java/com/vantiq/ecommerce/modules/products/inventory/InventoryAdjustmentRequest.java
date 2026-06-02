package com.vantiq.ecommerce.modules.products.inventory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record InventoryAdjustmentRequest(
        @NotBlank String productId,
        @NotNull InventoryMovementType type,
        @NotNull @PositiveOrZero Integer quantity,
        @NotBlank @Size(max = 500) String reason
) {
}
