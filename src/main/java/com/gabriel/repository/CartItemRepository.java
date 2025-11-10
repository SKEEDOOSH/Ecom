package com.gabriel.repository;

import com.gabriel.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    // Fetch all cart items for a specific user
    List<CartItem> findByUser_Id(Long userId);

}
