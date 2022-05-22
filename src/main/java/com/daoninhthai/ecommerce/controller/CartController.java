package com.daoninhthai.ecommerce.controller;

import com.daoninhthai.ecommerce.dto.ApiResponse;
import com.daoninhthai.ecommerce.dto.CartDTO;
import com.daoninhthai.ecommerce.security.UserPrincipal;
import com.daoninhthai.ecommerce.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartDTO> getCart(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(cartService.getCart(currentUser.getId()));
    }

    @PostMapping("/items")
    public ResponseEntity<CartDTO> addItem(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestBody CartDTO.AddToCartRequest request) {
        return ResponseEntity.ok(cartService.addItem(
                currentUser.getId(),
                request.getProductId(),
                request.getQuantity() != null ? request.getQuantity() : 1
        ));
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartDTO> updateQuantity(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long itemId,
            @RequestBody CartDTO.UpdateQuantityRequest request) {
        return ResponseEntity.ok(cartService.updateQuantity(
                currentUser.getId(), itemId, request.getQuantity()
        ));
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<CartDTO> removeItem(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long itemId) {
        return ResponseEntity.ok(cartService.removeItem(currentUser.getId(), itemId));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse> clearCart(@AuthenticationPrincipal UserPrincipal currentUser) {
        cartService.clearCart(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Cart cleared"));
    }

    @PostMapping("/merge")
    public ResponseEntity<CartDTO> mergeGuestCart(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam String sessionId) {
        return ResponseEntity.ok(cartService.mergeGuestCart(currentUser.getId(), sessionId));
    }
}
