package com.vantiq.ecommerce.modules.products.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.vantiq.ecommerce.modules.categories.entity.Category;
import com.vantiq.ecommerce.modules.tenants.entity.Tenant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "products")
public class Product {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false, unique = true)
    private String sku;

    @Column(nullable = false)
    private String brand;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer stock;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String imageUrl;

    @Column(length = 180)
    private String seoTitle;

    @Column(length = 300)
    private String seoDescription;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    public UUID getId() {
        return id;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public Category getCategory() {
        return category;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getSku() {
        return sku;
    }

    public String getBrand() {
        return brand;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Integer getStock() {
        return stock;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getSeoTitle() {
        return seoTitle;
    }

    public String getSeoDescription() {
        return seoDescription;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    protected Product() {
    }

    public Product(UUID id, Tenant tenant, Category category, String name, String description, String sku,
                   String brand, BigDecimal price, Integer stock, String imageUrl, String seoTitle,
                   String seoDescription, boolean active, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.tenant = tenant;
        this.category = category;
        this.name = name;
        this.description = description;
        this.sku = sku;
        this.brand = brand;
        this.price = price;
        this.stock = stock;
        this.imageUrl = imageUrl;
        this.seoTitle = seoTitle;
        this.seoDescription = seoDescription;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public void update(Category category, String name, String description, String sku, String brand, BigDecimal price,
                       Integer stock, String imageUrl, String seoTitle, String seoDescription, boolean active) {
        this.category = category;
        this.name = name;
        this.description = description;
        this.sku = sku;
        this.brand = brand;
        this.price = price;
        this.stock = stock;
        this.imageUrl = imageUrl;
        this.seoTitle = seoTitle;
        this.seoDescription = seoDescription;
        this.active = active;
        this.updatedAt = Instant.now();
    }

    public void reduceStock(int quantity) {
        this.stock = this.stock - quantity;
        this.updatedAt = Instant.now();
    }

    public void updateStock(int stock) {
        this.stock = stock;
        this.updatedAt = Instant.now();
    }
}
