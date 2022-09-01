package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.dto.ProductDTO;
import com.daoninhthai.ecommerce.entity.Product;
import com.daoninhthai.ecommerce.entity.StockMovement;
import com.daoninhthai.ecommerce.exception.BadRequestException;
import com.daoninhthai.ecommerce.exception.ResourceNotFoundException;
import com.daoninhthai.ecommerce.repository.ProductRepository;
import com.daoninhthai.ecommerce.repository.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;
    private final ProductService productService;

    @Transactional
    public void reserveStock(Long productId, int quantity, String orderId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        if (product.getStock() < quantity) {
            throw new BadRequestException("Insufficient stock for product: " + product.getName());
        }

        product.setStock(product.getStock() - quantity);
        productRepository.save(product);

        recordMovement(product, -quantity, "RESERVE", "Order reserve", orderId);
        log.info("Reserved {} units of product {} for order {}", quantity, productId, orderId);
    }

    @Transactional
    public void releaseStock(Long productId, int quantity, String orderId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        product.setStock(product.getStock() + quantity);
        productRepository.save(product);

        recordMovement(product, quantity, "RELEASE", "Order cancelled release", orderId);
        log.info("Released {} units of product {} from order {}", quantity, productId, orderId);
    }

    @Transactional
    public void updateStock(Long productId, int newStock, String reason) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        int diff = newStock - product.getStock();
        product.setStock(newStock);
        productRepository.save(product);

        String type = diff > 0 ? "IN" : "OUT";
        recordMovement(product, diff, type, reason, null);
        log.info("Updated stock for product {} to {}", productId, newStock);
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getLowStockProducts(int threshold) {
        return productRepository.findLowStockProducts(threshold).stream()
                .map(productService::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public boolean checkAvailability(Long productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        return product.getStock() >= quantity;
    }

    private void recordMovement(Product product, int quantity, String type, String reason, String referenceId) {
        StockMovement movement = StockMovement.builder()
                .product(product)
                .quantity(quantity)
                .movementType(type)
                .reason(reason)
                .referenceId(referenceId)
                .build();
        stockMovementRepository.save(movement);
    }
}
