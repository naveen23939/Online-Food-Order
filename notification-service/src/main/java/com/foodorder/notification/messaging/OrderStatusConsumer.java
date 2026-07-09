package com.foodorder.notification.messaging;

import com.foodorder.notification.dto.OrderStatusChangedEvent;
import com.foodorder.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderStatusConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "${kafka.topics.order-status-changed}", groupId = "${spring.kafka.consumer.group-id}")
    public void onOrderStatusChanged(OrderStatusChangedEvent event) {
        notificationService.notifyCustomer(event);
    }
}
