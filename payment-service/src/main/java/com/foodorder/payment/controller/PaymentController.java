package com.foodorder.payment.controller;

import com.foodorder.payment.dto.*;
import com.foodorder.payment.entity.Payment;
import com.foodorder.payment.entity.PaymentStatus;
import com.foodorder.payment.messaging.PaymentResultProducer;
import com.foodorder.payment.repository.PaymentRepository;
import com.foodorder.payment.service.RazorpayService;
import com.razorpay.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * Two-step Razorpay flow, called by:
 *  1) /initiate — the Order Service's PaymentInitiateDelegate (Camunda service task)
 *  2) /confirm  — the React frontend directly, right after the Razorpay checkout modal succeeds
 */
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final PaymentRepository paymentRepository;
    private final RazorpayService razorpayService;
    private final PaymentResultProducer paymentResultProducer;

    @PostMapping("/initiate")
    public InitiatePaymentResponse initiate(@RequestBody InitiatePaymentRequest request) {
        log.info("[PaymentService] Order #{} - Initiating Razorpay order...", request.getOrderId());

        try {
            Order razorpayOrder = razorpayService.createOrder(request.getOrderId(), request.getAmount());
            String razorpayOrderId = razorpayOrder.get("id");

            Payment payment = Payment.builder()
                    .orderId(request.getOrderId())
                    .amount(request.getAmount())
                    .status(PaymentStatus.PENDING)
                    .razorpayOrderId(razorpayOrderId)
                    .build();
            paymentRepository.save(payment);

            log.info("[PaymentService] Order #{} - Razorpay order created (razorpayOrderId={})",
                    request.getOrderId(), razorpayOrderId);

            return new InitiatePaymentResponse(request.getOrderId(), razorpayOrderId,
                    request.getAmount(), "INR", razorpayService.getKeyId());
        } catch (Exception ex) {
            log.error("[PaymentService] Order #{} - Failed to create Razorpay order: {}",
                    request.getOrderId(), ex.getMessage());
            throw new RuntimeException("Could not initiate payment", ex);
        }
    }

    @PostMapping("/confirm")
    public ConfirmPaymentResponse confirm(@RequestBody ConfirmPaymentRequest request) {
        log.info("[PaymentService] Order #{} - Verifying Razorpay signature...", request.getOrderId());

        boolean verified = razorpayService.verifySignature(
                request.getRazorpayOrderId(), request.getRazorpayPaymentId(), request.getRazorpaySignature());

        Payment payment = paymentRepository.findByOrderId(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("No payment record for order " + request.getOrderId()));

        payment.setStatus(verified ? PaymentStatus.SUCCESS : PaymentStatus.FAILED);
        payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
        paymentRepository.save(payment);

        log.info("[PaymentService] Order #{} - Payment {}", request.getOrderId(), payment.getStatus());

        paymentResultProducer.publish(new PaymentResultEvent(
                request.getOrderId(), verified, request.getRazorpayPaymentId()));

        String message = verified ? "Payment verified successfully" : "Signature verification failed";
        return new ConfirmPaymentResponse(request.getOrderId(), payment.getStatus(), message);
    }

    @GetMapping("/config")
    public java.util.Map<String, String> config() {
        return java.util.Map.of("keyId", razorpayService.getKeyId());
    }

    @GetMapping("/health")
    public String health() {
        return "payment-service is up";
    }
}
