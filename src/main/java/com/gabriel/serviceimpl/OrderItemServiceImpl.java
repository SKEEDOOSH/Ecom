package com.gabriel.serviceimpl;

import com.gabriel.entity.OrderItemData;
import com.gabriel.enums.OrderItemStatus;
import com.gabriel.model.OrderItem;
import com.gabriel.repository.OrderItemDataRepository;
import com.gabriel.service.OrderItemService;
import com.gabriel.util.Transform;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class OrderItemServiceImpl implements OrderItemService {

    @Autowired
    private OrderItemDataRepository orderItemDataRepository;

    private final Transform<OrderItemData, OrderItem> transformOrderItemData = new Transform<>(OrderItem.class);
    private final Transform<OrderItem, OrderItemData> transformOrderItem = new Transform<>(OrderItemData.class);

    @Override
    public List<OrderItem> getAll() {
        List<OrderItem> orderItems = new ArrayList<>();
        orderItemDataRepository.findAll().forEach(data -> orderItems.add(transformOrderItemData.transform(data)));
        return orderItems;
    }

    @Override
    public List<OrderItem> getOrderItems(Integer customerId) {
        List<OrderItem> orderItems = new ArrayList<>();
        orderItemDataRepository.findAllByCustomerId(customerId).forEach(data -> {
            if (data.getStatus() == OrderItemStatus.Ordered) {
                orderItems.add(transformOrderItemData.transform(data));
            }
        });
        return orderItems;
    }

    @Override
    public List<OrderItem> getCartItems(Integer customerId) {
        List<OrderItem> orderItems = new ArrayList<>();
        orderItemDataRepository.findAllByCustomerId(customerId).forEach(data -> {
            if (data.getStatus() == OrderItemStatus.Created) {
                orderItems.add(transformOrderItemData.transform(data));
            }
        });
        return orderItems;
    }

    @Override
    public OrderItem create(OrderItem orderItem) {
        log.info("🆕 Creating single order item: {}", orderItem);

        OrderItemData data = transformOrderItem.transform(orderItem);
        data.setStatus(orderItem.getStatus() != null ? orderItem.getStatus() : OrderItemStatus.Ordered);
        data.setCreated(new Date());
        data.setLastUpdated(new Date());

        OrderItemData saved = orderItemDataRepository.save(data);
        log.info("✅ Saved order item: {}", saved);
        return transformOrderItemData.transform(saved);
    }

    @Override
    public List<OrderItem> create(List<OrderItem> orderItems) {
        log.info("🆕 Creating multiple order items: {}", orderItems.size());
        List<OrderItem> savedItems = new ArrayList<>();

        Map<String, OrderItem> uniqueMap = new LinkedHashMap<>();
        for (OrderItem item : orderItems) {
            String key = item.getProductId() + "-" + item.getCustomerId();
            uniqueMap.putIfAbsent(key, item);
        }

        for (OrderItem item : uniqueMap.values()) {
            OrderItemData entity = transformOrderItem.transform(item);
            entity.setStatus(item.getStatus() != null ? item.getStatus() : OrderItemStatus.Ordered);
            entity.setCreated(new Date());
            entity.setLastUpdated(new Date());
            OrderItemData saved = orderItemDataRepository.save(entity);
            savedItems.add(transformOrderItemData.transform(saved));
        }

        log.info("✅ Saved {} unique order items", savedItems.size());
        return savedItems;
    }

    @Override
    public OrderItem update(OrderItem orderItem) {
        log.info("✏️ Updating order item: {}", orderItem);

        Optional<OrderItemData> optional = orderItemDataRepository.findById(orderItem.getId());
        if (optional.isPresent()) {
            OrderItemData entity = transformOrderItem.transform(orderItem);
            entity.setLastUpdated(new Date());
            OrderItemData saved = orderItemDataRepository.save(entity);
            log.info("✅ Updated order item: {}", saved);
            return transformOrderItemData.transform(saved);
        } else {
            log.error("❌ OrderItem with ID {} not found", orderItem.getId());
            return null;
        }
    }

    @Override
    public List<OrderItem> update(List<OrderItem> orderItems) {
        List<OrderItem> updatedList = new ArrayList<>();
        for (OrderItem item : orderItems) {
            item.setLastUpdated(new Date());
            OrderItemData saved = orderItemDataRepository.save(transformOrderItem.transform(item));
            updatedList.add(transformOrderItemData.transform(saved));
        }
        return updatedList;
    }

    @Override
    public List<OrderItem> updateStatus(List<Integer> ids, OrderItemStatus status) {
        List<OrderItem> updated = new ArrayList<>();
        for (Integer id : ids) {
            Optional<OrderItemData> optional = orderItemDataRepository.findById(id);
            if (optional.isPresent()) {
                OrderItemData entity = optional.get();
                entity.setStatus(status);
                entity.setLastUpdated(new Date());
                OrderItemData saved = orderItemDataRepository.save(entity);
                updated.add(transformOrderItemData.transform(saved));
            }
        }
        log.info("✅ Updated status for {} items to {}", updated.size(), status);
        return updated;
    }

    @Override
    public OrderItem get(Integer id) {
        Optional<OrderItemData> optional = orderItemDataRepository.findById(id);
        return optional.map(transformOrderItemData::transform).orElse(null);
    }

    

    @Override
    public void delete(Integer id) {
        orderItemDataRepository.findById(id).ifPresentOrElse(item -> {
            orderItemDataRepository.delete(item);
            log.info("🗑️ Deleted order item {}", id);
        }, () -> log.warn("⚠️ Tried to delete non-existing order item {}", id));
    }

    @Override
    public int generateOrderId() {
        return new Random().nextInt(1000000);
    }
}
