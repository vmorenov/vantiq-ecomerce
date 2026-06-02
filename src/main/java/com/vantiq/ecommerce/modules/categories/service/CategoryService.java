package com.vantiq.ecommerce.modules.categories.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;

import com.vantiq.ecommerce.modules.categories.dto.CategoryRequest;
import com.vantiq.ecommerce.modules.categories.dto.CategoryResponse;
import com.vantiq.ecommerce.modules.categories.entity.Category;
import com.vantiq.ecommerce.modules.categories.repository.CategoryRepository;
import com.vantiq.ecommerce.modules.tenants.entity.Tenant;
import com.vantiq.ecommerce.modules.tenants.service.TenantService;
import com.vantiq.ecommerce.shared.exception.BusinessException;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final TenantService tenantService;

    public CategoryService(CategoryRepository categoryRepository, TenantService tenantService) {
        this.categoryRepository = categoryRepository;
        this.tenantService = tenantService;
    }

    public List<CategoryResponse> findActiveCategories() {
        return categoryRepository.findByTenantIdAndActiveTrueOrderByNameAsc(tenantService.getDefaultTenant().getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<CategoryResponse> findAdminCategories() {
        return categoryRepository.findByTenantIdOrderByNameAsc(tenantService.getCurrentTenant().getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CategoryResponse createCategory(CategoryRequest request) {
        Tenant tenant = tenantService.getCurrentTenant();
        if (categoryRepository.existsByNameIgnoreCaseAndTenantId(request.name(), tenant.getId())) {
            throw new BusinessException("CATEGORY_ALREADY_EXISTS", "Ya existe una categoria con ese nombre", HttpStatus.CONFLICT);
        }
        Category category = new Category(java.util.UUID.randomUUID(), tenant, request.name(), request.description(), request.active());
        return toResponse(categoryRepository.save(category));
    }

    public CategoryResponse updateCategory(java.util.UUID categoryId, CategoryRequest request) {
        Tenant tenant = tenantService.getCurrentTenant();
        Category category = categoryRepository.findByIdAndTenantId(categoryId, tenant.getId())
                .orElseThrow(() -> new BusinessException("CATEGORY_NOT_FOUND", "Categoria no encontrada", HttpStatus.NOT_FOUND));
        category.update(request.name(), request.description(), request.active());
        return toResponse(categoryRepository.save(category));
    }

    public void deleteCategory(java.util.UUID categoryId) {
        Tenant tenant = tenantService.getCurrentTenant();
        Category category = categoryRepository.findByIdAndTenantId(categoryId, tenant.getId())
                .orElseThrow(() -> new BusinessException("CATEGORY_NOT_FOUND", "Categoria no encontrada", HttpStatus.NOT_FOUND));
        category.update(category.getName(), category.getDescription(), false);
        categoryRepository.save(category);
    }

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId().toString(),
                category.getName(),
                category.getDescription(),
                category.isActive()
        );
    }
}
