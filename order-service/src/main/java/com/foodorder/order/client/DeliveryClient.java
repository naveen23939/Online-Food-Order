package com.foodorder.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "delivery-service")
public interface DeliveryClient {

    @PostMapping("/api/delivery/deliver")
    Map<String, Object> deliver(@RequestBody Map<String, Object> request);
}
