package com.orderservice.event;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class EventPublisherTest {

    @Test
    void publishOrderEvent_sendsToConfiguredExchangeAndRoutingKey() {
        RabbitTemplate template = mock(RabbitTemplate.class);
        EventPublisher publisher = new EventPublisher(template, "ex", "route");

        OrderEvent event = new OrderEvent();
        event.setCustomerName("Alice");

        publisher.publishOrderEvent(event);

        ArgumentCaptor<Object> bodyCaptor = ArgumentCaptor.forClass(Object.class);
        verify(template, times(1)).convertAndSend(eq("ex"), eq("route"), bodyCaptor.capture());
        assertEquals(event, bodyCaptor.getValue());
    }
}
