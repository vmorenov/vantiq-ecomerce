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
import com.vantiq.ecommerce.modules.categories.dto.CategoryRequest;
import com.vantiq.ecommerce.modules.categories.dto.CategoryResponse;
import com.vantiq.ecommerce.modules.categories.service.CategoryService;
import com.vantiq.ecommerce.shared.response.ItemsResponse;

import jakarta.validation.Valid;

@RestController
public class AdminCategoryController {

    private final AuthService authService;
    private final CategoryService categoryService;

    public AdminCategoryController(AuthService authService, CategoryService categoryService) {
        this.authService = authService;
        this.categoryService = categoryService;
    }

    @GetMapping("/api/admin/categories")
    public ItemsResponse<CategoryResponse> categories(@RequestHeader(name = "Authorization", required = false) String authorization) {
        authService.requireAdmin(authorization);
        return new ItemsResponse<>(categoryService.findAdminCategories());
    }

    @PostMapping("/api/admin/categories")
    public CategoryResponse createCategory(@RequestHeader(name = "Authorization", required = false) String authorization,
                                           @Valid @RequestBody CategoryRequest request) {
        authService.requireAdmin(authorization);
        return categoryService.createCategory(request);
    }

    @PutMapping("/api/admin/categories/{id}")
    public CategoryResponse updateCategory(@RequestHeader(name = "Authorization", required = false) String authorization,
                                           @PathVariable UUID id,
                                           @Valid @RequestBody CategoryRequest request) {
        authService.requireAdmin(authorization);
        return categoryService.updateCategory(id, request);
    }

    @DeleteMapping("/api/admin/categories/{id}")
    public void deleteCategory(@RequestHeader(name = "Authorization", required = false) String authorization,
                               @PathVariable UUID id) {
        authService.requireAdmin(authorization);
        categoryService.deleteCategory(id);
    }
}
