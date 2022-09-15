package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.dto.ShipmentDTO;
import com.daoninhthai.ecommerce.entity.Order;
import com.daoninhthai.ecommerce.entity.OrderStatus;
import com.daoninhthai.ecommerce.entity.Shipment;
import com.daoninhthai.ecommerce.exception.BadRequestException;
import com.daoninhthai.ecommerce.exception.ResourceNotFoundException;
import com.daoninhthai.ecommerce.repository.OrderRepository;
import com.daoninhthai.ecommerce.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShippingService {

    private final ShipmentRepository shipmentRepository;
    private final OrderRepository orderRepository;

    public BigDecimal calculateShippingCost(String destination, double weight, String method) {
        BigDecimal baseCost;
        switch (method != null ? method.toLowerCase() : "standard") {
            case "express":
                baseCost = BigDecimal.valueOf(50000);
                break;
            case "overnight":
                baseCost = BigDecimal.valueOf(100000);
                break;
            default:
                baseCost = BigDecimal.valueOf(25000);
        }

        // Add weight-based cost
        BigDecimal weightCost = BigDecimal.valueOf(weight * 5000);
        return baseCost.add(weightCost);
    }

    @Transactional
    public ShipmentDTO createShipment(ShipmentDTO.CreateShipmentRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", request.getOrderId()));

        if (order.getStatus() != OrderStatus.PROCESSING) {
            throw new BadRequestException("Order must be in PROCESSING status to create shipment");
        }

        String trackingNumber = request.getTrackingNumber() != null
                ? request.getTrackingNumber()
                : "TRK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Shipment shipment = Shipment.builder()
                .order(order)
                .carrier(request.getCarrier())
                .trackingNumber(trackingNumber)
                .status("SHIPPED")
                .shippedAt(LocalDateTime.now())
                .estimatedDelivery(LocalDateTime.now().plusDays(3))
                .build();

        order.setStatus(OrderStatus.SHIPPED);
        order.setTrackingNumber(trackingNumber);
        orderRepository.save(order);

        Shipment saved = shipmentRepository.save(shipment);
        log.info("Created shipment {} for order {}", trackingNumber, request.getOrderId());
        return mapToDTO(saved);
    }

    @Transactional(readOnly = true)
    public ShipmentDTO trackShipment(String trackingNumber) {
        Shipment shipment = shipmentRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", "trackingNumber", trackingNumber));
        return mapToDTO(shipment);
    }

    @Transactional
    public ShipmentDTO updateTracking(Long shipmentId, String status) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", "id", shipmentId));

        shipment.setStatus(status);
        if ("DELIVERED".equals(status)) {
            shipment.setDeliveredAt(LocalDateTime.now());
            Order order = shipment.getOrder();
            order.setStatus(OrderStatus.DELIVERED);
            orderRepository.save(order);
        }

        Shipment updated = shipmentRepository.save(shipment);
        log.info("Updated shipment {} status to {}", shipmentId, status);
        return mapToDTO(updated);
    }

    private ShipmentDTO mapToDTO(Shipment shipment) {
        return ShipmentDTO.builder()
                .id(shipment.getId())
                .orderId(shipment.getOrder().getId())
                .trackingNumber(shipment.getTrackingNumber())
                .carrier(shipment.getCarrier())
                .shippingCost(shipment.getShippingCost())
                .status(shipment.getStatus())
                .estimatedDelivery(shipment.getEstimatedDelivery())
                .shippedAt(shipment.getShippedAt())
                .deliveredAt(shipment.getDeliveredAt())
                .build();
    }
}
