package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.dto.CartDTO;
import com.daoninhthai.ecommerce.entity.*;
import com.daoninhthai.ecommerce.exception.BadRequestException;
import com.daoninhthai.ecommerce.exception.ResourceNotFoundException;
import com.daoninhthai.ecommerce.repository.CartRepository;
import com.daoninhthai.ecommerce.repository.ProductRepository;
import com.daoninhthai.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CartService cartService;

    private User testUser;
    private Product testProduct;
    private Cart testCart;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .fullName("Test User")
                .build();

        testProduct = Product.builder()
                .id(1L)
                .name("Test Product")
                .price(BigDecimal.valueOf(29.99))
                .sku("TEST-001")
                .stock(100)
                .images(List.of("image1.jpg"))
                .build();

        testCart = Cart.builder()
                .id(1L)
                .user(testUser)
                .items(new ArrayList<>())
                .build();
    }

    @Test
    void getCart_ExistingCart_ReturnsCartDTO() {
        when(cartRepository.findByUserIdWithItems(1L)).thenReturn(Optional.of(testCart));

        CartDTO result = cartService.getCart(1L);

        assertNotNull(result);
        assertEquals(0, result.getTotalItems());
        assertEquals(BigDecimal.ZERO, result.getTotalAmount());
    }

    @Test
    void getCart_NoCart_ReturnsEmptyCart() {
        when(cartRepository.findByUserIdWithItems(1L)).thenReturn(Optional.empty());

        CartDTO result = cartService.getCart(1L);

        assertNotNull(result);
        assertTrue(result.getItems().isEmpty());
    }

    @Test
    void addItem_NewProduct_AddsToCart() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(cartRepository.findByUserIdWithItems(1L)).thenReturn(Optional.of(testCart));
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);

        CartDTO result = cartService.addItem(1L, 1L, 2);

        assertNotNull(result);
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void addItem_InsufficientStock_ThrowsException() {
        testProduct.setStock(0);
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        assertThrows(BadRequestException.class, () -> cartService.addItem(1L, 1L, 5));
    }

    @Test
    void addItem_InvalidQuantity_ThrowsException() {
        assertThrows(BadRequestException.class, () -> cartService.addItem(1L, 1L, 0));
    }

    @Test
    void removeItem_ExistingItem_RemovesFromCart() {
        CartItem cartItem = CartItem.builder()
                .id(1L)
                .cart(testCart)
                .product(testProduct)
                .quantity(2)
                .build();
        testCart.getItems().add(cartItem);

        when(cartRepository.findByUserIdWithItems(1L)).thenReturn(Optional.of(testCart));
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);

        CartDTO result = cartService.removeItem(1L, 1L);

        assertNotNull(result);
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void clearCart_ClearsAllItems() {
        CartItem cartItem = CartItem.builder()
                .id(1L)
                .cart(testCart)
                .product(testProduct)
                .quantity(2)
                .build();
        testCart.getItems().add(cartItem);

        when(cartRepository.findByUserIdWithItems(1L)).thenReturn(Optional.of(testCart));
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);

        cartService.clearCart(1L);

        assertTrue(testCart.getItems().isEmpty());
        verify(cartRepository).save(testCart);
    }
}
