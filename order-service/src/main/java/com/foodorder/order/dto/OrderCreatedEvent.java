package com.foodorder.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Published to the Kafka "order.created" topic. Consumed by the same
 * Order Service (OrderConsumer), which starts the Camunda "orderProcess"
 * instance — this decouples the REST call from workflow start-up.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedEvent implements Serializable {
    private Long orderId;
    private Long customerUserId;
    private String customerName;
    private String item;
    private BigDecimal amount;
}
