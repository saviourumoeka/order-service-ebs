package com.orderservice.module.order;

import com.orderservice.module.order.controller.createOrder.CreateOrderItemRequest;
import com.orderservice.module.order.controller.createOrder.CreateOrderRequest;
import com.orderservice.module.order.dao.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderMapperTest {

    @Test
    void toDto_withItems_mapsAll() {
        Order order = new Order();
        order.setId(10L);
        order.setCustomerName("Alice");
        OrderItem i1 = new OrderItem();
        i1.setProductName("Book");
        i1.setQuantity(2);
        OrderItem i2 = new OrderItem();
        i2.setProductName("Pen");
        i2.setQuantity(3);
        order.setItems(List.of(i1, i2));

        OrderDto dto = OrderMapper.toDto(order);
        assertNotNull(dto);
        assertEquals(10L, dto.getId());
        assertEquals("Alice", dto.getCustomerName());
        assertNotNull(dto.getItems());
        assertEquals(2, dto.getItems().size());
        assertEquals("Book", dto.getItems().get(0).getProductName());
        assertEquals(3, dto.getItems().get(1).getQuantity());
    }

    @Test
    void toDto_withLegacyFields_mapsLegacy() {
        Order order = new Order();
        order.setId(11L);
        order.setCustomerName("Bob");
        order.setProductName("Notebook");
        order.setQuantity(1);

        OrderDto dto = OrderMapper.toDto(order);
        assertEquals("Notebook", dto.getProductName());
        assertEquals(1, dto.getQuantity());
    }

    @Test
    void toEntity_roundtrip_preservesFields() {
        OrderDto dto = new OrderDto();
        dto.setCustomerName("Carol");
        dto.setProductName("Pencil");
        dto.setQuantity(5);

        Order entity = OrderMapper.toEntity(dto);
        assertEquals("Carol", entity.getCustomerName());
        assertEquals("Pencil", entity.getProductName());
        assertEquals(5, entity.getQuantity());
    }

    @Test
    void fromCreateRequest_itemsPreferred() {
        CreateOrderItemRequest item1 = new CreateOrderItemRequest();
        item1.setProductName("Bag");
        item1.setQuantity(1);
        CreateOrderItemRequest item2 = new CreateOrderItemRequest();
        item2.setProductName("Shoes");
        item2.setQuantity(2);

        CreateOrderRequest req = new CreateOrderRequest();
        req.setCustomerName("Dave");
        req.setItems(List.of(item1, item2));

        Order order = OrderMapper.fromCreateRequest(req);
        assertEquals("Dave", order.getCustomerName());
        assertNotNull(order.getItems());
        assertEquals(2, order.getItems().size());
        assertNull(order.getProductName());
        assertNull(order.getQuantity());
    }

    @Test
    void fromCreateRequest_legacyWhenNoItems() {
        CreateOrderRequest req = new CreateOrderRequest();
        req.setCustomerName("Eve");
        req.setProductName("Ruler");
        req.setQuantity(7);

        Order order = OrderMapper.fromCreateRequest(req);
        assertEquals("Eve", order.getCustomerName());
        assertEquals("Ruler", order.getProductName());
        assertEquals(7, order.getQuantity());
        assertNotNull(order.getItems());
        assertEquals(0, order.getItems().size());
    }
}
