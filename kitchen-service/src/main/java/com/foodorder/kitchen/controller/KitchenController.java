package com.foodorder.kitchen.controller;

import com.foodorder.kitchen.dto.KitchenResultResponse;
import com.foodorder.kitchen.dto.PrepareFoodRequest;
import com.foodorder.kitchen.entity.KitchenStatus;
import com.foodorder.kitchen.entity.KitchenTicket;
import com.foodorder.kitchen.repository.KitchenTicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Called by Camunda (via the Order Service's KitchenDelegate) as the
 * "Prepare Food" service task. Simulates food preparation and saves a
 * kitchen ticket to its own "kitchen_tickets" table.
 */
@RestController
@RequestMapping("/api/kitchen")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class KitchenController {

    private final KitchenTicketRepository kitchenTicketRepository;

    @PostMapping("/prepare")
    public KitchenResultResponse prepare(@RequestBody PrepareFoodRequest request) {
        log.info("[KitchenService] Order #{} - Kitchen ticket created, preparing food...", request.getOrderId());

        int prepTimeSecs = ThreadLocalRandom.current().nextInt(30, 180);

        KitchenTicket ticket = KitchenTicket.builder()
                .orderId(request.getOrderId())
                .item(request.getItem())
                .status(KitchenStatus.READY)
                .prepTimeSecs(prepTimeSecs)
                .build();
        kitchenTicketRepository.save(ticket);

        log.info("[KitchenService] Order #{} - Food READY (prep time ~{}s)", request.getOrderId(), prepTimeSecs);

        return new KitchenResultResponse(request.getOrderId(), KitchenStatus.READY, prepTimeSecs);
    }
}
