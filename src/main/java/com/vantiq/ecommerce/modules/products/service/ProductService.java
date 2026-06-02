package com.vantiq.ecommerce.modules.products.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.vantiq.ecommerce.modules.categories.entity.Category;
import com.vantiq.ecommerce.modules.categories.repository.CategoryRepository;
import com.vantiq.ecommerce.modules.products.dto.ProductResponse;
import com.vantiq.ecommerce.modules.products.dto.ProductRequest;
import com.vantiq.ecommerce.modules.products.entity.Product;
import com.vantiq.ecommerce.modules.products.repository.ProductRepository;
import com.vantiq.ecommerce.modules.tenants.entity.Tenant;
import com.vantiq.ecommerce.modules.tenants.service.TenantService;
import com.vantiq.ecommerce.shared.exception.BusinessException;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final TenantService tenantService;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository, TenantService tenantService) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.tenantService = tenantService;
    }

    public List<ProductResponse> findActiveProducts() {
        Tenant tenant = tenantService.getDefaultTenant();
        return productRepository.findByTenantIdAndActiveTrueOrderByNameAsc(tenant.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ProductResponse> searchActiveProducts(String query, String categoryId, String brand,
                                                      BigDecimal minPrice, BigDecimal maxPrice, Boolean available) {
        Tenant tenant = tenantService.getDefaultTenant();
        UUID parsedCategoryId = parseOptionalUuid(categoryId);
        String normalizedQuery = normalize(query);
        String normalizedBrand = normalize(brand);
        return productRepository.findByTenantIdAndActiveTrueOrderByNameAsc(tenant.getId())
                .stream()
                .filter(product -> matchesQuery(product, normalizedQuery))
                .filter(product -> parsedCategoryId == null || product.getCategory().getId().equals(parsedCategoryId))
                .filter(product -> normalizedBrand == null || normalize(product.getBrand()).equals(normalizedBrand))
                .filter(product -> minPrice == null || product.getPrice().compareTo(minPrice) >= 0)
                .filter(product -> maxPrice == null || product.getPrice().compareTo(maxPrice) <= 0)
                .filter(product -> available == null || !available || product.getStock() > 0)
                .map(this::toResponse)
                .toList();
    }

    public ProductResponse findProductById(UUID productId) {
        Tenant tenant = tenantService.getDefaultTenant();
        Product product = productRepository.findByIdAndTenantIdAndActiveTrue(productId, tenant.getId())
                .orElseThrow(() -> new BusinessException("PRODUCT_NOT_FOUND", "Producto no encontrado", HttpStatus.NOT_FOUND));
        return toResponse(product);
    }

    public ProductResponse getActiveProduct(String productId) {
        return findProductById(UUID.fromString(productId));
    }

    public List<ProductResponse> findAdminProducts() {
        Tenant tenant = tenantService.getCurrentTenant();
        return productRepository.findByTenantIdOrderByNameAsc(tenant.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    public ProductResponse createProduct(ProductRequest request) {
        Tenant tenant = tenantService.getCurrentTenant();
        if (productRepository.existsBySkuIgnoreCaseAndTenantId(request.sku(), tenant.getId())) {
            throw new BusinessException("SKU_ALREADY_EXISTS", "Ya existe un producto con ese SKU", HttpStatus.CONFLICT);
        }
        Category category = findCategory(request.categoryId(), tenant.getId());
        Product product = new Product(
                UUID.randomUUID(),
                tenant,
                category,
                request.name(),
                request.description(),
                request.sku(),
                request.brand(),
                request.price(),
                request.stock(),
                request.imageUrl(),
                request.seoTitle(),
                request.seoDescription(),
                request.active(),
                java.time.Instant.now(),
                java.time.Instant.now()
        );
        return toResponse(productRepository.save(product));
    }

    public ProductResponse updateProduct(UUID productId, ProductRequest request) {
        Tenant tenant = tenantService.getCurrentTenant();
        Product product = productRepository.findByIdAndTenantId(productId, tenant.getId())
                .orElseThrow(() -> new BusinessException("PRODUCT_NOT_FOUND", "Producto no encontrado", HttpStatus.NOT_FOUND));
        Category category = findCategory(request.categoryId(), tenant.getId());
        product.update(category, request.name(), request.description(), request.sku(), request.brand(), request.price(),
                request.stock(), request.imageUrl(), request.seoTitle(), request.seoDescription(), request.active());
        return toResponse(productRepository.save(product));
    }

    public void deleteProduct(UUID productId) {
        Tenant tenant = tenantService.getCurrentTenant();
        Product product = productRepository.findByIdAndTenantId(productId, tenant.getId())
                .orElseThrow(() -> new BusinessException("PRODUCT_NOT_FOUND", "Producto no encontrado", HttpStatus.NOT_FOUND));
        product.update(product.getCategory(), product.getName(), product.getDescription(), product.getSku(),
                product.getBrand(), product.getPrice(), product.getStock(), product.getImageUrl(),
                product.getSeoTitle(), product.getSeoDescription(), false);
        productRepository.save(product);
    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId().toString(),
                product.getCategory().getId().toString(),
                product.getName(),
                product.getDescription(),
                product.getSku(),
                product.getBrand(),
                product.getPrice(),
                product.getStock(),
                product.getImageUrl(),
                product.getSeoTitle(),
                product.getSeoDescription(),
                product.isActive()
        );
    }

    private Category findCategory(String categoryId, UUID tenantId) {
        return categoryRepository.findByIdAndTenantId(UUID.fromString(categoryId), tenantId)
                .orElseThrow(() -> new BusinessException("CATEGORY_NOT_FOUND", "Categoria no encontrada", HttpStatus.NOT_FOUND));
    }

    private UUID parseOptionalUuid(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return UUID.fromString(value);
    }

    private boolean matchesQuery(Product product, String query) {
        if (query == null) {
            return true;
        }
        return normalize(product.getName()).contains(query)
                || normalize(product.getDescription()).contains(query)
                || normalize(product.getSku()).contains(query)
                || normalize(product.getBrand()).contains(query);
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }
}
