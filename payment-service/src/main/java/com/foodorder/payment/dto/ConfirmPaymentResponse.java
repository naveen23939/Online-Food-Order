package com.foodorder.payment.dto;

import com.foodorder.payment.entity.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmPaymentResponse {
    private Long orderId;
    private PaymentStatus status;
    private String message;
}
