package com.cakeshop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Detailed price breakdown for custom cake configuration.
 * Used to show customers how their selections affect the final price.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomCakePriceBreakdown {

    private BigDecimal basePrice; // Shape + size base
    private BigDecimal layerPrice; // Additional layers
    private BigDecimal flavorPrice; // Premium flavor surcharge
    private BigDecimal fillingPrice; // Filling flavor price
    private BigDecimal frostingPrice; // Frosting type price
    private BigDecimal messagePrice; // Custom message price
    private BigDecimal photoPrice; // Photo printing price
    private BigDecimal dietaryPrice; // Vegan/GF surcharges
    private BigDecimal addonsTotal; // Sum of selected add-ons
    private BigDecimal subtotal; // Before add-ons
    private BigDecimal totalPrice; // Final total

    private List<PriceLineItem> lineItems; // Detailed breakdown

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PriceLineItem {
        private String description;
        private BigDecimal amount;
        private boolean isAddon;
    }
}
