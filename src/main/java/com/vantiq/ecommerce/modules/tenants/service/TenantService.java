package com.vantiq.ecommerce.modules.tenants.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vantiq.ecommerce.modules.tenants.dto.TenantResponse;
import com.vantiq.ecommerce.modules.tenants.dto.TenantRequest;
import com.vantiq.ecommerce.modules.tenants.entity.Tenant;
import com.vantiq.ecommerce.modules.tenants.repository.TenantRepository;
import com.vantiq.ecommerce.shared.exception.BusinessException;

@Service
public class TenantService {

    private static final String DEFAULT_TENANT_CODE = "default";

    private final TenantRepository tenantRepository;

    public TenantService(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    public Tenant getDefaultTenant() {
        return tenantRepository.findByCodeAndActiveTrue(DEFAULT_TENANT_CODE)
                .orElseThrow(() -> new BusinessException("TENANT_NOT_FOUND", "Tenant por defecto no encontrado", HttpStatus.NOT_FOUND));
    }

    public Tenant getCurrentTenant() {
        return getDefaultTenant();
    }

    public TenantResponse getCurrentTenantResponse() {
        return toResponse(getCurrentTenant());
    }

    @Transactional
    public TenantResponse createTenant(TenantRequest request) {
        if (tenantRepository.existsByCodeIgnoreCase(request.code())) {
            throw new BusinessException("TENANT_CODE_EXISTS", "Ya existe un tenant con ese codigo", HttpStatus.CONFLICT);
        }
        if (request.domain() != null && !request.domain().isBlank() && tenantRepository.existsByDomainIgnoreCase(request.domain())) {
            throw new BusinessException("TENANT_DOMAIN_EXISTS", "Ya existe un tenant con ese dominio", HttpStatus.CONFLICT);
        }

        Tenant tenant = new Tenant(
                java.util.UUID.randomUUID(),
                request.name(),
                request.code(),
                request.logoUrl(),
                request.domain(),
                request.currency().toUpperCase(),
                request.storeName(),
                request.primaryColor(),
                request.secondaryColor(),
                request.socialLinks(),
                request.contactEmail(),
                request.phone(),
                request.address(),
                blankToNull(request.googleAnalyticsId()),
                blankToNull(request.metaPixelId()),
                request.active(),
                java.time.Instant.now()
        );
        return toResponse(tenantRepository.save(tenant));
    }

    @Transactional
    public TenantResponse updateCurrentTenant(TenantRequest request) {
        Tenant tenant = getCurrentTenant();
        tenant.updateConfiguration(
                request.name(),
                request.logoUrl(),
                request.domain(),
                request.currency().toUpperCase(),
                request.storeName(),
                request.primaryColor(),
                request.secondaryColor(),
                request.socialLinks(),
                request.contactEmail(),
                request.phone(),
                request.address(),
                blankToNull(request.googleAnalyticsId()),
                blankToNull(request.metaPixelId()),
                request.active()
        );
        return toResponse(tenantRepository.save(tenant));
    }

    public TenantResponse toResponse(Tenant tenant) {
        return new TenantResponse(
                tenant.getId().toString(),
                tenant.getCode(),
                tenant.getName(),
                tenant.getLogoUrl(),
                tenant.getDomain(),
                tenant.getCurrency(),
                tenant.getStoreName(),
                tenant.getPrimaryColor(),
                tenant.getSecondaryColor(),
                tenant.getSocialLinks(),
                tenant.getContactEmail(),
                tenant.getPhone(),
                tenant.getAddress(),
                tenant.getGoogleAnalyticsId(),
                tenant.getMetaPixelId(),
                tenant.isActive()
        );
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
