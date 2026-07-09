package com.foodorder.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Sent by the React frontend's Razorpay checkout success handler. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmPaymentRequest {
    private Long orderId;
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private String razorpaySignature;
}
