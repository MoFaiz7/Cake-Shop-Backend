package com.cakeshop.service.payment;

import com.razorpay.Order;
import com.razorpay.Payment;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Razorpay implementation of PaymentGateway.
 * Handles order creation, payment verification, and payment details retrieval.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RazorpayGateway implements PaymentGateway {

    private final RazorpayClient razorpayClient;

    @Override
    public GatewayOrderResponse createOrder(BigDecimal amount, String currency, String receiptId) {
        try {
            JSONObject orderRequest = new JSONObject();
            // Razorpay expects amount in paise (smallest currency unit)
            orderRequest.put("amount", amount.multiply(BigDecimal.valueOf(100)).intValue());
            orderRequest.put("currency", currency);
            orderRequest.put("receipt", receiptId);
            orderRequest.put("payment_capture", 1); // Auto-capture payment

            Order order = razorpayClient.orders.create(orderRequest);

            log.info("Razorpay order created: {} for receipt: {}", order.get("id"), receiptId);

            return GatewayOrderResponse.builder()
                    .orderId(order.get("id"))
                    .amount(amount)
                    .currency(currency)
                    .status(order.get("status"))
                    .receiptId(receiptId)
                    .build();
        } catch (RazorpayException e) {
            log.error("Failed to create Razorpay order: {}", e.getMessage());
            throw new RuntimeException("Failed to create payment order: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean verifyPaymentSignature(String orderId, String paymentId, String signature) {
        return verifyPayment(orderId, paymentId, signature, System.getenv("RAZORPAY_KEY_SECRET"));
    }

    @Override
    public GatewayPaymentDetails fetchPaymentDetails(String paymentId) {
        try {
            Payment payment = razorpayClient.payments.fetch(paymentId);

            return GatewayPaymentDetails.builder()
                    .paymentId(payment.get("id"))
                    .orderId(payment.get("order_id"))
                    .amount(new BigDecimal(payment.get("amount").toString()).divide(BigDecimal.valueOf(100)))
                    .currency(payment.get("currency"))
                    .status(payment.get("status"))
                    .method(payment.get("method"))
                    .email(payment.has("email") ? payment.get("email") : null)
                    .contact(payment.has("contact") ? payment.get("contact") : null)
                    .build();
        } catch (RazorpayException e) {
            log.error("Failed to fetch payment details: {}", e.getMessage());
            throw new RuntimeException("Failed to fetch payment details: " + e.getMessage(), e);
        }
    }

    /**
     * Verify payment using Razorpay's utility method
     */
    public boolean verifyPayment(String orderId, String paymentId, String signature, String keySecret) {
        try {
            JSONObject attributes = new JSONObject();
            attributes.put("razorpay_order_id", orderId);
            attributes.put("razorpay_payment_id", paymentId);
            attributes.put("razorpay_signature", signature);

            return Utils.verifyPaymentSignature(attributes, keySecret);
        } catch (RazorpayException e) {
            log.error("Signature verification failed: {}", e.getMessage());
            return false;
        }
    }
}
