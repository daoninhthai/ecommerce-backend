package com.daoninhthai.ecommerce.controller;

import com.daoninhthai.ecommerce.service.BulkService;
import com.daoninhthai.ecommerce.service.ExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/bulk")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class BulkController {

    private final BulkService bulkService;
    private final ExportService exportService;

    @PostMapping("/import/products")
    public ResponseEntity<Map<String, Object>> importProducts(@RequestParam("file") MultipartFile file) {
        int count = bulkService.importProductsFromCsv(file);
        return ResponseEntity.ok(Map.of("imported", count, "message", "Successfully imported " + count + " products"));
    }

    @PutMapping("/prices")
    public ResponseEntity<Map<String, Object>> bulkUpdatePrices(@RequestBody Map<Long, BigDecimal> priceUpdates) {
        int count = bulkService.bulkUpdatePrices(priceUpdates);
        return ResponseEntity.ok(Map.of("updated", count));
    }

    @PutMapping("/stock")
    public ResponseEntity<Map<String, Object>> bulkUpdateStock(@RequestBody Map<Long, Integer> stockUpdates) {
        int count = bulkService.bulkUpdateStock(stockUpdates);
        return ResponseEntity.ok(Map.of("updated", count));
    }

    @GetMapping("/export/products")
    public ResponseEntity<byte[]> exportProducts() {
        String csv = exportService.exportProductsToCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=products.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv.getBytes());
    }

    @GetMapping("/export/orders")
    public ResponseEntity<byte[]> exportOrders() {
        String csv = exportService.exportOrdersToCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=orders.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv.getBytes());
    }
}
