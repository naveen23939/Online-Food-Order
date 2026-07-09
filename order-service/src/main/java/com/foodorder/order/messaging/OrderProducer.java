package com.foodorder.order.messaging;

import com.foodorder.order.dto.OrderCreatedEvent;
import com.foodorder.order.dto.OrderStatusChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/** Publishes order lifecycle events to Kafka (replaces the old ActiveMQ producer). */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.order-created}")
    private String orderCreatedTopic;

    @Value("${kafka.topics.order-status-changed}")
    private String orderStatusChangedTopic;

    public void publishOrderCreated(OrderCreatedEvent event) {
        kafkaTemplate.send(orderCreatedTopic, event.getOrderId().toString(), event);
        log.info("[OrderService] Order #{} - Published to '{}' topic", event.getOrderId(), orderCreatedTopic);
    }

    public void publishStatusChanged(OrderStatusChangedEvent event) {
        kafkaTemplate.send(orderStatusChangedTopic, event.getOrderId().toString(), event);
        log.info("[OrderService] Order #{} - Status change '{}' published for notifications",
                event.getOrderId(), event.getNewStatus());
    }
}
