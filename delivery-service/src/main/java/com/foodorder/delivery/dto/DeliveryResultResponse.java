package com.foodorder.delivery.dto;

import com.foodorder.delivery.entity.DeliveryStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryResultResponse {
    private Long orderId;
    private String driverName;
    private DeliveryStatus status;
}
