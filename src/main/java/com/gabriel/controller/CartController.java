package com.gabriel.controller;

import com.gabriel.DTO.CartItemDTO;
import com.gabriel.entity.CartItem;
import com.gabriel.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
@CrossOrigin(origins = "http://localhost:4200")
public class CartController {

    @Autowired
    private CartService cartService;

    // Add item to cart
    @PostMapping("/{userId}")
    public CartItem addToCart(@RequestBody CartItem cartItem, @PathVariable Long userId) {
        return cartService.addToCart(cartItem, userId);
    }

    // Get all items for specific user (returns DTOs)
    @GetMapping("/{userId}")
    public List<CartItemDTO> getCart(@PathVariable Long userId) {
        return cartService.getCartItems(userId);
    }

    // Remove an item from cart
    @DeleteMapping("/{userId}/{itemId}")
    public void removeCartItem(@PathVariable Long userId, @PathVariable Long itemId) {
        cartService.removeCartItem(itemId, userId);
    }

    // ✅ NEW: Clear entire cart for a specific user
    @DeleteMapping("/clear/{userId}")
    public ResponseEntity<Void> clearCart(@PathVariable Long userId) {
        cartService.clearCartByUserId(userId);
        return ResponseEntity.ok().build();
    }
}
