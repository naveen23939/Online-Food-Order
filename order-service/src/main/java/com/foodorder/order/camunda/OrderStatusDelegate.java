package com.foodorder.order.camunda;

import com.foodorder.order.dto.OrderStatusChangedEvent;
import com.foodorder.order.entity.OrderStatus;
import com.foodorder.order.messaging.OrderProducer;
import com.foodorder.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

/**
 * Camunda service-task delegate used at the two workflow terminal points:
 *  - "Update Order: DELIVERED" (happy path)
 *  - "Update Order: CANCELLED" (payment failed path)
 * A single delegate infers the right final status from paymentSuccess and
 * is reused on both BPMN tasks; also publishes the terminal status-changed
 * event so Notification Service can email/push the customer.
 */
@Component("orderStatusDelegate")
@RequiredArgsConstructor
@Slf4j
public class OrderStatusDelegate implements JavaDelegate {

    private final OrderRepository orderRepository;
    private final OrderProducer orderProducer;

    @Override
    public void execute(DelegateExecution execution) {
        Long orderId = (Long) execution.getVariable("orderId");
        Long customerUserId = (Long) execution.getVariable("customerUserId");
        String customerName = (String) execution.getVariable("customerName");
        String item = (String) execution.getVariable("item");
        Boolean paymentSuccess = (Boolean) execution.getVariable("paymentSuccess");
        OrderStatus finalStatus = Boolean.TRUE.equals(paymentSuccess) ? OrderStatus.DELIVERED : OrderStatus.CANCELLED;

        orderRepository.findById(orderId).ifPresent(order -> {
            order.setStatus(finalStatus);
            orderRepository.save(order);
        });

        orderProducer.publishStatusChanged(
                new OrderStatusChangedEvent(orderId, customerUserId, customerName, item, finalStatus.name()));

        if (finalStatus == OrderStatus.DELIVERED) {
            log.info("[OrderService] Order #{} - Workflow COMPLETE (DELIVERED)", orderId);
        } else {
            log.info("[OrderService] Order #{} - CANCELLED (payment failed)", orderId);
        }
    }
}
