package com.vantiq.ecommerce.modules.payments.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.vantiq.ecommerce.modules.orders.entity.Order;
import com.vantiq.ecommerce.modules.payments.PaymentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(nullable = false)
    private String provider;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false, unique = true, length = 26)
    private String buyOrder;

    @Column(nullable = false, length = 61)
    private String sessionId;

    private String token;
    private String redirectUrl;
    private String authorizationCode;
    private Integer responseCode;
    private String paymentTypeCode;
    private String cardLastDigits;
    private String accountingDate;
    private String transactionDate;

    @Column(columnDefinition = "TEXT")
    private String rawResponse;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected Payment() {
    }

    public Payment(UUID id, Order order, String provider, PaymentStatus status, BigDecimal amount,
                   String buyOrder, String sessionId, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.order = order;
        this.provider = provider;
        this.status = status;
        this.amount = amount;
        this.buyOrder = buyOrder;
        this.sessionId = sessionId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getBuyOrder() {
        return buyOrder;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getToken() {
        return token;
    }

    public String getRedirectUrl() {
        return redirectUrl;
    }

    public String getAuthorizationCode() {
        return authorizationCode;
    }

    public String getPaymentTypeCode() {
        return paymentTypeCode;
    }

    public String getCardLastDigits() {
        return cardLastDigits;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setRedirect(String token, String redirectUrl) {
        this.token = token;
        this.redirectUrl = redirectUrl;
        this.updatedAt = Instant.now();
    }

    public void authorize(String authorizationCode, Integer responseCode, String paymentTypeCode,
                          String cardLastDigits, String accountingDate, String transactionDate, String rawResponse) {
        this.status = PaymentStatus.AUTHORIZED;
        this.authorizationCode = authorizationCode;
        this.responseCode = responseCode;
        this.paymentTypeCode = paymentTypeCode;
        this.cardLastDigits = cardLastDigits;
        this.accountingDate = accountingDate;
        this.transactionDate = transactionDate;
        this.rawResponse = rawResponse;
        this.updatedAt = Instant.now();
    }

    public void reject(Integer responseCode, String rawResponse) {
        this.status = PaymentStatus.REJECTED;
        this.responseCode = responseCode;
        this.rawResponse = rawResponse;
        this.updatedAt = Instant.now();
    }

    public void fail(String rawResponse) {
        this.status = PaymentStatus.FAILED;
        this.rawResponse = rawResponse;
        this.updatedAt = Instant.now();
    }
}
