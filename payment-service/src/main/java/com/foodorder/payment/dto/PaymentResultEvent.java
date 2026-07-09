package com.foodorder.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** Published to Kafka "payment.result" — order-service consumes this to resume the paused Camunda process. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResultEvent implements Serializable {
    private Long orderId;
    private boolean success;
    private String razorpayPaymentId;
}
