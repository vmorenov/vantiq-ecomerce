package com.vantiq.ecommerce.modules.bff.controller;

import java.math.BigDecimal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vantiq.ecommerce.modules.categories.dto.CategoryResponse;
import com.vantiq.ecommerce.modules.categories.service.CategoryService;
import com.vantiq.ecommerce.modules.products.dto.ProductResponse;
import com.vantiq.ecommerce.modules.products.service.ProductService;
import com.vantiq.ecommerce.shared.response.ItemsResponse;

@RestController
public class CatalogController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public CatalogController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping("/api/catalog/products")
    public ItemsResponse<ProductResponse> products(@RequestParam(name = "q", required = false) String query,
                                                   @RequestParam(required = false) String categoryId,
                                                   @RequestParam(required = false) String brand,
                                                   @RequestParam(required = false) BigDecimal minPrice,
                                                   @RequestParam(required = false) BigDecimal maxPrice,
                                                   @RequestParam(required = false) Boolean available) {
        return new ItemsResponse<>(productService.searchActiveProducts(query, categoryId, brand, minPrice, maxPrice, available));
    }

    @GetMapping("/api/catalog/products/{id}")
    public ProductResponse product(@PathVariable String id) {
        return productService.getActiveProduct(id);
    }

    @GetMapping("/api/catalog/categories")
    public ItemsResponse<CategoryResponse> categories() {
        return new ItemsResponse<>(categoryService.findActiveCategories());
    }
}
