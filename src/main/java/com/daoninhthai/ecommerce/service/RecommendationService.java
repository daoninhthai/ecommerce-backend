package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.dto.ProductDTO;
import com.daoninhthai.ecommerce.entity.Order;
import com.daoninhthai.ecommerce.entity.OrderItem;
import com.daoninhthai.ecommerce.entity.Product;
import com.daoninhthai.ecommerce.exception.ResourceNotFoundException;
import com.daoninhthai.ecommerce.repository.OrderRepository;
import com.daoninhthai.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final ProductService productService;

    @Transactional(readOnly = true)
    public List<ProductDTO> getRelatedProducts(Long productId, int limit) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        if (product.getCategory() == null) {
            return Collections.emptyList();
        }

        return productRepository.findRelatedProducts(
                        product.getCategory().getId(), productId, PageRequest.of(0, limit))
                .stream()
                .map(productService::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getFrequentlyBoughtTogether(Long productId, int limit) {
        // Find orders containing this product, then find other products in those orders
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        // Simple implementation: find products in same category ordered by rating
        if (product.getCategory() == null) {
            return Collections.emptyList();
        }

        return productRepository.findRelatedProducts(
                        product.getCategory().getId(), productId, PageRequest.of(0, limit))
                .stream()
                .map(productService::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getPersonalizedRecommendations(Long userId, int limit) {
        // Get user's order history to find preferred categories
        List<Order> userOrders = orderRepository.findByUserIdOrderByCreatedAtDesc(
                userId, PageRequest.of(0, 50)).getContent();

        if (userOrders.isEmpty()) {
            // For new users, return featured products
            return productRepository.findByFeaturedTrueAndActiveTrue()
                    .stream()
                    .limit(limit)
                    .map(productService::mapToDTO)
                    .collect(Collectors.toList());
        }

        // Collect categories from purchased products
        Set<Long> purchasedProductIds = new HashSet<>();
        Map<Long, Integer> categoryFrequency = new HashMap<>();

        for (Order order : userOrders) {
            for (OrderItem item : order.getItems()) {
                purchasedProductIds.add(item.getProduct().getId());
                Product p = item.getProduct();
                if (p.getCategory() != null) {
                    categoryFrequency.merge(p.getCategory().getId(), 1, Integer::sum);
                }
            }
        }

        // Sort categories by frequency
        List<Long> topCategoryIds = categoryFrequency.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(3)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // Get products from top categories that user hasn't purchased
        List<ProductDTO> recommendations = new ArrayList<>();
        for (Long categoryId : topCategoryIds) {
            if (recommendations.size() >= limit) break;

            List<Product> categoryProducts = productRepository
                    .findRelatedProducts(categoryId, -1L, PageRequest.of(0, limit));

            for (Product p : categoryProducts) {
                if (recommendations.size() >= limit) break;
                if (!purchasedProductIds.contains(p.getId())) {
                    recommendations.add(productService.mapToDTO(p));
                }
            }
        }

        return recommendations;
    }
}
