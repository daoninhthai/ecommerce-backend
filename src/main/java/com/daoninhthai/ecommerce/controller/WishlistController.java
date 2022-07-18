package com.daoninhthai.ecommerce.controller;

import com.daoninhthai.ecommerce.dto.ApiResponse;
import com.daoninhthai.ecommerce.dto.ProductDTO;
import com.daoninhthai.ecommerce.security.UserPrincipal;
import com.daoninhthai.ecommerce.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    public ResponseEntity<List<ProductDTO>> getWishlist(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(wishlistService.getWishlist(currentUser.getId()));
    }

    @PostMapping("/{productId}")
    public ResponseEntity<ApiResponse> addToWishlist(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long productId) {
        wishlistService.addToWishlist(currentUser.getId(), productId);
        return ResponseEntity.ok(ApiResponse.success("Product added to wishlist"));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse> removeFromWishlist(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long productId) {
        wishlistService.removeFromWishlist(currentUser.getId(), productId);
        return ResponseEntity.ok(ApiResponse.success("Product removed from wishlist"));
    }

    @PostMapping("/{productId}/move-to-cart")
    public ResponseEntity<ApiResponse> moveToCart(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long productId) {
        wishlistService.moveToCart(currentUser.getId(), productId);
        return ResponseEntity.ok(ApiResponse.success("Product moved to cart"));
    }
}
