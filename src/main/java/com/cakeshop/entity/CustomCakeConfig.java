package com.cakeshop.entity;

import com.cakeshop.enums.CakeShape;
import com.cakeshop.enums.FrostingType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Stores the configuration for a custom-designed cake.
 * This entity captures all customization options selected by the customer.
 */
@Entity
@Table(name = "custom_cake_configs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomCakeConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Shape selection
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CakeShape shape;

    // For custom/number/letter shapes
    private String shapeDescription;

    // Size: "500g", "1kg", "1.5kg", "2kg", "3kg"
    @Column(nullable = false)
    private String size;

    // Number of layers (1-5)
    @Column(nullable = false)
    @Builder.Default
    private Integer layers = 1;

    // Primary cake flavor
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flavor_id", nullable = false)
    private Flavor flavor;

    // Filling flavor (between layers)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "filling_flavor_id")
    private Flavor fillingFlavor;

    // Frosting type and color
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FrostingType frostingType;

    private String frostingColor; // Hex color code, e.g., "#FF5733"

    // Custom message on cake
    @Column(length = 100)
    private String customMessage;

    private String messageColor; // Hex color for message

    // Reference photo URL (uploaded by customer)
    private String referencePhotoUrl;

    // Special instructions
    @Column(length = 1000)
    private String specialInstructions;

    // Dietary options
    @Builder.Default
    private boolean eggless = false;

    @Builder.Default
    private boolean vegan = false;

    @Builder.Default
    private boolean glutenFree = false;

    @Builder.Default
    private boolean sugarFree = false;

    // Selected add-ons
    @ManyToMany
    @JoinTable(name = "custom_cake_addons", joinColumns = @JoinColumn(name = "custom_cake_config_id"), inverseJoinColumns = @JoinColumn(name = "addon_id"))
    @Builder.Default
    private Set<Addon> addons = new HashSet<>();

    // Calculated prices (set by pricing service)
    @Column(nullable = false)
    private BigDecimal basePrice;

    @Builder.Default
    private BigDecimal addonsTotal = BigDecimal.ZERO;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (basePrice == null) {
            basePrice = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Calculate total price including base price and add-ons.
     */
    public BigDecimal calculateTotal() {
        BigDecimal addonSum = addons.stream()
                .map(Addon::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.addonsTotal = addonSum;
        return basePrice.add(addonSum);
    }

    /**
     * Get a display name for the custom cake.
     */
    public String getDisplayName() {
        return String.format("Custom %s %s Cake - %s",
                shape.name().toLowerCase(),
                flavor != null ? flavor.getName() : "",
                size);
    }
}
