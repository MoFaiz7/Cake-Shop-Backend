package com.cakeshop.service;

import com.cakeshop.dto.request.RazorpayVerificationRequest;
import com.cakeshop.dto.response.PaymentResponse;
import com.cakeshop.dto.response.RazorpayOrderResponse;
import com.cakeshop.enums.PaymentStatus;

public interface PaymentService {

    PaymentResponse initiatePayment(Long orderId, String paymentMethod);

    PaymentResponse getByOrderId(Long orderId);

    PaymentResponse updateStatus(Long paymentId, PaymentStatus status, String transactionId);

    PaymentResponse confirmPayment(Long paymentId, String transactionId);

    // Razorpay specific methods
    RazorpayOrderResponse createRazorpayOrder(Long orderId);

    PaymentResponse verifyRazorpayPayment(RazorpayVerificationRequest request);
}
