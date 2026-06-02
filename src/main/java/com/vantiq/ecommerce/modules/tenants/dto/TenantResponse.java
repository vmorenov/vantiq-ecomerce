package com.vantiq.ecommerce.modules.tenants.dto;

public record TenantResponse(
        String id,
        String code,
        String name,
        String logoUrl,
        String domain,
        String currency,
        String storeName,
        String primaryColor,
        String secondaryColor,
        String socialLinks,
        String contactEmail,
        String phone,
        String address,
        String googleAnalyticsId,
        String metaPixelId,
        boolean active
) {
}
