package com.vantiq.ecommerce.modules.products.service;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.vantiq.ecommerce.modules.products.dto.ProductVariantRequest;
import com.vantiq.ecommerce.modules.products.dto.ProductVariantResponse;
import com.vantiq.ecommerce.modules.products.entity.Product;
import com.vantiq.ecommerce.modules.products.entity.ProductVariant;
import com.vantiq.ecommerce.modules.products.repository.ProductRepository;
import com.vantiq.ecommerce.modules.products.repository.ProductVariantRepository;
import com.vantiq.ecommerce.modules.tenants.entity.Tenant;
import com.vantiq.ecommerce.modules.tenants.service.TenantService;
import com.vantiq.ecommerce.shared.exception.BusinessException;

@Service
public class ProductVariantService {

    private final ProductVariantRepository variantRepository;
    private final ProductRepository productRepository;
    private final TenantService tenantService;

    public ProductVariantService(ProductVariantRepository variantRepository, ProductRepository productRepository,
                                 TenantService tenantService) {
        this.variantRepository = variantRepository;
        this.productRepository = productRepository;
        this.tenantService = tenantService;
    }

    public List<ProductVariantResponse> findByProduct(UUID productId) {
        Tenant tenant = tenantService.getCurrentTenant();
        ensureProduct(productId, tenant.getId());
        return variantRepository.findByTenantIdAndProductIdOrderByNameAscValueAsc(tenant.getId(), productId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ProductVariantResponse createVariant(UUID productId, ProductVariantRequest request) {
        Tenant tenant = tenantService.getCurrentTenant();
        Product product = ensureProduct(productId, tenant.getId());
        if (variantRepository.existsBySkuIgnoreCaseAndTenantId(request.sku(), tenant.getId())) {
            throw new BusinessException("VARIANT_SKU_ALREADY_EXISTS", "Ya existe una variante con ese SKU", HttpStatus.CONFLICT);
        }
        ProductVariant variant = new ProductVariant(UUID.randomUUID(), tenant, product, request.name(), request.value(),
                request.sku(), request.priceDelta(), request.stock(), request.active());
        return toResponse(variantRepository.save(variant));
    }

    public ProductVariantResponse updateVariant(UUID variantId, ProductVariantRequest request) {
        Tenant tenant = tenantService.getCurrentTenant();
        ProductVariant variant = variantRepository.findByIdAndTenantId(variantId, tenant.getId())
                .orElseThrow(() -> new BusinessException("VARIANT_NOT_FOUND", "Variante no encontrada", HttpStatus.NOT_FOUND));
        variant.update(request.name(), request.value(), request.sku(), request.priceDelta(), request.stock(), request.active());
        return toResponse(variantRepository.save(variant));
    }

    public void deleteVariant(UUID variantId) {
        Tenant tenant = tenantService.getCurrentTenant();
        ProductVariant variant = variantRepository.findByIdAndTenantId(variantId, tenant.getId())
                .orElseThrow(() -> new BusinessException("VARIANT_NOT_FOUND", "Variante no encontrada", HttpStatus.NOT_FOUND));
        variant.update(variant.getName(), variant.getValue(), variant.getSku(), variant.getPriceDelta(), variant.getStock(), false);
        variantRepository.save(variant);
    }

    private Product ensureProduct(UUID productId, UUID tenantId) {
        return productRepository.findByIdAndTenantId(productId, tenantId)
                .orElseThrow(() -> new BusinessException("PRODUCT_NOT_FOUND", "Producto no encontrado", HttpStatus.NOT_FOUND));
    }

    private ProductVariantResponse toResponse(ProductVariant variant) {
        return new ProductVariantResponse(
                variant.getId().toString(),
                variant.getProduct().getId().toString(),
                variant.getName(),
                variant.getValue(),
                variant.getSku(),
                variant.getPriceDelta(),
                variant.getStock(),
                variant.isActive()
        );
    }
}
