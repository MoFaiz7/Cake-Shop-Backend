package com.cakeshop.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {

    // Delivery address
    @NotBlank(message = "Delivery address is required")
    private String deliveryAddress;

    @NotBlank(message = "City is required")
    private String deliveryCity;

    @NotBlank(message = "State is required")
    private String deliveryState;

    @NotBlank(message = "Pincode is required")
    private String deliveryPincode;

    @NotBlank(message = "Phone is required")
    private String deliveryPhone;

    @NotBlank(message = "Recipient name is required")
    private String recipientName;

    // Special instructions
    private String specialInstructions;

    // Payment method
    private String paymentMethod;
}
