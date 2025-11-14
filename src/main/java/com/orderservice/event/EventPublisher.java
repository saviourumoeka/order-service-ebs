package com.orderservice.event;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public EventPublisher(RabbitTemplate rabbitTemplate,
                          @Value("${app.rabbitmq.exchange}") String exchange,
                          @Value("${app.rabbitmq.routing-key}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    public void publishOrderEvent(OrderEvent event) {
        rabbitTemplate.convertAndSend(exchange, routingKey, event);
    }
}
