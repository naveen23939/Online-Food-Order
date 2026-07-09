package com.foodorder.delivery.controller;

import com.foodorder.delivery.dto.DeliverOrderRequest;
import com.foodorder.delivery.dto.DeliveryResultResponse;
import com.foodorder.delivery.entity.Delivery;
import com.foodorder.delivery.entity.DeliveryStatus;
import com.foodorder.delivery.repository.DeliveryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Called by Camunda (via the Order Service's DeliveryDelegate) as the
 * "Deliver Order" service task. Assigns a mock driver and saves a
 * delivery record to its own "deliveries" table.
 */
@RestController
@RequestMapping("/api/delivery")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class DeliveryController {

    private static final List<String> DRIVERS = List.of("Arun", "Priya", "Karthik", "Divya", "Suresh");

    private final DeliveryRepository deliveryRepository;

    @PostMapping("/deliver")
    public DeliveryResultResponse deliver(@RequestBody DeliverOrderRequest request) {
        String driverName = DRIVERS.get(ThreadLocalRandom.current().nextInt(DRIVERS.size()));
        log.info("[DeliveryService] Order #{} - Driver assigned, delivering...", request.getOrderId());

        Delivery delivery = Delivery.builder()
                .orderId(request.getOrderId())
                .driverName(driverName)
                .status(DeliveryStatus.DELIVERED)
                .deliveredAt(LocalDateTime.now())
                .build();
        deliveryRepository.save(delivery);

        log.info("[DeliveryService] Order #{} - DELIVERED by {}", request.getOrderId(), driverName);

        return new DeliveryResultResponse(request.getOrderId(), driverName, DeliveryStatus.DELIVERED);
    }
}
