package com.vantiq.ecommerce.modules.tenants.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tenants")
public class Tenant {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(columnDefinition = "TEXT")
    private String logoUrl;

    @Column(unique = true)
    private String domain;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false)
    private String storeName;

    @Column(nullable = false, length = 20)
    private String primaryColor;

    @Column(nullable = false, length = 20)
    private String secondaryColor;

    @Column(columnDefinition = "TEXT")
    private String socialLinks;

    private String contactEmail;

    private String phone;

    private String address;

    @Column(length = 40)
    private String googleAnalyticsId;

    @Column(length = 40)
    private String metaPixelId;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false)
    private Instant createdAt;

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public String getDomain() {
        return domain;
    }

    public String getCurrency() {
        return currency;
    }

    public String getStoreName() {
        return storeName;
    }

    public String getPrimaryColor() {
        return primaryColor;
    }

    public String getSecondaryColor() {
        return secondaryColor;
    }

    public String getSocialLinks() {
        return socialLinks;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public String getGoogleAnalyticsId() {
        return googleAnalyticsId;
    }

    public String getMetaPixelId() {
        return metaPixelId;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    protected Tenant() {
    }

    public Tenant(UUID id, String name, String code, String logoUrl, String domain, String currency,
                  String storeName, String primaryColor, String secondaryColor, String socialLinks,
                  String contactEmail, String phone, String address, String googleAnalyticsId,
                  String metaPixelId, boolean active, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.logoUrl = logoUrl;
        this.domain = domain;
        this.currency = currency;
        this.storeName = storeName;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.socialLinks = socialLinks;
        this.contactEmail = contactEmail;
        this.phone = phone;
        this.address = address;
        this.googleAnalyticsId = googleAnalyticsId;
        this.metaPixelId = metaPixelId;
        this.active = active;
        this.createdAt = createdAt;
    }

    public void updateConfiguration(String name, String logoUrl, String domain, String currency,
                                    String storeName, String primaryColor, String secondaryColor,
                                    String socialLinks, String contactEmail, String phone, String address,
                                    String googleAnalyticsId, String metaPixelId, boolean active) {
        this.name = name;
        this.logoUrl = logoUrl;
        this.domain = domain;
        this.currency = currency;
        this.storeName = storeName;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.socialLinks = socialLinks;
        this.contactEmail = contactEmail;
        this.phone = phone;
        this.address = address;
        this.googleAnalyticsId = googleAnalyticsId;
        this.metaPixelId = metaPixelId;
        this.active = active;
    }
}
