package com.daoninhthai.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDTO {

    private String paymentIntentId;
    private String clientSecret;
    private BigDecimal amount;
    private String currency;
    private String status;

    @Data
    public static class CreatePaymentRequest {
        private Long orderId;
        private String currency;
    }

    @Data
    public static class ConfirmPaymentRequest {
        private String paymentIntentId;
    }

    @Data
    public static class RefundRequest {
        private String paymentIntentId;
        private BigDecimal amount;
        private String reason;
    }
}
