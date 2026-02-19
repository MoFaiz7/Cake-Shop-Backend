package com.cakeshop.dto.response;

import com.cakeshop.enums.CakeShape;
import com.cakeshop.enums.FrostingType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * Response DTO for custom cake configuration.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomCakeConfigResponse {

    private Long id;

    private CakeShape shape;
    private String shapeDescription;
    private String size;
    private Integer layers;

    // Flavor details
    private Long flavorId;
    private String flavorName;
    private Long fillingFlavorId;
    private String fillingFlavorName;

    // Frosting
    private FrostingType frostingType;
    private String frostingColor;

    // Message
    private String customMessage;
    private String messageColor;

    private String referencePhotoUrl;
    private String specialInstructions;

    // Dietary options
    private boolean eggless;
    private boolean vegan;
    private boolean glutenFree;
    private boolean sugarFree;

    // Add-ons
    private Set<AddonResponse> addons;

    // Pricing
    private BigDecimal basePrice;
    private BigDecimal addonsTotal;
    private BigDecimal totalPrice;

    private LocalDateTime createdAt;

    /**
     * Get a display-friendly name for this custom cake.
     */
    public String getDisplayName() {
        return String.format("Custom %s %s Cake - %s",
                shape != null ? shape.name().toLowerCase() : "",
                flavorName != null ? flavorName : "",
                size != null ? size : "");
    }
}
