package com.foodorder.order.camunda;

import com.foodorder.order.client.PaymentClient;
import com.foodorder.order.entity.OrderStatus;
import com.foodorder.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Camunda service-task delegate: "Initiate Razorpay Payment".
 * Calls Payment Service to create a Razorpay order, stores the
 * razorpayOrderId on the Order entity (so the frontend can fetch it and
 * open the Razorpay checkout modal), then the process pauses at the
 * following intermediate message catch event until the customer actually
 * pays and PaymentResultConsumer correlates the outcome back in.
 */
@Component("paymentInitiateDelegate")
@RequiredArgsConstructor
@Slf4j
public class PaymentInitiateDelegate implements JavaDelegate {

    private final PaymentClient paymentClient;
    private final OrderRepository orderRepository;

    @Override
    public void execute(DelegateExecution execution) {
        Long orderId = (Long) execution.getVariable("orderId");
        Double amount = (Double) execution.getVariable("amount");

        Map<String, Object> request = new HashMap<>();
        request.put("orderId", orderId);
        request.put("amount", amount);

        try {
            Map<String, Object> response = paymentClient.initiate(request);
            String razorpayOrderId = response != null ? String.valueOf(response.get("razorpayOrderId")) : null;

            orderRepository.findById(orderId).ifPresent(o -> {
                o.setStatus(OrderStatus.AWAITING_PAYMENT);
                o.setRazorpayOrderId(razorpayOrderId);
                orderRepository.save(o);
            });

            log.info("[OrderService] Order #{} - Status: AWAITING_PAYMENT (razorpayOrderId={})", orderId, razorpayOrderId);
        } catch (Exception ex) {
            log.error("[OrderService] Order #{} - Failed to initiate payment: {}", orderId, ex.getMessage());
            // Leave order in PLACED; a production version would retry or move to a FAILED state here.
        }
    }
}
