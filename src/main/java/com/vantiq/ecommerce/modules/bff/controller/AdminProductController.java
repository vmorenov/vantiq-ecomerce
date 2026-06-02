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
import com.vantiq.ecommerce.modules.products.dto.ProductRequest;
import com.vantiq.ecommerce.modules.products.dto.ProductResponse;
import com.vantiq.ecommerce.modules.products.service.ProductService;
import com.vantiq.ecommerce.shared.response.ItemsResponse;

import jakarta.validation.Valid;

@RestController
public class AdminProductController {

    private final AuthService authService;
    private final ProductService productService;

    public AdminProductController(AuthService authService, ProductService productService) {
        this.authService = authService;
        this.productService = productService;
    }

    @GetMapping("/api/admin/products")
    public ItemsResponse<ProductResponse> products(@RequestHeader(name = "Authorization", required = false) String authorization) {
        authService.requireAdmin(authorization);
        return new ItemsResponse<>(productService.findAdminProducts());
    }

    @PostMapping("/api/admin/products")
    public ProductResponse createProduct(@RequestHeader(name = "Authorization", required = false) String authorization,
                                         @Valid @RequestBody ProductRequest request) {
        authService.requireAdmin(authorization);
        return productService.createProduct(request);
    }

    @PutMapping("/api/admin/products/{id}")
    public ProductResponse updateProduct(@RequestHeader(name = "Authorization", required = false) String authorization,
                                         @PathVariable UUID id,
                                         @Valid @RequestBody ProductRequest request) {
        authService.requireAdmin(authorization);
        return productService.updateProduct(id, request);
    }

    @DeleteMapping("/api/admin/products/{id}")
    public void deleteProduct(@RequestHeader(name = "Authorization", required = false) String authorization,
                              @PathVariable UUID id) {
        authService.requireAdmin(authorization);
        productService.deleteProduct(id);
    }
}

