package com.cakeshop.entity;

import com.cakeshop.enums.CartItemType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "cart_items")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private ShoppingCart cart;

    // Discriminator: REGULAR or CUSTOM
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private CartItemType itemType = CartItemType.REGULAR;

    // ===== For REGULAR cakes (nullable for CUSTOM) =====
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cake_id")
    private Cake cake;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id")
    private CakeVariant variant;

    // ===== For CUSTOM cakes =====
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "custom_cake_config_id")
    private CustomCakeConfig customCakeConfig;

    // ===== Common fields =====
    @Column(nullable = false)
    private Integer quantity;

    // Eggless option
    @Builder.Default
    private boolean eggless = false;

    // Selected add-ons (for REGULAR cakes)
    @ManyToMany
    @JoinTable(name = "cart_item_addons", joinColumns = @JoinColumn(name = "cart_item_id"), inverseJoinColumns = @JoinColumn(name = "addon_id"))
    @Builder.Default
    private Set<Addon> selectedAddons = new HashSet<>();

    /**
     * Calculate total price for this cart item.
     * Handles both regular and custom cakes.
     */
    public BigDecimal getItemTotal() {
        if (itemType == CartItemType.CUSTOM && customCakeConfig != null) {
            // Custom cake: use config's calculated total
            return customCakeConfig.calculateTotal().multiply(BigDecimal.valueOf(quantity));
        }

        // Regular cake: variant price + addons
        if (variant == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal cakePrice = variant.getPrice();
        BigDecimal addonsTotal = selectedAddons.stream()
                .map(Addon::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return cakePrice.add(addonsTotal).multiply(BigDecimal.valueOf(quantity));
    }

    /**
     * Get display name for this cart item.
     */
    public String getDisplayName() {
        if (itemType == CartItemType.CUSTOM && customCakeConfig != null) {
            return customCakeConfig.getDisplayName();
        }
        return cake != null ? cake.getName() : "Unknown Cake";
    }

    /**
     * Check if this is a custom cake item.
     */
    public boolean isCustomCake() {
        return itemType == CartItemType.CUSTOM;
    }
}
