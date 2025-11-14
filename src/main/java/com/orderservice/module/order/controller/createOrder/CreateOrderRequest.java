package com.orderservice.module.order.controller.createOrder;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {
    @NotBlank(message = "Customer name is required")
    private String customerName;

    // Optional legacy single-product fields (if items is null or empty)
    private String productName;
    private Integer quantity;

    // Preferred: list of items
    @Size(min = 1, message = "At least one item is required")
    private List<@Valid CreateOrderItemRequest> items;
}
