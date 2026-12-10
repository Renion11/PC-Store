package com.ecommerce.pcstore.service;

import com.ecommerce.pcstore.model.*;
import com.ecommerce.pcstore.repository.CartItemRepository;
import com.ecommerce.pcstore.repository.CartRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;


@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final InventoryService inventoryService;

    public CartService(CartRepository cartRepository,
                        CartItemRepository cartItemRepository,
                        InventoryService inventoryService) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.inventoryService = inventoryService;
    }

    public Cart getOrCreateCart(Customer customer) {
        return cartRepository.findByCustomerId(customer.getId())
                .orElseGet(() -> cartRepository.save(new Cart(customer)));
    }

    public Cart addItem(Customer customer, Product product, int quantity) {
        if (!inventoryService.isAvailable(product, quantity)) {
            throw new IllegalStateException("Няма достатъчна наличност от " + product.getName());
        }
        Cart cart = getOrCreateCart(customer);
        CartItem existing = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId())
                .orElse(null);
        if (existing != null) {
            int newQuantity = existing.getQuantity() + quantity;
            if (!inventoryService.isAvailable(product, newQuantity)) {
                throw new IllegalStateException("Няма достатъчна наличност от " + product.getName());
            }
            existing.setQuantity(newQuantity);
            cartItemRepository.save(existing);
        } else {
            cart.getItems().add(cartItemRepository.save(new CartItem(quantity, cart, product)));
        }
        return cart;
    }

    public Cart updateQuantity(Customer customer, Long cartItemId, int quantity) {
        Cart cart = getOrCreateCart(customer);
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("Артикулът не е намерен в количката"));
        if (quantity <= 0) {
            cart.getItems().remove(item);
            cartItemRepository.delete(item);
            return cart;
        }
        if (!inventoryService.isAvailable(item.getProduct(), quantity)) {
            throw new IllegalStateException("Няма достатъчна наличност от " + item.getProduct().getName());
        }
        item.setQuantity(quantity);
        cartItemRepository.save(item);
        return cart;
    }

    public void removeItem(Customer customer, Long cartItemId) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("Артикулът не е намерен в количката"));
        cartItemRepository.delete(item);
    }

    public BigDecimal calculateSubtotal(Cart cart) {
        return cart.getItems().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void clear(Cart cart) {
        cartItemRepository.deleteAll(cart.getItems());
        cart.getItems().clear();
    }
}
