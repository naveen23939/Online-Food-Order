package com.foodorder.payment.messaging;

import com.foodorder.payment.dto.PaymentResultEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentResultProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.payment-result}")
    private String paymentResultTopic;

    public void publish(PaymentResultEvent event) {
        kafkaTemplate.send(paymentResultTopic, event.getOrderId().toString(), event);
        log.info("[PaymentService] Order #{} - Published payment result ({}) to Kafka",
                event.getOrderId(), event.isSuccess() ? "SUCCESS" : "FAILED");
    }
}
