package com.cakeshop.service.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Gateway order creation response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GatewayOrderResponse {
    private String orderId;
    private BigDecimal amount;
    private String currency;
    private String status;
    private String receiptId;
}
