package com.gabriel.service;

import com.gabriel.entity.CartItem;
import com.gabriel.DTO.CartItemDTO;

import java.util.List;

public interface CartService {
    CartItem addToCart(CartItem cartItem, Long userId);
    List<CartItemDTO> getCartItems(Long userId);
    void removeCartItem(Long itemId, Long userId);
    void clearCartByUserId(Long userId);

}
