package com.orderservice.module.order;

import com.orderservice.event.EventPublisher;
import com.orderservice.event.OrderEvent;
import com.orderservice.module.order.controller.createOrder.CreateOrderItemRequest;
import com.orderservice.module.order.controller.createOrder.CreateOrderRequest;
import com.orderservice.module.order.dao.Order;
import com.orderservice.module.order.dao.OrderDto;
import com.orderservice.module.order.dao.OrderItem;
import com.orderservice.module.order.dao.OrderRepository;
import com.orderservice.module.order.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private EventPublisher eventPublisher;

    @InjectMocks
    private OrderService orderService;

    private CreateOrderRequest legacyCreateReq;
    private CreateOrderRequest itemsCreateReq;

    @BeforeEach
    void setup() {
        legacyCreateReq = new CreateOrderRequest();
        legacyCreateReq.setCustomerName("Alice");
        legacyCreateReq.setProductName("Book");
        legacyCreateReq.setQuantity(2);

        CreateOrderItemRequest i1 = new CreateOrderItemRequest();
        i1.setProductName("Pen");
        i1.setQuantity(3);
        CreateOrderItemRequest i2 = new CreateOrderItemRequest();
        i2.setProductName("Ruler");
        i2.setQuantity(1);
        itemsCreateReq = new CreateOrderRequest();
        itemsCreateReq.setCustomerName("Bob");
        itemsCreateReq.setItems(List.of(i1, i2));
    }

    @Test
    void createOrder_legacyFields_savesAndPublishesEvent() {
        Order saved = new Order();
        saved.setId(1L);
        saved.setCustomerName("Alice");
        saved.setProductName("Book");
        saved.setQuantity(2);
        when(orderRepository.save(any(Order.class))).thenReturn(saved);

        OrderDto result = orderService.createOrder(legacyCreateReq);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Alice", result.getCustomerName());
        assertEquals("Book", result.getProductName());
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(eventPublisher, times(1)).publishOrderEvent(any(OrderEvent.class));
    }

    @Test
    void createOrder_withItems_savesAndPublishesEvent_containsItems() {
        OrderItem it1 = new OrderItem(); it1.setProductName("Pen"); it1.setQuantity(3);
        OrderItem it2 = new OrderItem(); it2.setProductName("Ruler"); it2.setQuantity(1);
        Order saved = new Order();
        saved.setId(2L);
        saved.setCustomerName("Bob");
        saved.setItems(List.of(it1, it2));
        when(orderRepository.save(any(Order.class))).thenReturn(saved);

        OrderDto result = orderService.createOrder(itemsCreateReq);

        assertEquals(2L, result.getId());
        assertNotNull(result.getItems());
        assertEquals(2, result.getItems().size());

        // capture published event
        ArgumentCaptor<OrderEvent> captor = ArgumentCaptor.forClass(OrderEvent.class);
        verify(eventPublisher).publishOrderEvent(captor.capture());
        OrderEvent ev = captor.getValue();
        assertEquals(2, ev.getTotalItems());
    }

    @Test
    void getOrderById_present_returnsDto() {
        Order entity = new Order();
        entity.setId(5L);
        entity.setCustomerName("C1");
        when(orderRepository.findById(5L)).thenReturn(Optional.of(entity));

        var result = orderService.getOrderById(5L);
        assertTrue(result.isPresent());
        assertEquals(5L, result.get().getId());
    }

    @Test
    void getOrderById_absent_returnsEmpty() {
        when(orderRepository.findById(9L)).thenReturn(Optional.empty());
        var result = orderService.getOrderById(9L);
        assertTrue(result.isEmpty());
    }

    @Test
    void getAllOrders_mapsToDtos() {
        Order e1 = new Order(); e1.setId(1L);
        Order e2 = new Order(); e2.setId(2L);
        when(orderRepository.findAll()).thenReturn(List.of(e1, e2));
        var list = orderService.getAllOrders();
        assertEquals(2, list.size());
        assertEquals(1L, list.get(0).getId());
    }

    @Test
    void updateOrder_legacyPath_updatesFields() {
        Order existing = new Order();
        existing.setId(7L);
        existing.setCustomerName("A");
        when(orderRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        CreateOrderRequest req = new CreateOrderRequest();
        req.setCustomerName("A2");
        req.setProductName("Book");
        req.setQuantity(1);

        var updated = orderService.updateOrder(7L, req);
        assertTrue(updated.isPresent());
        assertEquals("A2", updated.get().getCustomerName());
        assertEquals("Book", updated.get().getProductName());
        assertEquals(1, updated.get().getQuantity());
    }

    @Test
    void updateOrder_itemsPath_replacesItemsAndClearsLegacy() {
        Order existing = new Order();
        existing.setId(8L);
        existing.setProductName("Old");
        existing.setQuantity(9);
        when(orderRepository.findById(8L)).thenReturn(Optional.of(existing));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        CreateOrderItemRequest i = new CreateOrderItemRequest();
        i.setProductName("New");
        i.setQuantity(2);
        CreateOrderRequest req = new CreateOrderRequest();
        req.setCustomerName("X");
        req.setItems(List.of(i));

        var updated = orderService.updateOrder(8L, req);
        assertTrue(updated.isPresent());
        assertNull(updated.get().getProductName());
        assertNull(updated.get().getQuantity());
        assertEquals(1, updated.get().getItems().size());
    }

    @Test
    void deleteOrder_existing_returnsTrue() {
        when(orderRepository.existsById(3L)).thenReturn(true);
        doNothing().when(orderRepository).deleteById(3L);
        assertTrue(orderService.deleteOrder(3L));
    }

    @Test
    void deleteOrder_missing_returnsFalse() {
        when(orderRepository.existsById(4L)).thenReturn(false);
        assertFalse(orderService.deleteOrder(4L));
        verify(orderRepository, never()).deleteById(anyLong());
    }
}
