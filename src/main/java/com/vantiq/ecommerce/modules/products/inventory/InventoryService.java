package com.vantiq.ecommerce.modules.products.inventory;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vantiq.ecommerce.modules.products.entity.Product;
import com.vantiq.ecommerce.modules.products.repository.ProductRepository;
import com.vantiq.ecommerce.modules.tenants.entity.Tenant;
import com.vantiq.ecommerce.modules.tenants.service.TenantService;
import com.vantiq.ecommerce.modules.users.entity.AppUser;
import com.vantiq.ecommerce.shared.exception.BusinessException;

@Service
public class InventoryService {

    private final InventoryMovementRepository movementRepository;
    private final ProductRepository productRepository;
    private final TenantService tenantService;

    public InventoryService(InventoryMovementRepository movementRepository, ProductRepository productRepository,
                            TenantService tenantService) {
        this.movementRepository = movementRepository;
        this.productRepository = productRepository;
        this.tenantService = tenantService;
    }

    public List<InventoryMovementResponse> findRecentMovements() {
        Tenant tenant = tenantService.getCurrentTenant();
        return movementRepository.findTop100ByTenantIdOrderByCreatedAtDesc(tenant.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public InventoryMovementResponse applyAdjustment(InventoryAdjustmentRequest request, AppUser adminUser) {
        Tenant tenant = tenantService.getCurrentTenant();
        Product product = productRepository.findByIdAndTenantId(UUID.fromString(request.productId()), tenant.getId())
                .orElseThrow(() -> new BusinessException("PRODUCT_NOT_FOUND", "Producto no encontrado", HttpStatus.NOT_FOUND));
        int previousStock = product.getStock();
        int resultingStock = calculateStock(previousStock, request.type(), request.quantity());
        product.updateStock(resultingStock);

        InventoryMovement movement = new InventoryMovement(
                UUID.randomUUID(),
                tenant,
                product,
                request.type(),
                request.quantity(),
                previousStock,
                resultingStock,
                request.reason(),
                adminUser,
                Instant.now()
        );
        productRepository.save(product);
        return toResponse(movementRepository.save(movement));
    }

    private int calculateStock(int currentStock, InventoryMovementType type, int quantity) {
        return switch (type) {
            case INBOUND -> currentStock + quantity;
            case OUTBOUND -> {
                int nextStock = currentStock - quantity;
                if (nextStock < 0) {
                    throw new BusinessException("INSUFFICIENT_STOCK", "El ajuste deja stock negativo", HttpStatus.BAD_REQUEST);
                }
                yield nextStock;
            }
            case ADJUSTMENT -> quantity;
        };
    }

    private InventoryMovementResponse toResponse(InventoryMovement movement) {
        Product product = movement.getProduct();
        return new InventoryMovementResponse(
                movement.getId().toString(),
                product.getId().toString(),
                product.getName(),
                product.getSku(),
                movement.getType(),
                movement.getQuantity(),
                movement.getPreviousStock(),
                movement.getResultingStock(),
                movement.getReason(),
                movement.getCreatedBy().getEmail(),
                movement.getCreatedAt()
        );
    }
}
