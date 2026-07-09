package com.foodorder.order.camunda;

import com.foodorder.order.client.DeliveryClient;
import com.foodorder.order.dto.OrderStatusChangedEvent;
import com.foodorder.order.entity.OrderStatus;
import com.foodorder.order.messaging.OrderProducer;
import com.foodorder.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Camunda service-task delegate: "Deliver Order".
 * Calls the Delivery Service via Feign to assign a driver and mark the order delivered.
 */
@Component("deliveryDelegate")
@RequiredArgsConstructor
@Slf4j
public class DeliveryDelegate implements JavaDelegate {

    private final DeliveryClient deliveryClient;
    private final OrderRepository orderRepository;
    private final OrderProducer orderProducer;

    @Override
    public void execute(DelegateExecution execution) {
        Long orderId = (Long) execution.getVariable("orderId");
        Long customerUserId = (Long) execution.getVariable("customerUserId");
        String customerName = (String) execution.getVariable("customerName");
        String item = (String) execution.getVariable("item");

        orderRepository.findById(orderId).ifPresent(o -> {
            o.setStatus(OrderStatus.OUT_FOR_DELIVERY);
            orderRepository.save(o);
        });
        log.info("[OrderService] Order #{} - Status: OUT_FOR_DELIVERY", orderId);
        orderProducer.publishStatusChanged(new OrderStatusChangedEvent(orderId, customerUserId, customerName, item, "OUT_FOR_DELIVERY"));

        Map<String, Object> request = new HashMap<>();
        request.put("orderId", orderId);

        try {
            Map<String, Object> response = deliveryClient.deliver(request);
            log.info("[DeliveryService] Order #{} - Driver {} - {}", orderId,
                    response != null ? response.get("driverName") : "assigned",
                    response != null ? response.get("status") : "DELIVERED");
        } catch (Exception ex) {
            log.error("[DeliveryService] Order #{} - Delivery call failed: {}", orderId, ex.getMessage());
        }
    }
}
