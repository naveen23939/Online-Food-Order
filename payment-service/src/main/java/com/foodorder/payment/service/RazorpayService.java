package com.foodorder.payment.service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Thin wrapper around the Razorpay Java SDK: create an Order (server-side,
 * before showing the checkout modal) and verify the payment signature
 * (server-side, after checkout success) using HMAC-SHA256, exactly as
 * Razorpay's docs require — never trust the client-reported "success"
 * without verifying the signature yourself.
 */
@Service
public class RazorpayService {

    @Value("${razorpay.key-id}")
    private String keyId;

    @Value("${razorpay.key-secret}")
    private String keySecret;

    @Value("${razorpay.currency}")
    private String currency;

    /** Creates a Razorpay Order (amount is in the smallest currency unit — paise for INR). */
    public Order createOrder(Long internalOrderId, BigDecimal amount) throws Exception {
        RazorpayClient client = new RazorpayClient(keyId, keySecret);

        Map<String, Object> orderRequest = new HashMap<>();
        orderRequest.put("amount", amount.multiply(BigDecimal.valueOf(100)).intValue()); // rupees -> paise
        orderRequest.put("currency", currency);
        orderRequest.put("receipt", "order_rcpt_" + internalOrderId);

        return client.orders.create(new org.json.JSONObject(orderRequest));
    }

    public String getKeyId() {
        return keyId;
    }

    /**
     * Razorpay's documented verification formula:
     * expected = HMAC_SHA256(razorpayOrderId + "|" + razorpayPaymentId, keySecret)
     * The payment is genuine only if this matches the signature Razorpay sent back.
     */
    public boolean verifySignature(String razorpayOrderId, String razorpayPaymentId, String razorpaySignature) {
        try {
            String payload = razorpayOrderId + "|" + razorpayPaymentId;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(keySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));

            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }

            return hex.toString().equals(razorpaySignature);
        } catch (Exception e) {
            return false;
        }
    }
}
