package com.cakeshop.dto.response;

import com.cakeshop.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private String orderNumber;
    private OrderStatus status;

    // Delivery details
    private String deliveryAddress;
    private String deliveryCity;
    private String deliveryState;
    private String deliveryPincode;
    private String deliveryPhone;
    private String recipientName;

    // Items
    private List<OrderItemResponse> items;

    // Pricing
    private BigDecimal subtotal;
    private BigDecimal deliveryCharge;
    private BigDecimal discount;
    private BigDecimal totalAmount;

    private String specialInstructions;

    // Related entities
    private PaymentResponse payment;
    private ShipmentResponse shipment;

    private LocalDateTime createdAt;
}
