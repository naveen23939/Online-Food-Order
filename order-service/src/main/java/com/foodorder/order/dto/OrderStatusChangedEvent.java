package com.foodorder.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Published to Kafka "order.status-changed" on every lifecycle transition.
 * Consumed by notification-service to email/push the customer, mirroring
 * DineOnTime's booking.confirmed / booking.cancelled events.
 */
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
