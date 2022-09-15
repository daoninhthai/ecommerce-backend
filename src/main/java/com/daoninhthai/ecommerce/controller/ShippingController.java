package com.daoninhthai.ecommerce.controller;

import com.daoninhthai.ecommerce.dto.ShipmentDTO;
import com.daoninhthai.ecommerce.service.ShippingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/shipping")
@RequiredArgsConstructor
public class ShippingController {

    private final ShippingService shippingService;

    @PostMapping("/calculate")
    public ResponseEntity<Map<String, BigDecimal>> calculateShippingCost(
            @RequestBody ShipmentDTO.ShippingCostRequest request) {
        BigDecimal cost = shippingService.calculateShippingCost(
                request.getDestination(), request.getWeight(), request.getMethod());
        return ResponseEntity.ok(Map.of("shippingCost", cost));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ShipmentDTO> createShipment(@RequestBody ShipmentDTO.CreateShipmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(shippingService.createShipment(request));
    }

    @GetMapping("/track/{trackingNumber}")
    public ResponseEntity<ShipmentDTO> trackShipment(@PathVariable String trackingNumber) {
        return ResponseEntity.ok(shippingService.trackShipment(trackingNumber));
    }

    @PutMapping("/{shipmentId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ShipmentDTO> updateTracking(
            @PathVariable Long shipmentId,
            @RequestParam String status) {
        return ResponseEntity.ok(shippingService.updateTracking(shipmentId, status));
    }
}
