package com.daoninhthai.ecommerce.controller;

import com.daoninhthai.ecommerce.dto.ApiResponse;
import com.daoninhthai.ecommerce.dto.ProductDTO;
import com.daoninhthai.ecommerce.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PutMapping("/{productId}/stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<ApiResponse> updateStock(
            @PathVariable Long productId,
            @RequestParam int quantity,
            @RequestParam(defaultValue = "Manual update") String reason) {
        inventoryService.updateStock(productId, quantity, reason);
        return ResponseEntity.ok(ApiResponse.success("Stock updated"));
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<List<ProductDTO>> getLowStockProducts(
            @RequestParam(defaultValue = "10") int threshold) {
        return ResponseEntity.ok(inventoryService.getLowStockProducts(threshold));
    }

    @GetMapping("/{productId}/availability")
    public ResponseEntity<Map<String, Object>> checkAvailability(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "1") int quantity) {
        boolean available = inventoryService.checkAvailability(productId, quantity);
        return ResponseEntity.ok(Map.of(
                "productId", productId,
                "quantity", quantity,
                "available", available
        ));
    }
}
