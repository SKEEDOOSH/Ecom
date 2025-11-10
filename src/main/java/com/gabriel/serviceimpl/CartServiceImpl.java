package com.gabriel.serviceimpl;

import com.gabriel.DTO.CartItemDTO;
import com.gabriel.entity.CartItem;
import com.gabriel.entity.User;
import com.gabriel.repository.CartItemRepository;
import com.gabriel.repository.UserRepository;
import com.gabriel.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public CartItem addToCart(CartItem cartItem, Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            throw new RuntimeException("User not found");
        }
        cartItem.setUser(userOpt.get());
        return cartItemRepository.save(cartItem);
    }

    @Override
    public List<CartItemDTO> getCartItems(Long userId) {
        List<CartItem> items = cartItemRepository.findByUser_Id(userId);

        // Convert to DTO
        return items.stream()
                .map(item -> new CartItemDTO(
                        item.getId(),
                        item.getProductId(),
                        item.getProductName(),
                        item.getCategoryName(),
                        item.getPrice(),
                        item.getQuantity()
                ))
                .collect(Collectors.toList());
    }

    @Override
    public void removeCartItem(Long itemId, Long userId) {
        Optional<CartItem> cartItemOpt = cartItemRepository.findById(itemId);
        if (cartItemOpt.isPresent() && cartItemOpt.get().getUser().getId().equals(userId)) {
            cartItemRepository.delete(cartItemOpt.get());
        } else {
            throw new RuntimeException("Cart item not found or does not belong to user");
        }
    }

    @Override
    public void clearCartByUserId(Long userId) {
        List<CartItem> items = cartItemRepository.findByUser_Id(userId);
        if (!items.isEmpty()) {
            cartItemRepository.deleteAll(items);
        }
    }



}
