package com.orderservice.event;

import com.orderservice.module.order.dao.Order;
import com.orderservice.module.order.dao.OrderItem;
import com.orderservice.module.order.dao.OrderStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderEventTest {

    @Test
    void from_withItems_populatesAllFields() {
        OrderItem i1 = new OrderItem();
        i1.setProductName("Book");
        i1.setQuantity(2);
        OrderItem i2 = new OrderItem();
        i2.setProductName("Pen");
        i2.setQuantity(3);

        Order order = new Order();
        order.setId(5L);
        order.setCustomerName("Alice");
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(Instant.now());
        order.setItems(List.of(i1, i2));

        OrderEvent ev = OrderEvent.from(order);
        assertNotNull(ev);
        assertEquals(5L, ev.getOrderId());
        assertEquals("Alice", ev.getCustomerName());
        assertEquals(OrderStatus.PENDING, ev.getStatus());
        assertNotNull(ev.getCreatedAt());
        assertEquals(2, ev.getTotalItems());
        assertEquals(2, ev.getItems().size());
        assertEquals("Book", ev.getItems().get(0).getProductName());
        assertEquals(3, ev.getItems().get(1).getQuantity());
    }

    @Test
    void from_withLegacySingleItem_buildsOneItem() {
        Order order = new Order();
        order.setId(6L);
        order.setCustomerName("Bob");
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(Instant.now());
        order.setProductName("Notebook");
        order.setQuantity(1);

        OrderEvent ev = OrderEvent.from(order);
        assertNotNull(ev);
        assertEquals(1, ev.getTotalItems());
        assertEquals(1, ev.getItems().size());
        assertEquals("Notebook", ev.getItems().get(0).getProductName());
        assertEquals(1, ev.getItems().get(0).getQuantity());
    }

    @Test
    void from_nullOrder_returnsNull() {
        assertNull(OrderEvent.from(null));
    }
}
