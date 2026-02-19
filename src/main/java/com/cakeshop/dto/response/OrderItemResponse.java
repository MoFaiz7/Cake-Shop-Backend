package com.cakeshop.dto.response;

import com.cakeshop.enums.CartItemType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Set;

/**
 * Response DTO for order items.
 * Supports both regular catalog cakes and custom cake configurations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemResponse {

    private Long id;

    // Discriminator: REGULAR or CUSTOM
    private CartItemType itemType;

    // ===== For REGULAR cakes =====
    private Long cakeId;
    private String cakeName;
    private String cakeSku;
    private String cakeImageUrl;
    private String variantSize;
    private BigDecimal variantPrice;

    // ===== For CUSTOM cakes =====
    private String customCakeShape;
    private String customCakeSize;
    private Integer customCakeLayers;
    private String customCakeFlavor;
    private String customCakeFillingFlavor;
    private String customCakeFrostingType;
    private String customCakeFrostingColor;
    private String customCakeMessage;
    private String customCakeReferencePhotoUrl;
    private String customCakeSpecialInstructions;
    private boolean customCakeVegan;
    private boolean customCakeGlutenFree;
    private boolean customCakeSugarFree;

    // ===== Common fields =====
    private Integer quantity;
    private boolean eggless;
    private Set<AddonResponse> addons;
    private BigDecimal addonsTotal;
    private BigDecimal itemTotal;

    /**
     * Get display name for this order item.
     */
    public String getDisplayName() {
        if (itemType == CartItemType.CUSTOM) {
            return String.format("Custom %s %s Cake - %s",
                    customCakeShape != null ? customCakeShape.toLowerCase() : "",
                    customCakeFlavor != null ? customCakeFlavor : "",
                    customCakeSize != null ? customCakeSize : "");
        }
        return cakeName != null ? cakeName : "Unknown Cake";
    }
}
