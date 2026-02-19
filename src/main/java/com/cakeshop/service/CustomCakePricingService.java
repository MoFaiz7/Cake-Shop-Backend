package com.cakeshop.service;

import com.cakeshop.dto.request.CustomCakeConfigRequest;
import com.cakeshop.dto.response.CustomCakePriceBreakdown;

import java.math.BigDecimal;
import java.util.Set;

/**
 * Service for calculating custom cake pricing.
 */
public interface CustomCakePricingService {

    /**
     * Calculate the base price based on shape, size, layers, flavor, and frosting.
     */
    BigDecimal calculateBasePrice(CustomCakeConfigRequest config);

    /**
     * Calculate the total price for all selected add-ons.
     */
    BigDecimal calculateAddonsTotal(Set<Long> addonIds);

    /**
     * Calculate the complete total price including all options and add-ons.
     */
    BigDecimal calculateTotalPrice(CustomCakeConfigRequest config);

    /**
     * Get detailed price breakdown for UI display.
     */
    CustomCakePriceBreakdown getPriceBreakdown(CustomCakeConfigRequest config);
}
