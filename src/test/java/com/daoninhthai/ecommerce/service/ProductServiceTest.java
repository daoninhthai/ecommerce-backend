package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.dto.ProductDTO;
import com.daoninhthai.ecommerce.entity.Category;
import com.daoninhthai.ecommerce.entity.Product;
import com.daoninhthai.ecommerce.exception.ResourceNotFoundException;
import com.daoninhthai.ecommerce.repository.CategoryRepository;
import com.daoninhthai.ecommerce.repository.ProductRepository;
import com.daoninhthai.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProductService productService;

    private Product testProduct;
    private Category testCategory;

    @BeforeEach
    void setUp() {
        testCategory = Category.builder()
                .id(1L)
                .name("Electronics")
                .slug("electronics")
                .build();

        testProduct = Product.builder()
                .id(1L)
                .name("Test Product")
                .description("A test product")
                .price(BigDecimal.valueOf(29.99))
                .sku("TEST-001")
                .stock(100)
                .category(testCategory)
                .active(true)
                .featured(false)
                .averageRating(4.5)
                .reviewCount(10)
                .images(new ArrayList<>())
                .build();
    }

    @Test
    void getAllProducts_ReturnsPageOfProducts() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Product> productPage = new PageImpl<>(List.of(testProduct));
        when(productRepository.findByActiveTrue(pageable)).thenReturn(productPage);

        Page<ProductDTO> result = productService.getAllProducts(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Test Product", result.getContent().get(0).getName());
        verify(productRepository).findByActiveTrue(pageable);
    }

    @Test
    void getProductById_ExistingProduct_ReturnsProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        ProductDTO result = productService.getProductById(1L);

        assertNotNull(result);
        assertEquals("Test Product", result.getName());
        assertEquals(BigDecimal.valueOf(29.99), result.getPrice());
    }

    @Test
    void getProductById_NonExistingProduct_ThrowsException() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.getProductById(999L));
    }

    @Test
    void createProduct_ValidProduct_ReturnsCreatedProduct() {
        ProductDTO dto = ProductDTO.builder()
                .name("New Product")
                .description("New description")
                .price(BigDecimal.valueOf(49.99))
                .sku("NEW-001")
                .stock(50)
                .active(true)
                .categoryId(1L)
                .build();

        when(productRepository.findBySku("NEW-001")).thenReturn(Optional.empty());
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            p.setId(2L);
            p.setImages(new ArrayList<>());
            return p;
        });

        ProductDTO result = productService.createProduct(dto, null);

        assertNotNull(result);
        assertEquals("New Product", result.getName());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void deleteProduct_SoftDeletesProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        productService.deleteProduct(1L);

        assertFalse(testProduct.isActive());
        verify(productRepository).save(testProduct);
    }

    @Test
    void getFeaturedProducts_ReturnsFeaturedList() {
        testProduct.setFeatured(true);
        when(productRepository.findByFeaturedTrueAndActiveTrue()).thenReturn(List.of(testProduct));

        List<ProductDTO> result = productService.getFeaturedProducts();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void searchProducts_ReturnsMatchingProducts() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Product> page = new PageImpl<>(List.of(testProduct));
        when(productRepository.searchByKeyword("Test", pageable)).thenReturn(page);

        Page<ProductDTO> result = productService.searchProducts("Test", pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }
}
