package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.dto.OrderDTO;
import com.daoninhthai.ecommerce.dto.ProductDTO;
import com.daoninhthai.ecommerce.dto.SellerDashboard;
import com.daoninhthai.ecommerce.entity.Product;
import com.daoninhthai.ecommerce.entity.Role;
import com.daoninhthai.ecommerce.entity.User;
import com.daoninhthai.ecommerce.exception.BadRequestException;
import com.daoninhthai.ecommerce.exception.ResourceNotFoundException;
import com.daoninhthai.ecommerce.repository.OrderRepository;
import com.daoninhthai.ecommerce.repository.ProductRepository;
import com.daoninhthai.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SellerService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final ProductService productService;
    private final OrderService orderService;

    @Transactional
    public void registerAsSeller(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (user.getRole() == Role.SELLER) {
            throw new BadRequestException("User is already a seller");
        }

        user.setRole(Role.SELLER);
        userRepository.save(user);
        log.info("User {} registered as seller", userId);
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getSellerProducts(Long sellerId) {
        return productRepository.findBySellerId(sellerId).stream()
                .map(productService::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<OrderDTO> getSellerOrders(Long sellerId, Pageable pageable) {
        return orderRepository.findOrdersBySellerId(sellerId, pageable)
                .map(orderService::mapToDTO);
    }

    @Transactional(readOnly = true)
    public SellerDashboard getDashboard(Long sellerId) {
        List<Product> products = productRepository.findBySellerId(sellerId);

        BigDecimal totalSales = BigDecimal.ZERO;
        long totalOrders = orderRepository.findOrdersBySellerId(sellerId, PageRequest.of(0, Integer.MAX_VALUE))
                .getTotalElements();

        double avgRating = products.stream()
                .filter(p -> p.getAverageRating() != null && p.getAverageRating() > 0)
                .mapToDouble(Product::getAverageRating)
                .average()
                .orElse(0.0);

        List<ProductDTO> topProducts = products.stream()
                .sorted(Comparator.comparing(Product::getAverageRating, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(5)
                .map(productService::mapToDTO)
                .collect(Collectors.toList());

        return SellerDashboard.builder()
                .totalSales(totalSales)
                .totalOrders(totalOrders)
                .avgRating(Math.round(avgRating * 10.0) / 10.0)
                .totalProducts(products.size())
                .topProducts(topProducts)
                .build();
    }
}
