package com.example.ecommerce.ecommerce.service;

import com.example.ecommerce.ecommerce.dto.PaymentRequest;
import com.example.ecommerce.ecommerce.model.Order;
import com.example.ecommerce.ecommerce.model.Payment;
import com.example.ecommerce.ecommerce.repository.PaymentRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
public class PaymentService {
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private OrderService orderService;
    
    @Value("${stripe.api.key}")
    private String stripeApiKey;
    
    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeApiKey;
    }
    
    public Payment createPayment(PaymentRequest request) throws StripeException {
        // Validate order exists and is in CREATED status
        Order order = orderService.getOrder(request.getOrderId());
        
        if (!"CREATED".equals(order.getStatus())) {
            throw new RuntimeException("Order is not in CREATED status");
        }
        
        // Create Stripe PaymentIntent
        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount((long) (request.getAmount() * 100)) // Stripe uses cents
                .setCurrency(request.getCurrency() != null ? request.getCurrency().toLowerCase() : "inr")
                .putMetadata("orderId", order.getId())
                .setAutomaticPaymentMethods(
                        PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                .setEnabled(true)
                                .build()
                )
                .build();
        
        PaymentIntent paymentIntent = PaymentIntent.create(params);
        
        // Create payment record
        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setCurrency(request.getCurrency() != null ? request.getCurrency() : "inr");
        payment.setStatus("PENDING");
        payment.setPaymentId(paymentIntent.getId());
        payment.setStripePaymentIntentId(paymentIntent.getId());
        payment.setClientSecret(paymentIntent.getClientSecret());
        payment.setCreatedAt(Instant.now());
        
        return paymentRepository.save(payment);
    }
    
    public void updatePaymentStatus(String orderId, String status, String paymentId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found for order: " + orderId));
        
        payment.setStatus(status);
        if (paymentId != null) {
            payment.setPaymentId(paymentId);
        }
        paymentRepository.save(payment);
        
        // Update order status based on payment status
        if ("SUCCESS".equals(status)) {
            orderService.updateOrderStatus(orderId, "PAID");
        } else if ("FAILED".equals(status)) {
            orderService.updateOrderStatus(orderId, "FAILED");
        }
    }
    
    public void updatePaymentStatusByStripeId(String stripePaymentIntentId, String status) {
        Payment payment = paymentRepository.findByStripePaymentIntentId(stripePaymentIntentId)
                .orElseThrow(() -> new RuntimeException("Payment not found for Stripe ID: " + stripePaymentIntentId));
        
        payment.setStatus(status);
        paymentRepository.save(payment);
        
        // Update order status based on payment status
        if ("succeeded".equals(status)) {
            orderService.updateOrderStatus(payment.getOrderId(), "PAID");
        } else if ("failed".equals(status)) {
            orderService.updateOrderStatus(payment.getOrderId(), "FAILED");
        }
    }
}
