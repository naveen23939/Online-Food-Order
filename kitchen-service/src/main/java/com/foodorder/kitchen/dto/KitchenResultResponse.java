package com.foodorder.kitchen.dto;

import com.foodorder.kitchen.entity.KitchenStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KitchenResultResponse {
    private Long orderId;
    private KitchenStatus status;
    private Integer prepTimeSecs;
}
