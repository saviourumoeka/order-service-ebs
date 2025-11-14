package com.orderservice.module.order.dao;

import com.orderservice.module.order.controller.createOrder.CreateOrderItemRequest;
import com.orderservice.module.order.controller.createOrder.CreateOrderRequest;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class OrderMapper {

    public static OrderDto toDto(Order entity) {
        if (entity == null) return null;
        OrderDto dto = new OrderDto();
        dto.setId(entity.getId());
        dto.setCustomerName(entity.getCustomerName());
        dto.setProductName(entity.getProductName());
        dto.setQuantity(entity.getQuantity());
        dto.setStatus(entity.getStatus());
        dto.setCreatedAt(entity.getCreatedAt());
        if (entity.getItems() != null) {
            dto.setItems(entity.getItems().stream().filter(Objects::nonNull).map(OrderMapper::toItemDto).collect(Collectors.toList()));
        }
        return dto;
    }

    public static Order toEntity(OrderDto dto) {
        if (dto == null) return null;
        Order entity = new Order();
        // id is intentionally not set here to avoid issues when persisting new entities
        entity.setCustomerName(dto.getCustomerName());
        entity.setProductName(dto.getProductName());
        entity.setQuantity(dto.getQuantity());
        entity.setStatus(dto.getStatus());
        entity.setCreatedAt(dto.getCreatedAt());
        if (dto.getItems() != null) {
            List<OrderItem> items = dto.getItems().stream().filter(Objects::nonNull).map(OrderMapper::toItemEntity).collect(Collectors.toList());
            entity.setItems(items);
        }
        return entity;
    }

    public static Order fromCreateRequest(CreateOrderRequest request) {
        if (request == null) return null;
        Order order = new Order();
        order.setCustomerName(request.getCustomerName());
        // support legacy single-product fields when items not provided
        if (request.getItems() == null || request.getItems().isEmpty()) {
            order.setProductName(request.getProductName());
            order.setQuantity(request.getQuantity());
        } else {
            List<OrderItem> items = request.getItems().stream().map(OrderMapper::toItemEntity).collect(Collectors.toList());
            order.setItems(items);
        }
        return order;
    }

    private static OrderItemDto toItemDto(OrderItem item) {
        if (item == null) return null;
        OrderItemDto dto = new OrderItemDto();
        dto.setId(item.getId());
        dto.setProductName(item.getProductName());
        dto.setQuantity(item.getQuantity());
        return dto;
    }

    private static OrderItem toItemEntity(OrderItemDto dto) {
        if (dto == null) return null;
        OrderItem item = new OrderItem();
        item.setProductName(dto.getProductName());
        item.setQuantity(dto.getQuantity());
        return item;
    }

    private static OrderItem toItemEntity(CreateOrderItemRequest req) {
        if (req == null) return null;
        OrderItem item = new OrderItem();
        item.setProductName(req.getProductName());
        item.setQuantity(req.getQuantity());
        return item;
    }
}
