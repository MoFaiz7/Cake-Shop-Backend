package com.cakeshop.service.impl;

import com.cakeshop.dto.request.RazorpayVerificationRequest;
import com.cakeshop.dto.response.PaymentResponse;
import com.cakeshop.dto.response.RazorpayOrderResponse;
import com.cakeshop.entity.Order;
import com.cakeshop.entity.Payment;
import com.cakeshop.enums.OrderStatus;
import com.cakeshop.enums.PaymentStatus;
import com.cakeshop.exception.BadRequestException;
import com.cakeshop.exception.ResourceNotFoundException;
import com.cakeshop.mapper.PaymentMapper;
import com.cakeshop.repository.OrderRepository;
import com.cakeshop.repository.PaymentRepository;
import com.cakeshop.service.PaymentService;
import com.cakeshop.service.payment.GatewayOrderResponse;
import com.cakeshop.service.payment.RazorpayGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final PaymentMapper paymentMapper;
    private final RazorpayGateway razorpayGateway;

    @Value("${razorpay.key-id}")
    private String razorpayKeyId;

    @Value("${razorpay.key-secret}")
    private String razorpayKeySecret;

    @Override
    public PaymentResponse initiatePayment(Long orderId, String paymentMethod) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseGet(() -> Payment.builder()
                        .order(order)
                        .amount(order.getTotalAmount())
                        .status(PaymentStatus.PENDING)
                        .build());

        payment.setPaymentMethod(paymentMethod);
        payment = paymentRepository.save(payment);
        return paymentMapper.toResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getByOrderId(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment for order", "orderId", orderId));
        return paymentMapper.toResponse(payment);
    }

    @Override
    public PaymentResponse updateStatus(Long paymentId, PaymentStatus status, String transactionId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", paymentId));

        payment.setStatus(status);
        if (transactionId != null) {
            payment.setTransactionId(transactionId);
        }
        if (status == PaymentStatus.COMPLETED) {
            payment.setPaidAt(LocalDateTime.now());
            payment.getOrder().setStatus(OrderStatus.CONFIRMED);
            orderRepository.save(payment.getOrder());
        }

        payment = paymentRepository.save(payment);
        return paymentMapper.toResponse(payment);
    }

    @Override
    public PaymentResponse confirmPayment(Long paymentId, String transactionId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", paymentId));

        if (payment.getStatus() == PaymentStatus.COMPLETED) {
            throw new BadRequestException("Payment already completed");
        }

        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setTransactionId(transactionId);
        payment.setPaidAt(LocalDateTime.now());

        Order order = payment.getOrder();
        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);

        payment = paymentRepository.save(payment);
        return paymentMapper.toResponse(payment);
    }

    // ==================== RAZORPAY METHODS ====================

    @Override
    public RazorpayOrderResponse createRazorpayOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        // Create or get existing payment record
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseGet(() -> Payment.builder()
                        .order(order)
                        .amount(order.getTotalAmount())
                        .status(PaymentStatus.PENDING)
                        .paymentMethod("RAZORPAY")
                        .build());

        // Create Razorpay order
        GatewayOrderResponse gatewayResponse = razorpayGateway.createOrder(
                order.getTotalAmount(),
                "INR",
                order.getOrderNumber());

        // Save gateway order ID to payment
        payment.setGatewayOrderId(gatewayResponse.getOrderId());
        payment.setPaymentMethod("RAZORPAY");
        payment = paymentRepository.save(payment);

        log.info("Razorpay order created: {} for order: {}", gatewayResponse.getOrderId(), order.getOrderNumber());

        return RazorpayOrderResponse.builder()
                .paymentId(payment.getId())
                .razorpayOrderId(gatewayResponse.getOrderId())
                .amount(order.getTotalAmount())
                .currency("INR")
                .keyId(razorpayKeyId)
                .orderNumber(order.getOrderNumber())
                .customerName(order.getUser().getFirstName() + " " + order.getUser().getLastName())
                .customerEmail(order.getUser().getEmail())
                .customerPhone(order.getUser().getPhone())
                .build();
    }

    @Override
    public PaymentResponse verifyRazorpayPayment(RazorpayVerificationRequest request) {
        // Find payment by gateway order ID
        Payment payment = paymentRepository.findByGatewayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "razorpayOrderId",
                        request.getRazorpayOrderId()));

        if (payment.getStatus() == PaymentStatus.COMPLETED) {
            throw new BadRequestException("Payment already completed");
        }

        // Verify signature
        boolean isValid = razorpayGateway.verifyPayment(
                request.getRazorpayOrderId(),
                request.getRazorpayPaymentId(),
                request.getRazorpaySignature(),
                razorpayKeySecret);

        if (!isValid) {
            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
            log.error("Payment verification failed for order: {}", request.getRazorpayOrderId());
            throw new BadRequestException("Payment verification failed. Invalid signature.");
        }

        // Payment verified successfully
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setGatewayPaymentId(request.getRazorpayPaymentId());
        payment.setTransactionId(request.getRazorpayPaymentId());
        payment.setPaidAt(LocalDateTime.now());

        // Update order status
        Order order = payment.getOrder();
        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);

        payment = paymentRepository.save(payment);
        log.info("Payment verified successfully for order: {}", order.getOrderNumber());

        return paymentMapper.toResponse(payment);
    }
}
