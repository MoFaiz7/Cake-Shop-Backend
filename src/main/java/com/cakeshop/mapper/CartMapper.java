package com.cakeshop.mapper;

import com.cakeshop.dto.response.CartItemResponse;
import com.cakeshop.dto.response.CartResponse;
import com.cakeshop.dto.response.CustomCakeConfigResponse;
import com.cakeshop.entity.CartItem;
import com.cakeshop.entity.CustomCakeConfig;
import com.cakeshop.entity.ShoppingCart;
import com.cakeshop.enums.CartItemType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.util.List;

/**
 * MapStruct mapper for ShoppingCart and CartItem entities.
 * Handles both regular catalog cakes and custom cake configurations.
 */
@Mapper(componentModel = "spring", uses = { AddonMapper.class, CustomCakeConfigMapper.class })
public interface CartMapper {

    @Mapping(target = "subtotal", expression = "java(calculateSubtotal(cart.getItems()))")
    @Mapping(target = "itemCount", expression = "java(cart.getItems() != null ? cart.getItems().size() : 0)")
    CartResponse toResponse(ShoppingCart cart);

    /**
     * Map CartItem to CartItemResponse.
     * Uses default method for conditional mapping based on item type.
     */
    default CartItemResponse toItemResponse(CartItem item) {
        if (item == null) {
            return null;
        }

        CartItemResponse.CartItemResponseBuilder builder = CartItemResponse.builder()
                .id(item.getId())
                .itemType(item.getItemType())
                .quantity(item.getQuantity())
                .eggless(item.isEggless())
                .itemTotal(item.getItemTotal());

        if (item.getItemType() == CartItemType.CUSTOM && item.getCustomCakeConfig() != null) {
            // Map custom cake item
            CustomCakeConfig config = item.getCustomCakeConfig();
            builder.customCakeConfig(mapCustomCakeConfig(config))
                    .addonsTotal(config.getAddonsTotal());
        } else {
            // Map regular cake item
            if (item.getCake() != null) {
                builder.cakeId(item.getCake().getId())
                        .cakeName(item.getCake().getName())
                        .cakeImageUrl(item.getCake().getImageUrl());
            }
            if (item.getVariant() != null) {
                builder.variantId(item.getVariant().getId())
                        .variantSize(item.getVariant().getSize())
                        .variantPrice(item.getVariant().getPrice());
            }
            builder.selectedAddons(mapAddons(item.getSelectedAddons()))
                    .addonsTotal(calculateAddonsTotal(item));
        }

        return builder.build();
    }

    /**
     * Map CustomCakeConfig to response DTO.
     */
    default CustomCakeConfigResponse mapCustomCakeConfig(CustomCakeConfig config) {
        if (config == null) {
            return null;
        }
        return CustomCakeConfigResponse.builder()
                .id(config.getId())
                .shape(config.getShape())
                .shapeDescription(config.getShapeDescription())
                .size(config.getSize())
                .layers(config.getLayers())
                .flavorId(config.getFlavor() != null ? config.getFlavor().getId() : null)
                .flavorName(config.getFlavor() != null ? config.getFlavor().getName() : null)
                .fillingFlavorId(config.getFillingFlavor() != null ? config.getFillingFlavor().getId() : null)
                .fillingFlavorName(config.getFillingFlavor() != null ? config.getFillingFlavor().getName() : null)
                .frostingType(config.getFrostingType())
                .frostingColor(config.getFrostingColor())
                .customMessage(config.getCustomMessage())
                .messageColor(config.getMessageColor())
                .referencePhotoUrl(config.getReferencePhotoUrl())
                .specialInstructions(config.getSpecialInstructions())
                .eggless(config.isEggless())
                .vegan(config.isVegan())
                .glutenFree(config.isGlutenFree())
                .sugarFree(config.isSugarFree())
                .addons(mapAddons(config.getAddons()))
                .basePrice(config.getBasePrice())
                .addonsTotal(config.getAddonsTotal())
                .totalPrice(config.calculateTotal())
                .createdAt(config.getCreatedAt())
                .build();
    }

    /**
     * Helper method to map addons set.
     */
    java.util.Set<com.cakeshop.dto.response.AddonResponse> mapAddons(java.util.Set<com.cakeshop.entity.Addon> addons);

    default BigDecimal calculateSubtotal(List<CartItem> items) {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return items.stream()
                .map(CartItem::getItemTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    default BigDecimal calculateAddonsTotal(CartItem item) {
        if (item.getSelectedAddons() == null || item.getSelectedAddons().isEmpty()) {
            return BigDecimal.ZERO;
        }
        return item.getSelectedAddons().stream()
                .map(addon -> addon.getPrice())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
