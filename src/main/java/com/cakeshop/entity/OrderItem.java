package com.cakeshop.entity;

import com.cakeshop.enums.CartItemType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "order_items")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // Discriminator: REGULAR or CUSTOM
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private CartItemType itemType = CartItemType.REGULAR;

    // ===== Snapshot of REGULAR cake details =====
    private Long cakeId;
    private String cakeName;
    private String cakeSku;
    private String cakeImageUrl;

    // Variant details (for regular cakes)
    private Long variantId;
    private String variantSize;
    private BigDecimal variantPrice;

    // ===== Custom cake snapshot fields =====
    // Full configuration stored as JSON for historical accuracy
    @Column(columnDefinition = "TEXT")
    private String customCakeConfigJson;

    // Quick-access fields for custom cakes (avoid JSON parsing for common queries)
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

    // Dietary options for custom cakes
    @Builder.Default
    private boolean customCakeVegan = false;
    @Builder.Default
    private boolean customCakeGlutenFree = false;
    @Builder.Default
    private boolean customCakeSugarFree = false;

    // ===== Common fields =====
    private Integer quantity;

    @Builder.Default
    private boolean eggless = false;

    // Add-ons (for both types)
    @ManyToMany
    @JoinTable(name = "order_item_addons", joinColumns = @JoinColumn(name = "order_item_id"), inverseJoinColumns = @JoinColumn(name = "addon_id"))
    @Builder.Default
    private Set<Addon> addons = new HashSet<>();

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

    /**
     * Check if this is a custom cake item.
     */
    public boolean isCustomCake() {
        return itemType == CartItemType.CUSTOM;
    }
}
