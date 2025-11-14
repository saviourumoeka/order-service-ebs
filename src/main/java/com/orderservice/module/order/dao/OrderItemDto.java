package com.orderservice.module.order.dao;

import lombok.Data;

@Data
public class OrderItemDto {
    private Long id;
    private String productName;
    private Integer quantity;
}
