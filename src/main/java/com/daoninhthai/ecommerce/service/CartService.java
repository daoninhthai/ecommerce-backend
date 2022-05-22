package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.dto.CartDTO;
import com.daoninhthai.ecommerce.entity.Cart;
import com.daoninhthai.ecommerce.entity.CartItem;
import com.daoninhthai.ecommerce.entity.Product;
import com.daoninhthai.ecommerce.entity.User;
import com.daoninhthai.ecommerce.exception.BadRequestException;
import com.daoninhthai.ecommerce.exception.ResourceNotFoundException;
import com.daoninhthai.ecommerce.repository.CartRepository;
import com.daoninhthai.ecommerce.repository.ProductRepository;
import com.daoninhthai.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public CartDTO getCart(Long userId) {
        Cart cart = cartRepository.findByUserIdWithItems(userId)
                .orElse(Cart.builder().items(new ArrayList<>()).build());
        return mapToDTO(cart);
    }

    @Transactional
    public CartDTO addItem(Long userId, Long productId, int quantity) {
        if (quantity <= 0) {
            throw new BadRequestException("Quantity must be greater than 0");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        if (product.getStock() < quantity) {
            throw new BadRequestException("Not enough stock available");
        }

        Cart cart = getOrCreateCart(userId);

        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            int newQuantity = item.getQuantity() + quantity;
            if (product.getStock() < newQuantity) {
                throw new BadRequestException("Not enough stock for requested quantity");
            }
            item.setQuantity(newQuantity);
        } else {
            CartItem newItem = CartItem.builder()
                    .product(product)
                    .quantity(quantity)
                    .build();
            cart.addItem(newItem);
        }

        cartRepository.save(cart);
        log.info("Added product {} to cart for user {}", productId, userId);
        return mapToDTO(cart);
    }

    @Transactional
    public CartDTO updateQuantity(Long userId, Long itemId, int quantity) {
        Cart cart = cartRepository.findByUserIdWithItems(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        CartItem item = cart.getItems().stream()
                .filter(ci -> ci.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", itemId));

        if (quantity <= 0) {
            cart.removeItem(item);
        } else {
            if (item.getProduct().getStock() < quantity) {
                throw new BadRequestException("Not enough stock");
            }
            item.setQuantity(quantity);
        }

        cartRepository.save(cart);
        return mapToDTO(cart);
    }

    @Transactional
    public CartDTO removeItem(Long userId, Long itemId) {
        Cart cart = cartRepository.findByUserIdWithItems(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        CartItem item = cart.getItems().stream()
                .filter(ci -> ci.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", itemId));

        cart.removeItem(item);
        cartRepository.save(cart);
        log.info("Removed item {} from cart for user {}", itemId, userId);
        return mapToDTO(cart);
    }

    @Transactional
    public void clearCart(Long userId) {
        Cart cart = cartRepository.findByUserIdWithItems(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
        cart.getItems().clear();
        cartRepository.save(cart);
        log.info("Cleared cart for user {}", userId);
    }

    @Transactional
    public CartDTO mergeGuestCart(Long userId, String sessionId) {
        Optional<Cart> guestCart = cartRepository.findBySessionId(sessionId);
        if (guestCart.isEmpty()) {
            return getCart(userId);
        }

        Cart userCart = getOrCreateCart(userId);

        for (CartItem guestItem : guestCart.get().getItems()) {
            Optional<CartItem> existing = userCart.getItems().stream()
                    .filter(i -> i.getProduct().getId().equals(guestItem.getProduct().getId()))
                    .findFirst();

            if (existing.isPresent()) {
                existing.get().setQuantity(existing.get().getQuantity() + guestItem.getQuantity());
            } else {
                CartItem newItem = CartItem.builder()
                        .product(guestItem.getProduct())
                        .quantity(guestItem.getQuantity())
                        .build();
                userCart.addItem(newItem);
            }
        }

        cartRepository.save(userCart);
        cartRepository.delete(guestCart.get());
        log.info("Merged guest cart {} into user cart {}", sessionId, userId);
        return mapToDTO(userCart);
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserIdWithItems(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
                    Cart newCart = Cart.builder()
                            .user(user)
                            .items(new ArrayList<>())
                            .build();
                    return cartRepository.save(newCart);
                });
    }

    private CartDTO mapToDTO(Cart cart) {
        var items = cart.getItems().stream()
                .map(item -> CartDTO.CartItemDTO.builder()
                        .id(item.getId())
                        .productId(item.getProduct().getId())
                        .productName(item.getProduct().getName())
                        .productImage(item.getProduct().getImages().isEmpty() ? null : item.getProduct().getImages().get(0))
                        .price(item.getProduct().getPrice())
                        .quantity(item.getQuantity())
                        .subtotal(item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                        .build())
                .collect(Collectors.toList());

        BigDecimal total = items.stream()
                .map(CartDTO.CartItemDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartDTO.builder()
                .id(cart.getId())
                .userId(cart.getUser() != null ? cart.getUser().getId() : null)
                .items(items)
                .totalAmount(total)
                .totalItems(items.stream().mapToInt(CartDTO.CartItemDTO::getQuantity).sum())
                .build();
    }
}
