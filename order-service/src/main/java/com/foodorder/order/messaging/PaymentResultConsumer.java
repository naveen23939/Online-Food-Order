package com.foodorder.order.messaging;

import com.foodorder.order.dto.PaymentResultEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.RuntimeService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes PaymentResultEvent from the "payment.result" Kafka topic
 * (published by payment-service after Razorpay signature verification)
 * and correlates it into the Camunda process instance that's paused at
 * "Wait for Payment Confirmation", resuming the workflow.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentResultConsumer {

    private final RuntimeService runtimeService;

    @KafkaListener(topics = "${kafka.topics.payment-result}", groupId = "${spring.kafka.consumer.group-id}")
    public void onPaymentResult(PaymentResultEvent event) {
        log.info("[OrderService] Order #{} - Received payment result: {}",
                event.getOrderId(), event.isSuccess() ? "SUCCESS" : "FAILED");

        runtimeService.createMessageCorrelation("PaymentConfirmed")
                .processInstanceBusinessKey(event.getOrderId().toString())
                .setVariable("paymentSuccess", event.isSuccess())
                .correlate();
    }
}
