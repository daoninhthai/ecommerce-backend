package com.daoninhthai.ecommerce.controller;

import com.daoninhthai.ecommerce.dto.AdminDashboardDTO;
import com.daoninhthai.ecommerce.dto.ProductDTO;
import com.daoninhthai.ecommerce.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardDTO> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboard());
    }

    @GetMapping("/reports/sales")
    public ResponseEntity<AdminDashboardDTO.SalesReport> getSalesReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(adminService.getSalesReport(startDate, endDate));
    }

    @GetMapping("/reports/orders")
    public ResponseEntity<Map<String, Object>> getOrderStats() {
        return ResponseEntity.ok(adminService.getOrderStats());
    }

    @GetMapping("/reports/users")
    public ResponseEntity<AdminDashboardDTO.UserGrowth> getUserGrowth() {
        return ResponseEntity.ok(adminService.getUserGrowth());
    }

    @GetMapping("/reports/top-products")
    public ResponseEntity<List<ProductDTO>> getTopProducts(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(adminService.getTopProducts(limit));
    }

    @GetMapping("/reports/revenue-by-category")
    public ResponseEntity<Map<String, BigDecimal>> getRevenueByCategory() {
        return ResponseEntity.ok(adminService.getRevenueByCategory());
    }
}
