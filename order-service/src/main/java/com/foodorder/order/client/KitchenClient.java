package com.foodorder.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "kitchen-service")
public interface KitchenClient {

    @PostMapping("/api/kitchen/prepare")
    Map<String, Object> prepare(@RequestBody Map<String, Object> request);
}
