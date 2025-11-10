package com.gabriel.controller;

import com.gabriel.model.OrderItem;
import com.gabriel.service.OrderItemService;
import com.gabriel.enums.OrderItemStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/api/cart") // ✅ Changed base path for cart
@Slf4j
public class OrderItemController {

    @Autowired
    private OrderItemService orderItemService;

    // Get all cart items for a customer
    @GetMapping("/{customerId}")
    public List<OrderItem> getCartItems(@PathVariable Integer customerId) {
        return orderItemService.getCartItems(customerId); // Only items with status = Cart
    }

    // Add a single item to cart
    @PostMapping("/add")
    public OrderItem addToCart(@RequestBody OrderItem item) {
        item.setStatus(OrderItemStatus.Ordered);
        item.setCreated(new Date());
        item.setLastUpdated(new Date());
        return orderItemService.create(item);
    }

    // Add multiple items to cart
    @PostMapping("/add-multiple")
    public List<OrderItem> addMultipleToCart(@RequestBody List<OrderItem> items) {
        for (OrderItem item : items) {
            item.setStatus(OrderItemStatus.Ordered);
            item.setCreated(new Date());
            item.setLastUpdated(new Date());
        }
        return orderItemService.create(items);
    }

    // Remove item from cart
    @DeleteMapping("/remove/{id}")
    public void removeFromCart(@PathVariable Integer id) {
        orderItemService.delete(id);
    }


}
