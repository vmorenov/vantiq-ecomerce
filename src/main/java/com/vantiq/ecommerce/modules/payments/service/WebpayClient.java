package com.vantiq.ecommerce.modules.payments.service;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.vantiq.ecommerce.modules.payments.config.WebpayProperties;
import com.vantiq.ecommerce.modules.payments.dto.WebpayCommitResponse;
import com.vantiq.ecommerce.modules.payments.dto.WebpayCreateRequest;
import com.vantiq.ecommerce.modules.payments.dto.WebpayCreateResponse;

@Component
public class WebpayClient {

    private static final String API_KEY_ID = "Tbk-Api-Key-Id";
    private static final String API_KEY_SECRET = "Tbk-Api-Key-Secret";
    private final WebpayProperties properties;
    private final RestClient restClient;

    public WebpayClient(WebpayProperties properties, RestClient.Builder builder) {
        this.properties = properties;
        this.restClient = builder.baseUrl(properties.host()).build();
    }

    public WebpayCreateResponse create(String buyOrder, String sessionId, java.math.BigDecimal amount) {
        return restClient.post()
                .uri("/rswebpaytransaction/api/webpay/v1.2/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .header(API_KEY_ID, properties.commerceCode())
                .header(API_KEY_SECRET, properties.apiKey())
                .body(new WebpayCreateRequest(buyOrder, sessionId, amount, properties.returnUrl()))
                .retrieve()
                .body(WebpayCreateResponse.class);
    }

    public WebpayCommitResponse commit(String token) {
        return restClient.put()
                .uri("/rswebpaytransaction/api/webpay/v1.2/transactions/{token}", token)
                .contentType(MediaType.APPLICATION_JSON)
                .header(API_KEY_ID, properties.commerceCode())
                .header(API_KEY_SECRET, properties.apiKey())
                .retrieve()
                .body(WebpayCommitResponse.class);
    }
}

