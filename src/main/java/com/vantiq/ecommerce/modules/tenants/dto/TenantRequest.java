package com.vantiq.ecommerce.modules.tenants.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record TenantRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 60) String code,
        String logoUrl,
        @Size(max = 180) String domain,
        @NotBlank @Size(min = 3, max = 3) String currency,
        @NotBlank @Size(max = 120) String storeName,
        @NotBlank @Pattern(regexp = "^#[0-9a-fA-F]{6}$") String primaryColor,
        @NotBlank @Pattern(regexp = "^#[0-9a-fA-F]{6}$") String secondaryColor,
        String socialLinks,
        @Email String contactEmail,
        @Size(max = 40) String phone,
        @Size(max = 240) String address,
        @Pattern(regexp = "^$|^G-[A-Za-z0-9]+$") String googleAnalyticsId,
        @Pattern(regexp = "^$|^[0-9]{6,40}$") String metaPixelId,
        boolean active
) {
}
