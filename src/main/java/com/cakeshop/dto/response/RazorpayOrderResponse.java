package com.cakeshop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Response containing Razorpay order details for frontend checkout
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RazorpayOrderResponse {

    private Long paymentId; // Internal payment ID
    private String razorpayOrderId; // Razorpay order ID for checkout
    private BigDecimal amount; // Amount in INR
    private String currency;
    private String keyId; // Razorpay Key ID for frontend
    private String orderNumber; // Our order reference
    private String customerName;
    private String customerEmail;
    private String customerPhone;
}
