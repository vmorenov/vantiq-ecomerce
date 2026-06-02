package com.vantiq.ecommerce.modules.payments.service;

import java.math.BigDecimal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vantiq.ecommerce.modules.orders.entity.Order;
import com.vantiq.ecommerce.modules.orders.repository.OrderRepository;
import com.vantiq.ecommerce.modules.payments.PaymentStatus;
import com.vantiq.ecommerce.modules.payments.dto.AccountingSummaryResponse;
import com.vantiq.ecommerce.modules.payments.dto.PaymentConfirmResponse;
import com.vantiq.ecommerce.modules.payments.dto.WebpayCommitResponse;
import com.vantiq.ecommerce.modules.payments.entity.Payment;
import com.vantiq.ecommerce.modules.payments.repository.PaymentRepository;
import com.vantiq.ecommerce.modules.tenants.service.TenantService;
import com.vantiq.ecommerce.shared.exception.BusinessException;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final TenantService tenantService;
    private final WebpayClient webpayClient;
    private final ObjectMapper objectMapper;

    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository,
                          TenantService tenantService, WebpayClient webpayClient, ObjectMapper objectMapper) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.tenantService = tenantService;
        this.webpayClient = webpayClient;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public PaymentConfirmResponse confirm(String token) {
        Payment payment = paymentRepository.findByToken(token)
                .orElseThrow(() -> new BusinessException("PAYMENT_NOT_FOUND", "Pago no encontrado", HttpStatus.NOT_FOUND));
        WebpayCommitResponse response = webpayClient.commit(token);
        String raw = toJson(response);
        Order order = payment.getOrder();

        if (Integer.valueOf(0).equals(response.responseCode()) && "AUTHORIZED".equals(response.status())) {
            payment.authorize(response.authorizationCode(), response.responseCode(), response.paymentTypeCode(),
                    response.cardDetail() == null ? null : response.cardDetail().get("card_number"),
                    response.accountingDate(), response.transactionDate(), raw);
            order.markPaid();
        } else {
            payment.reject(response.responseCode(), raw);
            order.markFailed();
        }
        orderRepository.save(order);
        paymentRepository.save(payment);

        return new PaymentConfirmResponse(order.getOrderNumber(), payment.getStatus().name(),
                payment.getAuthorizationCode(), payment.getPaymentTypeCode(), payment.getCardLastDigits());
    }

    public AccountingSummaryResponse accountingSummary() {
        var tenantId = tenantService.getCurrentTenant().getId();
        BigDecimal authorized = paymentRepository.sumByTenantAndStatus(tenantId, PaymentStatus.AUTHORIZED);
        BigDecimal rejected = paymentRepository.sumByTenantAndStatus(tenantId, PaymentStatus.REJECTED);
        return new AccountingSummaryResponse(
                authorized,
                rejected,
                paymentRepository.countByOrderTenantIdAndStatus(tenantId, PaymentStatus.AUTHORIZED),
                paymentRepository.countByOrderTenantIdAndStatus(tenantId, PaymentStatus.REJECTED)
        );
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            return "{}";
        }
    }
}

