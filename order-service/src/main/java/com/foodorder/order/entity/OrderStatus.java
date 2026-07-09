package com.foodorder.order.entity;

public enum OrderStatus {
    PLACED,
    AWAITING_PAYMENT,
    PAYMENT_PROCESSING,
    KITCHEN_PREP,
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED
}
