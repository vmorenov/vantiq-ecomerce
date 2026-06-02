package com.vantiq.ecommerce.modules.auth.service;

import java.util.Comparator;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vantiq.ecommerce.modules.auth.config.JwtProperties;
import com.vantiq.ecommerce.modules.auth.dto.AuthUserResponse;
import com.vantiq.ecommerce.modules.auth.dto.LoginRequest;
import com.vantiq.ecommerce.modules.auth.dto.LoginResponse;
import com.vantiq.ecommerce.modules.auth.dto.PasswordRecoveryRequest;
import com.vantiq.ecommerce.modules.auth.dto.PasswordRecoveryResponse;
import com.vantiq.ecommerce.modules.auth.dto.PasswordResetConfirmRequest;
import com.vantiq.ecommerce.modules.auth.entity.PasswordResetToken;
import com.vantiq.ecommerce.modules.auth.entity.RefreshToken;
import com.vantiq.ecommerce.modules.auth.repository.PasswordResetTokenRepository;
import com.vantiq.ecommerce.modules.auth.repository.RefreshTokenRepository;
import com.vantiq.ecommerce.modules.tenants.service.TenantService;
import com.vantiq.ecommerce.modules.users.dto.RegisterRequest;
import com.vantiq.ecommerce.modules.users.entity.Role;
import com.vantiq.ecommerce.modules.users.entity.AppUser;
import com.vantiq.ecommerce.modules.users.repository.RoleRepository;
import com.vantiq.ecommerce.modules.users.repository.UserRepository;
import com.vantiq.ecommerce.shared.exception.BusinessException;
import com.vantiq.ecommerce.shared.security.PasswordHashService;

@Service
public class AuthService {

    private static final long LOCAL_TOKEN_TTL_SECONDS = 3600;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordHashService passwordHashService;
    private final JwtTokenService jwtTokenService;
    private final TokenHashService tokenHashService;
    private final JwtProperties jwtProperties;
    private final TenantService tenantService;

    public AuthService(UserRepository userRepository, RoleRepository roleRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordResetTokenRepository passwordResetTokenRepository,
                       PasswordHashService passwordHashService,
                       JwtTokenService jwtTokenService,
                       TokenHashService tokenHashService,
                       JwtProperties jwtProperties,
                       TenantService tenantService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordHashService = passwordHashService;
        this.jwtTokenService = jwtTokenService;
        this.tokenHashService = tokenHashService;
        this.jwtProperties = jwtProperties;
        this.tenantService = tenantService;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        AppUser user = userRepository.findByEmailIgnoreCaseAndActiveTrue(request.email())
                .orElseThrow(() -> invalidCredentials());

        if (!passwordHashService.matches(request.password(), user.getPasswordHash())) {
            throw invalidCredentials();
        }

        return issueSession(user);
    }

    public AuthUserResponse currentUser(String authorization) {
        return toAuthUser(requireUser(authorization));
    }

    public AuthUserResponse getCurrentAdmin() {
        AppUser user = userRepository.findByEmailIgnoreCaseAndActiveTrue("admin@vantiq.local")
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "Usuario administrador no encontrado", HttpStatus.NOT_FOUND));
        return toAuthUser(user);
    }

    @Transactional
    public LoginResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new BusinessException("EMAIL_ALREADY_EXISTS", "El email ya esta registrado", HttpStatus.CONFLICT);
        }

        Role customerRole = roleRepository.findByName("CLIENTE")
                .or(() -> roleRepository.findByName("CUSTOMER"))
                .orElseThrow(() -> new BusinessException("ROLE_NOT_FOUND", "Rol CLIENTE no encontrado", HttpStatus.NOT_FOUND));
        AppUser user = new AppUser(
                UUID.randomUUID(),
                tenantService.getCurrentTenant(),
                request.email(),
                request.name(),
                request.lastName(),
                passwordHashService.hash(request.password()),
                true,
                java.time.Instant.now()
        );
        user.addRole(customerRole);
        userRepository.save(user);

        return issueSession(user);
    }

    @Transactional
    public LoginResponse refresh(String rawRefreshToken) {
        String tokenHash = tokenHashService.hash(rawRefreshToken);
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BusinessException("INVALID_REFRESH_TOKEN", "Refresh token invalido", HttpStatus.UNAUTHORIZED));
        if (refreshToken.isRevoked() || refreshToken.getExpiresAt().isBefore(java.time.Instant.now())) {
            throw new BusinessException("INVALID_REFRESH_TOKEN", "Refresh token expirado", HttpStatus.UNAUTHORIZED);
        }
        refreshToken.revoke();
        return issueSession(refreshToken.getUser());
    }

    @Transactional
    public PasswordRecoveryResponse requestPasswordRecovery(PasswordRecoveryRequest request) {
        var userOptional = userRepository.findByEmailIgnoreCaseAndActiveTrue(request.email());
        if (userOptional.isEmpty()) {
            return new PasswordRecoveryResponse("Si el email existe, se generara una recuperacion.", null);
        }
        String rawToken = tokenHashService.generateOpaqueToken();
        PasswordResetToken resetToken = new PasswordResetToken(
                UUID.randomUUID(),
                userOptional.get(),
                tokenHashService.hash(rawToken),
                java.time.Instant.now().plusSeconds(jwtProperties.passwordResetSeconds()),
                false,
                java.time.Instant.now()
        );
        passwordResetTokenRepository.save(resetToken);
        return new PasswordRecoveryResponse("Token de recuperacion generado para ambiente local.", rawToken);
    }

    @Transactional
    public void confirmPasswordReset(PasswordResetConfirmRequest request) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByTokenHash(tokenHashService.hash(request.token()))
                .orElseThrow(() -> new BusinessException("INVALID_RESET_TOKEN", "Token de recuperacion invalido", HttpStatus.BAD_REQUEST));
        if (resetToken.isUsed() || resetToken.getExpiresAt().isBefore(java.time.Instant.now())) {
            throw new BusinessException("INVALID_RESET_TOKEN", "Token de recuperacion expirado", HttpStatus.BAD_REQUEST);
        }
        resetToken.getUser().updatePasswordHash(passwordHashService.hash(request.newPassword()));
        resetToken.markUsed();
    }

    public AppUser requireUser(String authorization) {
        String userId = parseToken(authorization);
        return userRepository.findById(UUID.fromString(userId))
                .filter(AppUser::isActive)
                .orElseThrow(() -> new BusinessException("UNAUTHORIZED", "Sesion invalida", HttpStatus.UNAUTHORIZED));
    }

    public AppUser requireAdmin(String authorization) {
        AppUser user = requireUser(authorization);
        boolean admin = user.getRoles().stream()
                .anyMatch(role -> java.util.Set.of("ADMIN", "SUPER_ADMIN", "TENANT_ADMIN").contains(role.getName()));
        if (!admin) {
            throw new BusinessException("FORBIDDEN", "Usuario sin permisos de administrador", HttpStatus.FORBIDDEN);
        }
        return user;
    }

    private AuthUserResponse toAuthUser(AppUser user) {
        return new AuthUserResponse(
                user.getId().toString(),
                user.getEmail(),
                user.getName(),
                user.getLastName(),
                user.getRoles().stream().map(Role::getName).sorted(Comparator.naturalOrder()).toList(),
                tenantService.toResponse(user.getTenant())
        );
    }

    private BusinessException invalidCredentials() {
        return new BusinessException("INVALID_CREDENTIALS", "Credenciales invalidas", HttpStatus.UNAUTHORIZED);
    }

    private LoginResponse issueSession(AppUser user) {
        String accessToken = jwtTokenService.createAccessToken(user.getId(), user.getEmail());
        String refreshToken = tokenHashService.generateOpaqueToken();
        refreshTokenRepository.save(new RefreshToken(
                UUID.randomUUID(),
                user,
                tokenHashService.hash(refreshToken),
                java.time.Instant.now().plusSeconds(jwtProperties.refreshTokenSeconds()),
                false,
                java.time.Instant.now()
        ));
        return new LoginResponse(accessToken, refreshToken, "Bearer", jwtProperties.accessTokenSeconds(), toAuthUser(user));
    }

    private String parseToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BusinessException("UNAUTHORIZED", "Sesion requerida", HttpStatus.UNAUTHORIZED);
        }
        return jwtTokenService.parseUserId(authorization.substring("Bearer ".length())).toString();
    }
}
