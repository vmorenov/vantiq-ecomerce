package com.vantiq.ecommerce.modules.products.inventory;

import java.time.Instant;

public record InventoryMovementResponse(
        String id,
        String productId,
        String productName,
        String sku,
        InventoryMovementType type,
        int quantity,
        int previousStock,
        int resultingStock,
        String reason,
        String createdByEmail,
        Instant createdAt
) {
}
