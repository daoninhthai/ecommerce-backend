package com.daoninhthai.ecommerce.controller;

import com.daoninhthai.ecommerce.dto.ApiResponse;
import com.daoninhthai.ecommerce.dto.PaymentDTO;
import com.daoninhthai.ecommerce.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create-intent")
    public ResponseEntity<PaymentDTO> createPaymentIntent(@RequestBody PaymentDTO.CreatePaymentRequest request) {
        return ResponseEntity.ok(paymentService.createPaymentIntent(request.getOrderId(), request.getCurrency()));
    }

    @PostMapping("/confirm")
    public ResponseEntity<PaymentDTO> confirmPayment(@RequestBody PaymentDTO.ConfirmPaymentRequest request) {
        return ResponseEntity.ok(paymentService.confirmPayment(request.getPaymentIntentId()));
    }

    @PostMapping("/webhook")
    public ResponseEntity<ApiResponse> handleWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {
        paymentService.handleWebhook(payload, sigHeader);
        return ResponseEntity.ok(ApiResponse.success("Webhook processed"));
    }

    @PostMapping("/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaymentDTO> processRefund(@RequestBody PaymentDTO.RefundRequest request) {
        return ResponseEntity.ok(paymentService.processRefund(
                request.getPaymentIntentId(), request.getAmount(), request.getReason()));
    }
}
