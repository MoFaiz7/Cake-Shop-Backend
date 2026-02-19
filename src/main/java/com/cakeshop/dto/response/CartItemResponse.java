package com.cakeshop.dto.response;

import com.cakeshop.enums.CartItemType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Set;

/**
 * Response DTO for cart items.
 * Supports both regular catalog cakes and custom cake configurations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItemResponse {

    private Long id;

    // Discriminator: REGULAR or CUSTOM
    private CartItemType itemType;

    // ===== For REGULAR cakes =====
    private Long cakeId;
    private String cakeName;
    private String cakeImageUrl;
    private Long variantId;
    private String variantSize;
    private BigDecimal variantPrice;

    // ===== For CUSTOM cakes =====
    private CustomCakeConfigResponse customCakeConfig;

    // ===== Common fields =====
    private Integer quantity;
    private boolean eggless;
    private Set<AddonResponse> selectedAddons;
    private BigDecimal addonsTotal;
    private BigDecimal itemTotal;

    /**
     * Get display name for this cart item.
     */
    public String getDisplayName() {
        if (itemType == CartItemType.CUSTOM && customCakeConfig != null) {
            return customCakeConfig.getDisplayName();
        }
        return cakeName != null ? cakeName : "Unknown Cake";
    }
}
