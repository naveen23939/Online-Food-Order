package com.foodorder.order.messaging;

import com.foodorder.order.dto.OrderCreatedEvent;
import com.foodorder.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * Consumes OrderCreatedEvent from the "order.created" Kafka topic and
 * starts the Camunda "orderProcess" workflow instance for that order.
 * The process instance's business key is set to the order id, which is
 * how PaymentResultConsumer later correlates the async payment message
 * back into this exact running instance.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderConsumer {

    private final RuntimeService runtimeService;
    private final OrderRepository orderRepository;

    @KafkaListener(topics = "${kafka.topics.order-created}", groupId = "${spring.kafka.consumer.group-id}")
    @Transactional
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("[OrderService] Order #{} - Consumed from Kafka, starting Camunda workflow", event.getOrderId());

        Map<String, Object> variables = new HashMap<>();
        variables.put("orderId", event.getOrderId());
        variables.put("customerUserId", event.getCustomerUserId());
        variables.put("customerName", event.getCustomerName());
        variables.put("item", event.getItem());
        variables.put("amount", event.getAmount().doubleValue());

        ProcessInstance instance = runtimeService.startProcessInstanceByKey(
                "orderProcess", event.getOrderId().toString(), variables);

        orderRepository.findById(event.getOrderId()).ifPresent(order -> {
            order.setProcessInstanceId(instance.getProcessInstanceId());
            orderRepository.save(order);
        });

        log.info("[OrderService] Order #{} - Workflow started (processInstanceId={})",
                event.getOrderId(), instance.getProcessInstanceId());
    }
}
