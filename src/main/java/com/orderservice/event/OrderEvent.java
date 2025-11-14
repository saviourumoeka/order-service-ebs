package com.orderservice.event;

import com.orderservice.module.order.dao.Order;
import com.orderservice.module.order.dao.OrderItem;
import com.orderservice.module.order.dao.OrderStatus;
import lombok.Data;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Data
public class OrderEvent {
    private Long orderId;
    private String customerName;
    private OrderStatus status;
    private Instant createdAt;
    private Integer totalItems;
    private List<OrderItemEvent> items = new ArrayList<>();

    @Data
    public static class OrderItemEvent {
        private String productName;
        private Integer quantity;
    }

    public static OrderEvent from(Order order) {
        if (order == null) return null;
        OrderEvent ev = new OrderEvent();
        ev.setOrderId(order.getId());
        ev.setCustomerName(order.getCustomerName());
        ev.setStatus(order.getStatus());
        ev.setCreatedAt(order.getCreatedAt());

        List<OrderItemEvent> itemEvents = new ArrayList<>();
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            for (OrderItem it : order.getItems()) {
                if (it == null) continue;
                OrderItemEvent ie = new OrderItemEvent();
                ie.setProductName(it.getProductName());
                ie.setQuantity(it.getQuantity());
                itemEvents.add(ie);
            }
        } else if (order.getProductName() != null && order.getQuantity() != null) {
            OrderItemEvent ie = new OrderItemEvent();
            ie.setProductName(order.getProductName());
            ie.setQuantity(order.getQuantity());
            itemEvents.add(ie);
        }
        ev.setItems(itemEvents);
        ev.setTotalItems(itemEvents.size());
        return ev;
    }
}
