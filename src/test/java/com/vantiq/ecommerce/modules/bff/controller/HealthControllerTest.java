package com.vantiq.ecommerce.modules.bff.controller;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class HealthControllerTest {

    @Test
    void healthReturnsBffStatus() {
        HealthController controller = new HealthController();

        var response = controller.health();

        assertThat(response.status()).isEqualTo("UP");
        assertThat(response.service()).isEqualTo("vantiq-ecommerce-bff");
    }
}

