package com.foodorder.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** Mirrors order-service's OrderStatusChangedEvent field-for-field for Kafka/Jackson deserialization. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusChangedEvent implements Serializable {
    private Long orderId;
    private Long customerUserId;
    private String customerName;
    private String item;
    private String newStatus;
}
