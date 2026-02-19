package com.cakeshop.enums;

/**
 * Discriminator for cart and order items.
 * Allows mixing regular catalog cakes with custom-designed cakes.
 */
public enum CartItemType {
    REGULAR, // Standard catalog cake with predefined options
    CUSTOM // Custom cake configuration designed by customer
}
