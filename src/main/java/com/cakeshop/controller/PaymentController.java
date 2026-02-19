package com.cakeshop.controller;

import com.cakeshop.dto.request.RazorpayVerificationRequest;
import com.cakeshop.dto.response.PaymentResponse;
import com.cakeshop.dto.response.RazorpayOrderResponse;
import com.cakeshop.enums.PaymentStatus;
import com.cakeshop.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Payment management")
@SecurityRequirement(name = "bearerAuth")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/initiate/{orderId}")
    @Operation(summary = "Initiate payment for an order")
    public ResponseEntity<PaymentResponse> initiatePayment(
            @PathVariable Long orderId,
            @RequestParam String paymentMethod) {
        return ResponseEntity.ok(paymentService.initiatePayment(orderId, paymentMethod));
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get payment by order ID")
    public ResponseEntity<PaymentResponse> getByOrderId(@PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.getByOrderId(orderId));
    }

    @PostMapping("/{paymentId}/confirm")
    @Operation(summary = "Confirm payment")
    public ResponseEntity<PaymentResponse> confirmPayment(
            @PathVariable Long paymentId,
            @RequestParam String transactionId) {
        return ResponseEntity.ok(paymentService.confirmPayment(paymentId, transactionId));
    }

    @PutMapping("/{paymentId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update payment status (Admin only)")
    public ResponseEntity<PaymentResponse> updateStatus(
            @PathVariable Long paymentId,
            @RequestParam PaymentStatus status,
            @RequestParam(required = false) String transactionId) {
        return ResponseEntity.ok(paymentService.updateStatus(paymentId, status, transactionId));
    }

    // ==================== RAZORPAY ENDPOINTS ====================

    @PostMapping("/razorpay/create-order/{orderId}")
    @Operation(summary = "Create Razorpay order for payment")
    public ResponseEntity<RazorpayOrderResponse> createRazorpayOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.createRazorpayOrder(orderId));
    }

    @PostMapping("/razorpay/verify")
    @Operation(summary = "Verify Razorpay payment after checkout")
    public ResponseEntity<PaymentResponse> verifyRazorpayPayment(
            @Valid @RequestBody RazorpayVerificationRequest request) {
        return ResponseEntity.ok(paymentService.verifyRazorpayPayment(request));
    }
}
