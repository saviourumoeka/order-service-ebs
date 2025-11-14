package com.orderservice.module.order.dao;

import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
public class OrderDto {
    private Long id;
    private String customerName;
    // Legacy single-product echo
    private String productName;
    private Integer quantity;
    private OrderStatus status;
    private Instant createdAt;

    private List<OrderItemDto> items;
}
