package com.foodorder.order.camunda;

import com.foodorder.order.client.KitchenClient;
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
 * Camunda service-task delegate: "Prepare Food".
 * Only reached when paymentSuccess == true. Calls the Kitchen Service via Feign.
 */
@Component("kitchenDelegate")
@RequiredArgsConstructor
@Slf4j
public class KitchenDelegate implements JavaDelegate {

    private final KitchenClient kitchenClient;
    private final OrderRepository orderRepository;
    private final OrderProducer orderProducer;

    @Override
    public void execute(DelegateExecution execution) {
        Long orderId = (Long) execution.getVariable("orderId");
        Long customerUserId = (Long) execution.getVariable("customerUserId");
        String customerName = (String) execution.getVariable("customerName");
        String item = (String) execution.getVariable("item");

        orderRepository.findById(orderId).ifPresent(o -> {
            o.setStatus(OrderStatus.KITCHEN_PREP);
            orderRepository.save(o);
        });
        log.info("[OrderService] Order #{} - Status: KITCHEN_PREP", orderId);
        orderProducer.publishStatusChanged(new OrderStatusChangedEvent(orderId, customerUserId, customerName, item, "KITCHEN_PREP"));

        Map<String, Object> request = new HashMap<>();
        request.put("orderId", orderId);
        request.put("item", item);

        try {
            Map<String, Object> response = kitchenClient.prepare(request);
            log.info("[KitchenService] Order #{} - Food {}", orderId, response != null ? response.get("status") : "READY");
        } catch (Exception ex) {
            log.error("[KitchenService] Order #{} - Kitchen call failed: {}", orderId, ex.getMessage());
        }
    }
}
