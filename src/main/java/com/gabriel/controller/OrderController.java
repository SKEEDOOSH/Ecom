package com.gabriel.controller;

import com.gabriel.model.OrderItem;
import com.gabriel.service.OrderItemService;
import com.gabriel.enums.OrderItemStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/order")
@CrossOrigin(origins = "http://localhost:4200")
@Slf4j
public class OrderController {

    @Autowired
    private OrderItemService orderItemService;


    @PostMapping("/checkout")
    public List<OrderItem> checkout(@RequestBody List<OrderItem> cartItems) {
        log.info("📦 Checking out items: {}", cartItems);
        for (OrderItem item : cartItems) {
            item.setStatus(OrderItemStatus.Ordered);
            item.setCreated(new Date());
            item.setLastUpdated(new Date());
        }
        return orderItemService.create(cartItems);
    }


    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<OrderItem>> getOrdersByCustomer(@PathVariable Integer customerId) {
        List<OrderItem> orderItems = orderItemService.getOrderItems(customerId);
        return ResponseEntity.ok(orderItems);
    }


    @PutMapping("/cancel/{id}")
    public ResponseEntity<OrderItem> cancelOrder(@PathVariable Integer id) {
        OrderItem item = orderItemService.get(id);
        if (item == null) {
            return ResponseEntity.notFound().build();
        }

        item.setStatus(OrderItemStatus.Cancelled);
        item.setLastUpdated(new Date());
        OrderItem updated = orderItemService.update(item);
        log.info("🚫 Cancelled order {}", id);
        return ResponseEntity.ok(updated);
    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteOrderItem(@PathVariable Integer id) {
        log.info("🗑 Deleting order {}", id);
        orderItemService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
