package com.foodorder.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/** Resolved via Eureka by service name — no hardcoded host:port. */
@FeignClient(name = "payment-service")
public interface PaymentClient {

    @PostMapping("/api/payments/initiate")
    Map<String, Object> initiate(@RequestBody Map<String, Object> request);
}
