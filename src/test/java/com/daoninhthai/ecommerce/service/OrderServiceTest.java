package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.dto.OrderDTO;
import com.daoninhthai.ecommerce.entity.*;
import com.daoninhthai.ecommerce.exception.BadRequestException;
import com.daoninhthai.ecommerce.exception.ResourceNotFoundException;
import com.daoninhthai.ecommerce.repository.CartRepository;
import com.daoninhthai.ecommerce.repository.OrderRepository;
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
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderService orderService;

    private User testUser;
    private Product testProduct;
    private Cart testCart;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .fullName("Test User")
                .role(Role.CUSTOMER)
                .build();

        testProduct = Product.builder()
                .id(1L)
                .name("Test Product")
                .price(BigDecimal.valueOf(29.99))
                .sku("TEST-001")
                .stock(100)
                .active(true)
                .images(new ArrayList<>())
                .build();

        CartItem cartItem = CartItem.builder()
                .id(1L)
                .product(testProduct)
                .quantity(2)
                .build();

        testCart = Cart.builder()
                .id(1L)
                .user(testUser)
                .items(new ArrayList<>(List.of(cartItem)))
                .build();
        cartItem.setCart(testCart);
    }

    @Test
    void createFromCart_ValidCart_CreatesOrder() {
        OrderDTO.CreateOrderRequest request = new OrderDTO.CreateOrderRequest();
        request.setShippingAddress("123 Test St");
        request.setPaymentMethod("STRIPE");

        when(cartRepository.findByUserIdWithItems(1L)).thenReturn(Optional.of(testCart));
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(1L);
            return order;
        });
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);

        OrderDTO result = orderService.createFromCart(1L, request);

        assertNotNull(result);
        assertEquals("123 Test St", result.getShippingAddress());
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void createFromCart_EmptyCart_ThrowsException() {
        Cart emptyCart = Cart.builder()
                .id(1L)
                .user(testUser)
                .items(new ArrayList<>())
                .build();

        when(cartRepository.findByUserIdWithItems(1L)).thenReturn(Optional.of(emptyCart));

        OrderDTO.CreateOrderRequest request = new OrderDTO.CreateOrderRequest();

        assertThrows(BadRequestException.class, () -> orderService.createFromCart(1L, request));
    }

    @Test
    void cancelOrder_ValidOrder_CancelsAndRestoresStock() {
        Order order = Order.builder()
                .id(1L)
                .user(testUser)
                .status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.valueOf(59.98))
                .items(new ArrayList<>())
                .build();

        OrderItem item = OrderItem.builder()
                .id(1L)
                .order(order)
                .product(testProduct)
                .productName("Test Product")
                .quantity(2)
                .price(BigDecimal.valueOf(29.99))
                .subtotal(BigDecimal.valueOf(59.98))
                .build();
        order.getItems().add(item);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        OrderDTO result = orderService.cancelOrder(1L, 1L);

        assertEquals("CANCELLED", result.getStatus());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void updateStatus_InvalidTransition_ThrowsException() {
        Order order = Order.builder()
                .id(1L)
                .user(testUser)
                .status(OrderStatus.DELIVERED)
                .totalAmount(BigDecimal.valueOf(59.98))
                .items(new ArrayList<>())
                .build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(BadRequestException.class,
                () -> orderService.updateStatus(1L, OrderStatus.PENDING));
    }

    @Test
    void getOrderById_NonExisting_ThrowsException() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.getOrderById(999L));
    }
}
