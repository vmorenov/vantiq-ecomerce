package com.vantiq.ecommerce.modules.bff.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.vantiq.ecommerce.modules.auth.dto.AuthUserResponse;
import com.vantiq.ecommerce.modules.auth.dto.LoginRequest;
import com.vantiq.ecommerce.modules.auth.dto.LoginResponse;
import com.vantiq.ecommerce.modules.auth.dto.PasswordRecoveryRequest;
import com.vantiq.ecommerce.modules.auth.dto.PasswordRecoveryResponse;
import com.vantiq.ecommerce.modules.auth.dto.PasswordResetConfirmRequest;
import com.vantiq.ecommerce.modules.auth.dto.RefreshTokenRequest;
import com.vantiq.ecommerce.modules.auth.service.AuthService;
import com.vantiq.ecommerce.modules.users.dto.RegisterRequest;

@RestController
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/api/auth/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/api/auth/register")
    public LoginResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/api/auth/refresh")
    public LoginResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.refresh(request.refreshToken());
    }

    @PostMapping("/api/auth/password-recovery/request")
    public PasswordRecoveryResponse requestPasswordRecovery(@Valid @RequestBody PasswordRecoveryRequest request) {
        return authService.requestPasswordRecovery(request);
    }

    @PostMapping("/api/auth/password-recovery/confirm")
    public void confirmPasswordReset(@Valid @RequestBody PasswordResetConfirmRequest request) {
        authService.confirmPasswordReset(request);
    }

    @GetMapping("/api/auth/me")
    public AuthUserResponse me(@RequestHeader(name = "Authorization", required = false) String authorization) {
        return authService.currentUser(authorization);
    }
}
