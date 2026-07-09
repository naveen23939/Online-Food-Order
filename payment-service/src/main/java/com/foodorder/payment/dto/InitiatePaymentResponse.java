package com.foodorder.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Returned to the Order Service (Camunda delegate), then relayed to the frontend so it can open Razorpay Checkout. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InitiatePaymentResponse {
    private Long orderId;
    private String razorpayOrderId;
    private BigDecimal amount;
    private String currency;
    private String razorpayKeyId; // public key — safe to expose to the frontend
}
