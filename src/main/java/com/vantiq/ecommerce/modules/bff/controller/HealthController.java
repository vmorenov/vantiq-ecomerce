package com.vantiq.ecommerce.modules.bff.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vantiq.ecommerce.modules.bff.dto.HealthResponse;

@RestController
public class HealthController {

    @GetMapping("/api/health")
    HealthResponse health() {
        return new HealthResponse("UP", "vantiq-ecommerce-bff");
    }
}
