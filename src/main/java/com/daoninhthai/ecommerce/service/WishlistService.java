package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.dto.ProductDTO;
import com.daoninhthai.ecommerce.entity.*;
import com.daoninhthai.ecommerce.exception.BadRequestException;
import com.daoninhthai.ecommerce.exception.ResourceNotFoundException;
import com.daoninhthai.ecommerce.repository.ProductRepository;
import com.daoninhthai.ecommerce.repository.UserRepository;
import com.daoninhthai.ecommerce.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartService cartService;
    private final ProductService productService;

    @Transactional(readOnly = true)
    public List<ProductDTO> getWishlist(Long userId) {
        Wishlist wishlist = wishlistRepository.findByUserIdWithItems(userId)
                .orElse(Wishlist.builder().items(new ArrayList<>()).build());

        return wishlist.getItems().stream()
                .map(item -> productService.mapToDTO(item.getProduct()))
                .collect(Collectors.toList());
    }

    @Transactional
    public void addToWishlist(Long userId, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        Wishlist wishlist = getOrCreateWishlist(userId);

        boolean alreadyExists = wishlist.getItems().stream()
                .anyMatch(item -> item.getProduct().getId().equals(productId));

        if (alreadyExists) {
            throw new BadRequestException("Product already in wishlist");
        }

        WishlistItem item = WishlistItem.builder()
                .product(product)
                .build();
        wishlist.addItem(item);
        wishlistRepository.save(wishlist);
        log.info("Added product {} to wishlist for user {}", productId, userId);
    }

    @Transactional
    public void removeFromWishlist(Long userId, Long productId) {
        Wishlist wishlist = wishlistRepository.findByUserIdWithItems(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist not found"));

        WishlistItem item = wishlist.getItems().stream()
                .filter(wi -> wi.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Product not found in wishlist"));

        wishlist.removeItem(item);
        wishlistRepository.save(wishlist);
        log.info("Removed product {} from wishlist for user {}", productId, userId);
    }

    @Transactional
    public void moveToCart(Long userId, Long productId) {
        removeFromWishlist(userId, productId);
        cartService.addItem(userId, productId, 1);
        log.info("Moved product {} from wishlist to cart for user {}", productId, userId);
    }

    private Wishlist getOrCreateWishlist(Long userId) {
        return wishlistRepository.findByUserIdWithItems(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
                    Wishlist newWishlist = Wishlist.builder()
                            .user(user)
                            .items(new ArrayList<>())
                            .build();
                    return wishlistRepository.save(newWishlist);
                });
    }
}
