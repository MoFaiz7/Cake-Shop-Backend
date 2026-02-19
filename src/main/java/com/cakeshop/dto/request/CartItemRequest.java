package com.cakeshop.dto.request;

import com.cakeshop.enums.CartItemType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * Request DTO for adding items to cart.
 * Supports both regular catalog cakes and custom cake configurations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItemRequest {

    // Discriminator: REGULAR or CUSTOM
    @Builder.Default
    private CartItemType itemType = CartItemType.REGULAR;

    // ===== For REGULAR cakes (required when itemType = REGULAR) =====
    private Long cakeId;
    private Long variantId;

    // ===== For CUSTOM cakes (required when itemType = CUSTOM) =====
    @Valid
    private CustomCakeConfigRequest customCakeConfig;

    // ===== Common fields =====
    @Builder.Default
    @Min(value = 1, message = "Quantity must be at least 1")
    private int quantity = 1;

    // Eggless option (for regular cakes; custom cakes use their own config)
    private boolean eggless;

    // Selected add-on IDs (for regular cakes; custom cakes use their own config)
    private Set<Long> addonIds;
}
