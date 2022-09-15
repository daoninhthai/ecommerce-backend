package com.daoninhthai.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShipmentDTO {

    private Long id;
    private Long orderId;
    private String trackingNumber;
    private String carrier;
    private BigDecimal shippingCost;
    private String status;
    private LocalDateTime estimatedDelivery;
    private LocalDateTime shippedAt;
    private LocalDateTime deliveredAt;

    @Data
    public static class CreateShipmentRequest {
        private Long orderId;
        private String carrier;
        private String trackingNumber;
    }

    @Data
    public static class ShippingCostRequest {
        private String destination;
        private Double weight;
        private String method;
    }
}
