package com.vantiq.ecommerce.modules.products.entity;

import java.math.BigDecimal;
import java.util.UUID;

import com.vantiq.ecommerce.modules.tenants.entity.Tenant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "product_variants")
public class ProductVariant {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private String name;

    @Column(name = "option_value", nullable = false)
    private String value;

    @Column(nullable = false)
    private String sku;

    @Column(nullable = false)
    private BigDecimal priceDelta;

    @Column(nullable = false)
    private Integer stock;

    @Column(nullable = false)
    private boolean active;

    protected ProductVariant() {
    }

    public ProductVariant(UUID id, Tenant tenant, Product product, String name, String value, String sku,
                          BigDecimal priceDelta, Integer stock, boolean active) {
        this.id = id;
        this.tenant = tenant;
        this.product = product;
        this.name = name;
        this.value = value;
        this.sku = sku;
        this.priceDelta = priceDelta;
        this.stock = stock;
        this.active = active;
    }

    public UUID getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public String getName() {
        return name;
    }

    public String getValue() {
        return value;
    }

    public String getSku() {
        return sku;
    }

    public BigDecimal getPriceDelta() {
        return priceDelta;
    }

    public Integer getStock() {
        return stock;
    }

    public boolean isActive() {
        return active;
    }

    public void update(String name, String value, String sku, BigDecimal priceDelta, Integer stock, boolean active) {
        this.name = name;
        this.value = value;
        this.sku = sku;
        this.priceDelta = priceDelta;
        this.stock = stock;
        this.active = active;
    }
}
