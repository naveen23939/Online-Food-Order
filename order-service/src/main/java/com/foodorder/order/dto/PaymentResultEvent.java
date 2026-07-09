package com.foodorder.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Consumed from the Kafka "payment.result" topic, published by
 * payment-service after it verifies (or fails to verify) the Razorpay
 * signature. Order Service correlates this back into the paused Camunda
 * process instance (business key = orderId).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResultEvent implements Serializable {
    private Long orderId;
    private boolean success;
    private String razorpayPaymentId;
}
