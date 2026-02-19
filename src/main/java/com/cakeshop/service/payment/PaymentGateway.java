package com.cakeshop.service.payment;

import java.math.BigDecimal;

/**
 * Abstraction for payment gateway operations.
 * Allows switching between different payment providers (Razorpay, Stripe, etc.)
 */
public interface PaymentGateway {

    /**
     * Create a payment order with the gateway
     * 
     * @param amount    Payment amount
     * @param currency  Currency code (e.g., "INR")
     * @param receiptId Unique order reference
     * @return Gateway-specific order response
     */
    GatewayOrderResponse createOrder(BigDecimal amount, String currency, String receiptId);

    /**
     * Verify payment signature for security
     * 
     * @param orderId   Gateway order ID
     * @param paymentId Gateway payment ID
     * @param signature Signature from payment callback
     * @return true if signature is valid
     */
    boolean verifyPaymentSignature(String orderId, String paymentId, String signature);

    /**
     * Fetch payment details from gateway
     * 
     * @param paymentId Gateway payment ID
     * @return Payment details
     */
    GatewayPaymentDetails fetchPaymentDetails(String paymentId);
}
