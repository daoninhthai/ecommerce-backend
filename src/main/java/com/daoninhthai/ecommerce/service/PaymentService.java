package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.dto.PaymentDTO;
import com.daoninhthai.ecommerce.entity.Order;
import com.daoninhthai.ecommerce.entity.OrderStatus;
import com.daoninhthai.ecommerce.exception.BadRequestException;
import com.daoninhthai.ecommerce.exception.ResourceNotFoundException;
import com.daoninhthai.ecommerce.repository.OrderRepository;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final WebClient stripeWebClient;
    private final OrderRepository orderRepository;

    @Value("${app.stripe.webhook-secret}")
    private String webhookSecret;

    @Transactional
    public PaymentDTO createPaymentIntent(Long orderId, String currency) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BadRequestException("Order is not in PENDING status");
        }

        long amountInCents = order.getTotalAmount().multiply(BigDecimal.valueOf(100)).longValue();

        JsonNode response = stripeWebClient.post()
                .uri("/payment_intents")
                .body(BodyInserters
                        .fromFormData("amount", String.valueOf(amountInCents))
                        .with("currency", currency != null ? currency : "usd")
                        .with("metadata[order_id]", orderId.toString()))
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        if (response == null) {
            throw new BadRequestException("Failed to create payment intent");
        }

        log.info("Created payment intent {} for order {}", response.get("id").asText(), orderId);

        return PaymentDTO.builder()
                .paymentIntentId(response.get("id").asText())
                .clientSecret(response.get("client_secret").asText())
                .amount(order.getTotalAmount())
                .currency(currency != null ? currency : "usd")
                .status(response.get("status").asText())
                .build();
    }

    @Transactional
    public PaymentDTO confirmPayment(String paymentIntentId) {
        JsonNode response = stripeWebClient.post()
                .uri("/payment_intents/{id}/confirm", paymentIntentId)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        if (response == null) {
            throw new BadRequestException("Failed to confirm payment");
        }

        String status = response.get("status").asText();

        if ("succeeded".equals(status)) {
            String orderId = response.get("metadata").get("order_id").asText();
            Order order = orderRepository.findById(Long.parseLong(orderId))
                    .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
            order.setStatus(OrderStatus.PROCESSING);
            orderRepository.save(order);
            log.info("Payment confirmed for order {}", orderId);
        }

        return PaymentDTO.builder()
                .paymentIntentId(paymentIntentId)
                .status(status)
                .build();
    }

    public void handleWebhook(String payload, String sigHeader) {
        log.info("Received Stripe webhook event");
        // In production, verify signature with webhookSecret
        // Process event types: payment_intent.succeeded, payment_intent.payment_failed, etc.
    }

    @Transactional
    public PaymentDTO processRefund(String paymentIntentId, BigDecimal amount, String reason) {
        long amountInCents = amount.multiply(BigDecimal.valueOf(100)).longValue();

        JsonNode response = stripeWebClient.post()
                .uri("/refunds")
                .body(BodyInserters
                        .fromFormData("payment_intent", paymentIntentId)
                        .with("amount", String.valueOf(amountInCents))
                        .with("reason", reason != null ? reason : "requested_by_customer"))
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        if (response == null) {
            throw new BadRequestException("Failed to process refund");
        }

        log.info("Refund processed for payment intent {}", paymentIntentId);

        return PaymentDTO.builder()
                .paymentIntentId(paymentIntentId)
                .amount(amount)
                .status("refunded")
                .build();
    }
}
