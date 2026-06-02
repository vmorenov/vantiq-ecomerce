package com.vantiq.ecommerce.modules.auth.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.vantiq.ecommerce.modules.tenants.entity.Tenant;
import com.vantiq.ecommerce.modules.tenants.service.TenantService;
import com.vantiq.ecommerce.modules.users.entity.AppUser;
import com.vantiq.ecommerce.modules.users.entity.Role;
import com.vantiq.ecommerce.modules.users.repository.RoleRepository;
import com.vantiq.ecommerce.modules.users.repository.UserRepository;
import com.vantiq.ecommerce.shared.exception.NotFoundException;
import com.vantiq.ecommerce.shared.security.PasswordHashService;

@Component
public class DefaultAdminInitializer implements CommandLineRunner {

    private final TenantService tenantService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordHashService passwordHashService;
    private final String defaultAdminEmail;
    private final String defaultAdminPassword;

    public DefaultAdminInitializer(TenantService tenantService,
                                   UserRepository userRepository,
                                   RoleRepository roleRepository,
                                   PasswordHashService passwordHashService,
                                   @Value("${vantiq.security.default-admin-email}") String defaultAdminEmail,
                                   @Value("${vantiq.security.default-admin-password}") String defaultAdminPassword) {
        this.tenantService = tenantService;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordHashService = passwordHashService;
        this.defaultAdminEmail = defaultAdminEmail;
        this.defaultAdminPassword = defaultAdminPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.existsByEmailIgnoreCase(defaultAdminEmail)) {
            return;
        }

        Tenant tenant = tenantService.getCurrentTenant();
        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseThrow(() -> new NotFoundException("ROLE_NOT_FOUND", "Rol ADMIN no encontrado"));
        AppUser admin = new AppUser(
                UUID.randomUUID(),
                tenant,
                defaultAdminEmail,
                "Administrador",
                "Vantiq",
                passwordHashService.hash(defaultAdminPassword),
                true,
                Instant.now());
        admin.addRole(adminRole);
        userRepository.save(admin);
    }
}
