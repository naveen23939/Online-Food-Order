package com.foodorder.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Order Service - REST entry point for the Online Food Order Processing System.
 * Also embeds the Camunda BPMN workflow engine that orchestrates the order lifecycle,
 * registers with Eureka, and reaches Payment/Kitchen/Delivery services via Feign.
 */
@SpringBootApplication
@EnableFeignClients
public class OrderServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
