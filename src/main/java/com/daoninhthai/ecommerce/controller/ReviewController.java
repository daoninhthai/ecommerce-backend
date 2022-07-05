package com.daoninhthai.ecommerce.controller;

import com.daoninhthai.ecommerce.dto.ReviewDTO;
import com.daoninhthai.ecommerce.security.UserPrincipal;
import com.daoninhthai.ecommerce.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/products/{productId}/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping
    public ResponseEntity<Page<ReviewDTO>> getReviews(
            @PathVariable Long productId,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(reviewService.getReviewsByProduct(productId, pageable));
    }

    @PostMapping
    public ResponseEntity<ReviewDTO> createReview(
            @PathVariable Long productId,
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody ReviewDTO reviewDTO) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.createReview(productId, currentUser.getId(), reviewDTO));
    }

    @GetMapping("/average-rating")
    public ResponseEntity<Map<String, Object>> getAverageRating(@PathVariable Long productId) {
        return ResponseEntity.ok(Map.of(
                "productId", productId,
                "averageRating", reviewService.getAverageRating(productId)
        ));
    }

    @GetMapping("/can-review")
    public ResponseEntity<Map<String, Boolean>> canReview(
            @PathVariable Long productId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(Map.of(
                "canReview", reviewService.canReview(productId, currentUser.getId())
        ));
    }
}
