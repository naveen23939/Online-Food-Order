package com.foodorder.notification.service;

import com.foodorder.notification.dto.OrderStatusChangedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
public class NotificationService {

    private final JavaMailSender mailSender;

    @Value("${notification.email-enabled:false}")
    private boolean emailEnabled;

    public NotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    private static final Map<String, String> STATUS_MESSAGES = Map.of(
            "AWAITING_PAYMENT", "Please complete payment to confirm your order",
            "KITCHEN_PREP", "Great news — the kitchen has started preparing your food",
            "OUT_FOR_DELIVERY", "Your order is on its way",
            "DELIVERED", "Your order has been delivered. Enjoy your meal!",
            "CANCELLED", "Your order was cancelled because payment could not be verified"
    );

    public void notifyCustomer(OrderStatusChangedEvent event) {
        String message = STATUS_MESSAGES.getOrDefault(event.getNewStatus(), "Order status updated: " + event.getNewStatus());

        // Always log — this is what the take-home's "console log per step" requirement is checking for.
        log.info("[NotificationService] Order #{} - Notifying {} - {}", event.getOrderId(), event.getCustomerName(), message);

        if (!emailEnabled) {
            log.info("[NotificationService] (email sending disabled — set notification.email-enabled=true and configure spring.mail.* to actually send)");
            return;
        }

        try {
            // In a full build you'd look up the customer's email from user-service via Feign;
            // wire that in here once you need real delivery instead of console notifications.
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setSubject("Order #" + event.getOrderId() + " update");
            mail.setText("Hi " + event.getCustomerName() + ",\n\n" + message + "\n\nItem: " + event.getItem());
            mailSender.send(mail);
            log.info("[NotificationService] Order #{} - Email sent", event.getOrderId());
        } catch (Exception ex) {
            log.error("[NotificationService] Order #{} - Failed to send email: {}", event.getOrderId(), ex.getMessage());
        }
    }
}
