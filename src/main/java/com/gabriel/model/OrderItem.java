package com.gabriel.model;

import com.gabriel.enums.OrderItemStatus;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;
import com.gabriel.entity.Order;

@Data
@Entity

@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private int customerId;
    private String customerName;
    private int productId;
    private String productName;
    private String productDescription;
    private String productCategoryName;
    private String productImageFile;
    private String productUnitOfMeasure;
    private double quantity;
    private double price;


    @Enumerated(EnumType.STRING)
    private OrderItemStatus status;

    @Temporal(TemporalType.TIMESTAMP)
    private Date created;

    @Temporal(TemporalType.TIMESTAMP)
    private Date lastUpdated;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    @PrePersist
    protected void onCreate() {
        this.created = new Date();
        this.lastUpdated = new Date();
        if (this.status == null) this.status = OrderItemStatus.Pending;
    }

    @PreUpdate
    protected void onUpdate() {
        this.lastUpdated = new Date();
    }
}
