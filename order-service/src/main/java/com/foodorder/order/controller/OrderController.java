package com.foodorder.order.controller;

import com.foodorder.order.dto.CreateOrderRequest;
import com.foodorder.order.dto.OrderCreatedEvent;
import com.foodorder.order.dto.OrderResponse;
import com.foodorder.order.entity.Order;
import com.foodorder.order.messaging.OrderProducer;
import com.foodorder.order.repository.OrderRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderRepository orderRepository;
    private final OrderProducer orderProducer;

    /**
     * POST /api/orders — create a new order (status PLACED) and publish
     * order.created to Kafka. Requires login: the Gateway's AuthFilter
     * validates the JWT and forwards the caller's id as X-User-Id.
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request,
                                                       @RequestHeader("X-User-Id") Long customerUserId) {
        Order order = Order.builder()
                .customerUserId(customerUserId)
                .customerName(request.getCustomerName())
                .item(request.getItem())
                .amount(request.getAmount())
                .build();

        Order saved = orderRepository.save(order);
        log.info("[OrderService] Order #{} - Status: PLACED, Workflow started", saved.getId());

        orderProducer.publishOrderCreated(new OrderCreatedEvent(
                saved.getId(), saved.getCustomerUserId(), saved.getCustomerName(), saved.getItem(), saved.getAmount()));

        return ResponseEntity.status(HttpStatus.CREATED).body(OrderResponse.from(saved));
    }

    /** GET /api/orders/my — the logged-in customer's own orders, used by the dashboard poll. */
    @GetMapping("/my")
    public List<OrderResponse> myOrders(@RequestHeader("X-User-Id") Long customerUserId) {
        return orderRepository.findByCustomerUserId(customerUserId)
                .stream()
                .map(OrderResponse::from)
                .toList();
    }

    /** GET /api/orders/{id} — detailed status of a single order. */
    @GetMapping("/{id}")
    public OrderResponse getOrder(@PathVariable Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order " + id + " not found"));
        return OrderResponse.from(order);
    }
}
