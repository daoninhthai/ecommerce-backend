package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.dto.ReviewDTO;
import com.daoninhthai.ecommerce.entity.Product;
import com.daoninhthai.ecommerce.entity.Review;
import com.daoninhthai.ecommerce.entity.User;
import com.daoninhthai.ecommerce.exception.BadRequestException;
import com.daoninhthai.ecommerce.exception.ResourceNotFoundException;
import com.daoninhthai.ecommerce.repository.OrderRepository;
import com.daoninhthai.ecommerce.repository.ProductRepository;
import com.daoninhthai.ecommerce.repository.ReviewRepository;
import com.daoninhthai.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public ReviewDTO createReview(Long productId, Long userId, ReviewDTO dto) {
        if (reviewRepository.existsByProductIdAndUserId(productId, userId)) {
            throw new BadRequestException("You have already reviewed this product");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        boolean hasPurchased = canReview(productId, userId);

        Review review = Review.builder()
                .product(product)
                .user(user)
                .rating(dto.getRating())
                .title(dto.getTitle())
                .comment(dto.getComment())
                .verified(hasPurchased)
                .build();

        Review saved = reviewRepository.save(review);

        // Update product rating
        updateProductRating(productId);

        log.info("User {} reviewed product {} with rating {}", userId, productId, dto.getRating());
        return mapToDTO(saved);
    }

    @Transactional(readOnly = true)
    public Page<ReviewDTO> getReviewsByProduct(Long productId, Pageable pageable) {
        return reviewRepository.findByProductIdOrderByCreatedAtDesc(productId, pageable)
                .map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public Double getAverageRating(Long productId) {
        Double avg = reviewRepository.getAverageRatingByProductId(productId);
        return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
    }

    public boolean canReview(Long productId, Long userId) {
        return orderRepository.countDeliveredOrdersForProductAndUser(productId, userId) > 0;
    }

    private void updateProductRating(Long productId) {
        Double avgRating = reviewRepository.getAverageRatingByProductId(productId);
        long reviewCount = reviewRepository.countByProductId(productId);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        product.setAverageRating(avgRating != null ? avgRating : 0.0);
        product.setReviewCount((int) reviewCount);
        productRepository.save(product);
    }

    private ReviewDTO mapToDTO(Review review) {
        return ReviewDTO.builder()
                .id(review.getId())
                .productId(review.getProduct().getId())
                .userId(review.getUser().getId())
                .userName(review.getUser().getFullName())
                .rating(review.getRating())
                .title(review.getTitle())
                .comment(review.getComment())
                .verified(review.isVerified())
                .createdAt(review.getCreatedAt())
                .build();
    }
}
