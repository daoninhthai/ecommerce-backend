package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.dto.ProductDTO;
import com.daoninhthai.ecommerce.entity.Product;
import com.daoninhthai.ecommerce.entity.RecentlyViewed;
import com.daoninhthai.ecommerce.entity.User;
import com.daoninhthai.ecommerce.exception.ResourceNotFoundException;
import com.daoninhthai.ecommerce.repository.ProductRepository;
import com.daoninhthai.ecommerce.repository.RecentlyViewedRepository;
import com.daoninhthai.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecentlyViewedService {

    private final RecentlyViewedRepository recentlyViewedRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ProductService productService;

    @Transactional
    public void addView(Long userId, Long productId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        Optional<RecentlyViewed> existing = recentlyViewedRepository.findByUserIdAndProductId(userId, productId);

        if (existing.isPresent()) {
            existing.get().setViewedAt(LocalDateTime.now());
            recentlyViewedRepository.save(existing.get());
        } else {
            RecentlyViewed view = RecentlyViewed.builder()
                    .user(user)
                    .product(product)
                    .viewedAt(LocalDateTime.now())
                    .build();
            recentlyViewedRepository.save(view);
        }
        log.debug("Recorded view for user {} on product {}", userId, productId);
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getRecentlyViewed(Long userId, int limit) {
        return recentlyViewedRepository.findByUserIdOrderByViewedAtDesc(userId, PageRequest.of(0, limit))
                .stream()
                .map(rv -> productService.mapToDTO(rv.getProduct()))
                .collect(Collectors.toList());
    }
}
