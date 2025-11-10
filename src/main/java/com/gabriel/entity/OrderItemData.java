package com.gabriel.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gabriel.enums.OrderItemStatus;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "order_item_data")
public class OrderItemData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private int orderId;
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

    @UpdateTimestamp
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+08:00")
    private Date lastUpdated;

    @CreationTimestamp
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+08:00")
    private Date created;
}
