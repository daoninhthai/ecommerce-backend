package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.dto.ProductDTO;
import com.daoninhthai.ecommerce.entity.Category;
import com.daoninhthai.ecommerce.entity.Product;
import com.daoninhthai.ecommerce.entity.User;
import com.daoninhthai.ecommerce.exception.BadRequestException;
import com.daoninhthai.ecommerce.exception.ResourceNotFoundException;
import com.daoninhthai.ecommerce.repository.CategoryRepository;
import com.daoninhthai.ecommerce.repository.ProductRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import com.daoninhthai.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<ProductDTO> getAllProducts(Pageable pageable) {
        return productRepository.findByActiveTrue(pageable)
                .map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "product", key = "#id")
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        return mapToDTO(product);
    }

    @Transactional(readOnly = true)
    public Page<ProductDTO> getProductsByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategoryIdAndActiveTrue(categoryId, pageable)
                .map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "featured-products")
    public List<ProductDTO> getFeaturedProducts() {
        return productRepository.findByFeaturedTrueAndActiveTrue()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<ProductDTO> searchProducts(String keyword, Pageable pageable) {
        return productRepository.searchByKeyword(keyword, pageable)
                .map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public Page<ProductDTO> getProductsByPriceRange(BigDecimal min, BigDecimal max, Pageable pageable) {
        return productRepository.findByPriceRange(min, max, pageable)
                .map(this::mapToDTO);
    }

    @Transactional
    public ProductDTO createProduct(ProductDTO dto, Long sellerId) {
        if (productRepository.findBySku(dto.getSku()).isPresent()) {
            throw new BadRequestException("SKU already exists: " + dto.getSku());
        }

        Product product = new Product();
        mapToEntity(dto, product);

        if (sellerId != null) {
            User seller = userRepository.findById(sellerId)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", sellerId));
            product.setSeller(seller);
        }

        Product saved = productRepository.save(product);
        log.info("Created product: {} with SKU: {}", saved.getName(), saved.getSku());
        return mapToDTO(saved);
    }

    @Transactional
    @CacheEvict(value = {"product", "featured-products"}, allEntries = true)
    public ProductDTO updateProduct(Long id, ProductDTO dto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        mapToEntity(dto, product);
        Product updated = productRepository.save(product);
        log.info("Updated product: {}", updated.getId());
        return mapToDTO(updated);
    }

    @Transactional
    @CacheEvict(value = {"product", "featured-products"}, allEntries = true)
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        product.setActive(false);
        productRepository.save(product);
        log.info("Soft deleted product: {}", id);
    }

    private void mapToEntity(ProductDTO dto, Product product) {
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setCompareAtPrice(dto.getCompareAtPrice());
        product.setSku(dto.getSku());
        product.setStock(dto.getStock() != null ? dto.getStock() : 0);
        product.setActive(dto.isActive());
        product.setFeatured(dto.isFeatured());

        if (dto.getImages() != null) {
            product.setImages(dto.getImages());
        }

        if (dto.getCategoryId() != null) {
            Category category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", dto.getCategoryId()));
            product.setCategory(category);
        }
    }

    public ProductDTO mapToDTO(Product product) {
        return ProductDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .compareAtPrice(product.getCompareAtPrice())
                .sku(product.getSku())
                .stock(product.getStock())
                .images(product.getImages())
                .categoryId(product.getCategory() != null ? product.getCategory().getId() : null)
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .sellerId(product.getSeller() != null ? product.getSeller().getId() : null)
                .sellerName(product.getSeller() != null ? product.getSeller().getFullName() : null)
                .active(product.isActive())
                .featured(product.isFeatured())
                .averageRating(product.getAverageRating())
                .reviewCount(product.getReviewCount())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
