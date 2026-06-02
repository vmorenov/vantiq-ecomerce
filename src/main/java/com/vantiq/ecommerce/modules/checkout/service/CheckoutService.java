package com.vantiq.ecommerce.modules.checkout.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vantiq.ecommerce.modules.checkout.dto.CheckoutRequest;
import com.vantiq.ecommerce.modules.checkout.dto.CheckoutResponse;
import com.vantiq.ecommerce.modules.checkout.dto.ShippingMethod;
import com.vantiq.ecommerce.modules.orders.OrderStatus;
import com.vantiq.ecommerce.modules.orders.entity.Order;
import com.vantiq.ecommerce.modules.orders.entity.OrderItem;
import com.vantiq.ecommerce.modules.orders.repository.OrderRepository;
import com.vantiq.ecommerce.modules.payments.PaymentStatus;
import com.vantiq.ecommerce.modules.payments.dto.WebpayCreateResponse;
import com.vantiq.ecommerce.modules.payments.entity.Payment;
import com.vantiq.ecommerce.modules.payments.repository.PaymentRepository;
import com.vantiq.ecommerce.modules.payments.service.WebpayClient;
import com.vantiq.ecommerce.modules.products.entity.Product;
import com.vantiq.ecommerce.modules.products.repository.ProductRepository;
import com.vantiq.ecommerce.modules.tenants.entity.Tenant;
import com.vantiq.ecommerce.modules.tenants.service.TenantService;
import com.vantiq.ecommerce.modules.users.entity.AppUser;
import com.vantiq.ecommerce.shared.exception.BusinessException;

@Service
public class CheckoutService {

    private final TenantService tenantService;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final WebpayClient webpayClient;

    public CheckoutService(TenantService tenantService, ProductRepository productRepository,
                           OrderRepository orderRepository, PaymentRepository paymentRepository,
                           WebpayClient webpayClient) {
        this.tenantService = tenantService;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.webpayClient = webpayClient;
    }

    @Transactional
    public CheckoutResponse checkout(AppUser user, CheckoutRequest request) {
        validateShipping(request);
        Tenant tenant = tenantService.getCurrentTenant();
        Instant now = Instant.now();
        String orderNumber = buildOrderNumber();
        Order order = new Order(UUID.randomUUID(), tenant, user, orderNumber, OrderStatus.PENDING_PAYMENT,
                BigDecimal.ZERO, request.customer().name(), request.customer().rut(), request.customer().phone(),
                request.shipping().method().name(), normalizedAddress(request), now, now);

        BigDecimal total = BigDecimal.ZERO;
        for (var item : request.items()) {
            Product product = productRepository.findByIdAndTenantIdAndActiveTrue(UUID.fromString(item.productId()), tenant.getId())
                    .orElseThrow(() -> new BusinessException("PRODUCT_NOT_FOUND", "Producto no encontrado", HttpStatus.NOT_FOUND));
            if (item.quantity() > product.getStock()) {
                throw new BusinessException("INSUFFICIENT_STOCK", "Stock insuficiente para " + product.getName(), HttpStatus.CONFLICT);
            }
            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(item.quantity()));
            order.addItem(new OrderItem(UUID.randomUUID(), order, product, product.getName(), product.getSku(),
                    product.getPrice(), item.quantity(), lineTotal));
            product.reduceStock(item.quantity());
            total = total.add(lineTotal);
        }

        order.updateTotal(total);
        Order savedOrder = orderRepository.save(order);

        Payment payment = new Payment(UUID.randomUUID(), savedOrder, "WEBPAY", PaymentStatus.INITIATED,
                total, orderNumber, "session-" + user.getId(), now, now);
        payment = paymentRepository.save(payment);

        WebpayCreateResponse webpayResponse = webpayClient.create(orderNumber, payment.getSessionId(), total);
        payment.setRedirect(webpayResponse.token(), webpayResponse.url());
        paymentRepository.save(payment);

        return new CheckoutResponse(
                savedOrder.getId().toString(),
                savedOrder.getOrderNumber(),
                payment.getId().toString(),
                "WEBPAY",
                payment.getRedirectUrl(),
                payment.getToken()
        );
    }

    private String buildOrderNumber() {
        return "VQ" + System.currentTimeMillis();
    }

    private void validateShipping(CheckoutRequest request) {
        if (request.shipping().method() == null) {
            throw new BusinessException("SHIPPING_METHOD_REQUIRED", "Debes seleccionar un metodo de despacho", HttpStatus.BAD_REQUEST);
        }
        if (request.shipping().method() == ShippingMethod.HOME_DELIVERY && isBlank(request.shipping().address())) {
            throw new BusinessException("SHIPPING_ADDRESS_REQUIRED", "La direccion es obligatoria para envio a domicilio", HttpStatus.BAD_REQUEST);
        }
    }

    private String normalizedAddress(CheckoutRequest request) {
        if (request.shipping().method() == ShippingMethod.STORE_PICKUP) {
            return "Retiro en tienda";
        }
        return request.shipping().address().trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
