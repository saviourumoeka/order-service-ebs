package com.orderservice.module.order.service;

import com.orderservice.event.EventPublisher;
import com.orderservice.event.OrderEvent;
import com.orderservice.module.order.controller.createOrder.CreateOrderRequest;
import com.orderservice.module.order.dao.Order;
import com.orderservice.module.order.dao.OrderDto;
import com.orderservice.module.order.dao.OrderMapper;
import com.orderservice.module.order.dao.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final EventPublisher eventPublisher;

    public OrderDto createOrder(CreateOrderRequest request) {
        Order order = OrderMapper.fromCreateRequest(request);
        Order savedOrder = orderRepository.save(order);

        // Publish order created event
        OrderEvent event = OrderEvent.from(savedOrder);
        eventPublisher.publishOrderEvent(event);

        return OrderMapper.toDto(savedOrder);
    }

    @Transactional(readOnly = true)
    public Optional<OrderDto> getOrderById(Long id) {
        return orderRepository.findById(id)
                .map(OrderMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<OrderDto> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(OrderMapper::toDto)
                .collect(Collectors.toList());
    }

    public Optional<OrderDto> updateOrder(Long id, CreateOrderRequest request) {
        return orderRepository.findById(id)
                .map(existingOrder -> {
                    existingOrder.setCustomerName(request.getCustomerName());
                    if (request.getItems() != null && !request.getItems().isEmpty()) {
                        // replace items
                        var newItems = request.getItems().stream()
                                .map(i -> {
                                    var item = new com.orderservice.module.order.dao.OrderItem();
                                    item.setProductName(i.getProductName());
                                    item.setQuantity(i.getQuantity());
                                    return item;
                                })
                                .toList();
                        existingOrder.setItems(newItems);
                        // Clear legacy fields
                        existingOrder.setProductName(null);
                        existingOrder.setQuantity(null);
                    } else {
                        // legacy single-product update
                        existingOrder.setProductName(request.getProductName());
                        existingOrder.setQuantity(request.getQuantity());
                        existingOrder.setItems(null);
                    }
                    Order updatedOrder = orderRepository.save(existingOrder);
                    return OrderMapper.toDto(updatedOrder);
                });
    }

    public boolean deleteOrder(Long id) {
        if (orderRepository.existsById(id)) {
            orderRepository.deleteById(id);
            return true;
        }
        return false;
    }
}