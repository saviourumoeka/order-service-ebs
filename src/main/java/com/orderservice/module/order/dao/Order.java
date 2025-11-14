package com.orderservice.module.order.dao;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders") // because "order" is a reserved SQL keyword
@Data
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerName;

    // Legacy single-product fields (kept for backward compatibility of payloads/tests)
    private String productName;
    private Integer quantity;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private Instant createdAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    public void addItem(OrderItem item) {
        if (item != null) {
            items.add(item);
            item.setOrder(this);
        }
    }

    public void setItems(List<OrderItem> newItems) {
        // replace items while maintaining back-references
        this.items.clear();
        if (newItems != null) {
            for (OrderItem i : newItems) {
                addItem(i);
            }
        }
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        if (status == null) {
            status = OrderStatus.PENDING;
        }
    }
}