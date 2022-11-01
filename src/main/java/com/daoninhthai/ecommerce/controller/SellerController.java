package com.daoninhthai.ecommerce.controller;

import com.daoninhthai.ecommerce.dto.ApiResponse;
import com.daoninhthai.ecommerce.dto.OrderDTO;
import com.daoninhthai.ecommerce.dto.ProductDTO;
import com.daoninhthai.ecommerce.dto.SellerDashboard;
import com.daoninhthai.ecommerce.security.UserPrincipal;
import com.daoninhthai.ecommerce.service.SellerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seller")
@RequiredArgsConstructor
public class SellerController {

    private final SellerService sellerService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> registerAsSeller(@AuthenticationPrincipal UserPrincipal currentUser) {
        sellerService.registerAsSeller(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Successfully registered as seller"));
    }

    @GetMapping("/products")
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    public ResponseEntity<List<ProductDTO>> getMyProducts(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(sellerService.getSellerProducts(currentUser.getId()));
    }

    @GetMapping("/orders")
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    public ResponseEntity<Page<OrderDTO>> getMyOrders(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(sellerService.getSellerOrders(currentUser.getId(), pageable));
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    public ResponseEntity<SellerDashboard> getDashboard(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(sellerService.getDashboard(currentUser.getId()));
    }
}
