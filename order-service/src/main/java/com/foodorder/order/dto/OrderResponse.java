package com.foodorder.order.dto;

import com.foodorder.order.entity.Order;
import com.foodorder.order.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private String customerName;
    private String item;
    private BigDecimal amount;
    private OrderStatus status;
    private String razorpayOrderId; // null until Task_InitiatePayment has run
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerName(),
                order.getItem(),
                order.getAmount(),
                order.getStatus(),
                order.getRazorpayOrderId(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
