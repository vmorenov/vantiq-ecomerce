package com.vantiq.ecommerce.modules.bff.controller;

import java.util.UUID;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.vantiq.ecommerce.modules.auth.service.AuthService;
import com.vantiq.ecommerce.modules.products.dto.ProductVariantRequest;
import com.vantiq.ecommerce.modules.products.dto.ProductVariantResponse;
import com.vantiq.ecommerce.modules.products.inventory.InventoryAdjustmentRequest;
import com.vantiq.ecommerce.modules.products.inventory.InventoryMovementResponse;
import com.vantiq.ecommerce.modules.products.inventory.InventoryService;
import com.vantiq.ecommerce.modules.products.service.ProductVariantService;
import com.vantiq.ecommerce.modules.users.entity.AppUser;
import com.vantiq.ecommerce.shared.response.ItemsResponse;

import jakarta.validation.Valid;

@RestController
public class AdminCatalogController {

    private final AuthService authService;
    private final ProductVariantService variantService;
    private final InventoryService inventoryService;

    public AdminCatalogController(AuthService authService, ProductVariantService variantService,
                                  InventoryService inventoryService) {
        this.authService = authService;
        this.variantService = variantService;
        this.inventoryService = inventoryService;
    }

    @GetMapping("/api/admin/products/{productId}/variants")
    public ItemsResponse<ProductVariantResponse> variants(@RequestHeader(name = "Authorization", required = false) String authorization,
                                                          @PathVariable UUID productId) {
        authService.requireAdmin(authorization);
        return new ItemsResponse<>(variantService.findByProduct(productId));
    }

    @PostMapping("/api/admin/products/{productId}/variants")
    public ProductVariantResponse createVariant(@RequestHeader(name = "Authorization", required = false) String authorization,
                                                @PathVariable UUID productId,
                                                @Valid @RequestBody ProductVariantRequest request) {
        authService.requireAdmin(authorization);
        return variantService.createVariant(productId, request);
    }

    @PutMapping("/api/admin/products/variants/{variantId}")
    public ProductVariantResponse updateVariant(@RequestHeader(name = "Authorization", required = false) String authorization,
                                                @PathVariable UUID variantId,
                                                @Valid @RequestBody ProductVariantRequest request) {
        authService.requireAdmin(authorization);
        return variantService.updateVariant(variantId, request);
    }

    @DeleteMapping("/api/admin/products/variants/{variantId}")
    public void deleteVariant(@RequestHeader(name = "Authorization", required = false) String authorization,
                              @PathVariable UUID variantId) {
        authService.requireAdmin(authorization);
        variantService.deleteVariant(variantId);
    }

    @GetMapping("/api/admin/inventory/movements")
    public ItemsResponse<InventoryMovementResponse> inventoryMovements(@RequestHeader(name = "Authorization", required = false) String authorization) {
        authService.requireAdmin(authorization);
        return new ItemsResponse<>(inventoryService.findRecentMovements());
    }

    @PostMapping("/api/admin/inventory/adjustments")
    public InventoryMovementResponse adjustInventory(@RequestHeader(name = "Authorization", required = false) String authorization,
                                                     @Valid @RequestBody InventoryAdjustmentRequest request) {
        AppUser adminUser = authService.requireAdmin(authorization);
        return inventoryService.applyAdjustment(request, adminUser);
    }
}
