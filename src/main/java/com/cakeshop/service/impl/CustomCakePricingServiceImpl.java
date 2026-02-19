package com.cakeshop.service.impl;

import com.cakeshop.dto.request.CustomCakeConfigRequest;
import com.cakeshop.dto.response.CustomCakePriceBreakdown;
import com.cakeshop.dto.response.CustomCakePriceBreakdown.PriceLineItem;
import com.cakeshop.entity.Addon;
import com.cakeshop.enums.CakeShape;
import com.cakeshop.enums.FrostingType;
import com.cakeshop.repository.AddonRepository;
import com.cakeshop.service.CustomCakePricingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * Implementation of custom cake pricing calculations.
 * 
 * Pricing structure:
 * - Base price varies by size
 * - Shape surcharges for complex shapes
 * - Per-layer pricing
 * - Frosting type pricing (Fondant is premium)
 * - Optional: custom message, photo printing
 * - Dietary options may have surcharges
 */
@Service
@RequiredArgsConstructor
public class CustomCakePricingServiceImpl implements CustomCakePricingService {

    private final AddonRepository addonRepository;

    // Base prices by size
    private static final Map<String, BigDecimal> SIZE_BASE_PRICES = Map.of(
            "500g", new BigDecimal("399"),
            "1kg", new BigDecimal("699"),
            "1.5kg", new BigDecimal("999"),
            "2kg", new BigDecimal("1299"),
            "3kg", new BigDecimal("1899"));

    // Shape surcharges
    private static final Map<CakeShape, BigDecimal> SHAPE_SURCHARGES = Map.of(
            CakeShape.ROUND, BigDecimal.ZERO,
            CakeShape.SQUARE, new BigDecimal("50"),
            CakeShape.HEART, new BigDecimal("100"),
            CakeShape.RECTANGLE, new BigDecimal("50"),
            CakeShape.OVAL, new BigDecimal("75"),
            CakeShape.HEXAGON, new BigDecimal("150"),
            CakeShape.NUMBER, new BigDecimal("200"),
            CakeShape.LETTER, new BigDecimal("200"),
            CakeShape.TIER, new BigDecimal("500"),
            CakeShape.CUSTOM, new BigDecimal("300"));

    // Frosting type prices
    private static final Map<FrostingType, BigDecimal> FROSTING_PRICES = Map.of(
            FrostingType.BUTTERCREAM, BigDecimal.ZERO,
            FrostingType.FONDANT, new BigDecimal("250"),
            FrostingType.WHIPPED_CREAM, BigDecimal.ZERO,
            FrostingType.CREAM_CHEESE, new BigDecimal("50"),
            FrostingType.GANACHE, new BigDecimal("100"),
            FrostingType.ROYAL_ICING, new BigDecimal("75"),
            FrostingType.MIRROR_GLAZE, new BigDecimal("200"),
            FrostingType.NAKED, BigDecimal.ZERO,
            FrostingType.NONE, BigDecimal.ZERO);

    // Per-layer price (for layers beyond the first)
    private static final BigDecimal PER_LAYER_PRICE = new BigDecimal("150");

    // Custom message price
    private static final BigDecimal MESSAGE_PRICE = new BigDecimal("50");

    // Photo printing price
    private static final BigDecimal PHOTO_PRICE = new BigDecimal("150");

    // Dietary surcharges
    private static final BigDecimal VEGAN_SURCHARGE = new BigDecimal("100");
    private static final BigDecimal GLUTEN_FREE_SURCHARGE = new BigDecimal("75");
    private static final BigDecimal SUGAR_FREE_SURCHARGE = new BigDecimal("50");

    @Override
    public BigDecimal calculateBasePrice(CustomCakeConfigRequest config) {
        BigDecimal basePrice = BigDecimal.ZERO;

        // Size base price
        basePrice = basePrice.add(SIZE_BASE_PRICES.getOrDefault(config.getSize(), new BigDecimal("699")));

        // Shape surcharge
        basePrice = basePrice.add(SHAPE_SURCHARGES.getOrDefault(config.getShape(), BigDecimal.ZERO));

        // Layer pricing (first layer is included)
        int extraLayers = Math.max(0, config.getLayers() - 1);
        basePrice = basePrice.add(PER_LAYER_PRICE.multiply(BigDecimal.valueOf(extraLayers)));

        // Frosting price
        basePrice = basePrice.add(FROSTING_PRICES.getOrDefault(config.getFrostingType(), BigDecimal.ZERO));

        // Custom message
        if (config.getCustomMessage() != null && !config.getCustomMessage().isBlank()) {
            basePrice = basePrice.add(MESSAGE_PRICE);
        }

        // Photo printing
        if (config.getReferencePhotoUrl() != null && !config.getReferencePhotoUrl().isBlank()) {
            basePrice = basePrice.add(PHOTO_PRICE);
        }

        // Dietary surcharges
        if (config.isVegan()) {
            basePrice = basePrice.add(VEGAN_SURCHARGE);
        }
        if (config.isGlutenFree()) {
            basePrice = basePrice.add(GLUTEN_FREE_SURCHARGE);
        }
        if (config.isSugarFree()) {
            basePrice = basePrice.add(SUGAR_FREE_SURCHARGE);
        }

        return basePrice;
    }

    @Override
    public BigDecimal calculateAddonsTotal(Set<Long> addonIds) {
        if (addonIds == null || addonIds.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return addonRepository.findAllById(addonIds).stream()
                .map(Addon::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal calculateTotalPrice(CustomCakeConfigRequest config) {
        BigDecimal basePrice = calculateBasePrice(config);
        BigDecimal addonsTotal = calculateAddonsTotal(config.getAddonIds());
        return basePrice.add(addonsTotal);
    }

    @Override
    public CustomCakePriceBreakdown getPriceBreakdown(CustomCakeConfigRequest config) {
        List<PriceLineItem> lineItems = new ArrayList<>();

        // Size base price
        BigDecimal sizePrice = SIZE_BASE_PRICES.getOrDefault(config.getSize(), new BigDecimal("699"));
        lineItems.add(PriceLineItem.builder()
                .description("Base price (" + config.getSize() + ")")
                .amount(sizePrice)
                .isAddon(false)
                .build());

        // Shape surcharge
        BigDecimal shapePrice = SHAPE_SURCHARGES.getOrDefault(config.getShape(), BigDecimal.ZERO);
        if (shapePrice.compareTo(BigDecimal.ZERO) > 0) {
            lineItems.add(PriceLineItem.builder()
                    .description(config.getShape().name() + " shape")
                    .amount(shapePrice)
                    .isAddon(false)
                    .build());
        }

        // Layer pricing
        int extraLayers = Math.max(0, config.getLayers() - 1);
        BigDecimal layerPrice = PER_LAYER_PRICE.multiply(BigDecimal.valueOf(extraLayers));
        if (layerPrice.compareTo(BigDecimal.ZERO) > 0) {
            lineItems.add(PriceLineItem.builder()
                    .description("Extra layers (" + extraLayers + ")")
                    .amount(layerPrice)
                    .isAddon(false)
                    .build());
        }

        // Frosting price
        BigDecimal frostingPrice = FROSTING_PRICES.getOrDefault(config.getFrostingType(), BigDecimal.ZERO);
        if (frostingPrice.compareTo(BigDecimal.ZERO) > 0) {
            lineItems.add(PriceLineItem.builder()
                    .description(config.getFrostingType().name() + " frosting")
                    .amount(frostingPrice)
                    .isAddon(false)
                    .build());
        }

        // Custom message
        BigDecimal messagePrice = BigDecimal.ZERO;
        if (config.getCustomMessage() != null && !config.getCustomMessage().isBlank()) {
            messagePrice = MESSAGE_PRICE;
            lineItems.add(PriceLineItem.builder()
                    .description("Custom message")
                    .amount(messagePrice)
                    .isAddon(false)
                    .build());
        }

        // Photo printing
        BigDecimal photoPrice = BigDecimal.ZERO;
        if (config.getReferencePhotoUrl() != null && !config.getReferencePhotoUrl().isBlank()) {
            photoPrice = PHOTO_PRICE;
            lineItems.add(PriceLineItem.builder()
                    .description("Photo printing")
                    .amount(photoPrice)
                    .isAddon(false)
                    .build());
        }

        // Dietary surcharges
        BigDecimal dietaryPrice = BigDecimal.ZERO;
        if (config.isVegan()) {
            dietaryPrice = dietaryPrice.add(VEGAN_SURCHARGE);
            lineItems.add(PriceLineItem.builder()
                    .description("Vegan option")
                    .amount(VEGAN_SURCHARGE)
                    .isAddon(false)
                    .build());
        }
        if (config.isGlutenFree()) {
            dietaryPrice = dietaryPrice.add(GLUTEN_FREE_SURCHARGE);
            lineItems.add(PriceLineItem.builder()
                    .description("Gluten-free option")
                    .amount(GLUTEN_FREE_SURCHARGE)
                    .isAddon(false)
                    .build());
        }
        if (config.isSugarFree()) {
            dietaryPrice = dietaryPrice.add(SUGAR_FREE_SURCHARGE);
            lineItems.add(PriceLineItem.builder()
                    .description("Sugar-free option")
                    .amount(SUGAR_FREE_SURCHARGE)
                    .isAddon(false)
                    .build());
        }

        // Add-ons
        BigDecimal addonsTotal = BigDecimal.ZERO;
        if (config.getAddonIds() != null && !config.getAddonIds().isEmpty()) {
            List<Addon> addons = addonRepository.findAllById(config.getAddonIds());
            for (Addon addon : addons) {
                addonsTotal = addonsTotal.add(addon.getPrice());
                lineItems.add(PriceLineItem.builder()
                        .description(addon.getName())
                        .amount(addon.getPrice())
                        .isAddon(true)
                        .build());
            }
        }

        BigDecimal subtotal = sizePrice.add(shapePrice).add(layerPrice).add(frostingPrice)
                .add(messagePrice).add(photoPrice).add(dietaryPrice);
        BigDecimal totalPrice = subtotal.add(addonsTotal);

        return CustomCakePriceBreakdown.builder()
                .basePrice(sizePrice)
                .layerPrice(layerPrice)
                .flavorPrice(BigDecimal.ZERO) // Could be added for premium flavors
                .fillingPrice(BigDecimal.ZERO) // Could be added for premium fillings
                .frostingPrice(frostingPrice)
                .messagePrice(messagePrice)
                .photoPrice(photoPrice)
                .dietaryPrice(dietaryPrice)
                .addonsTotal(addonsTotal)
                .subtotal(subtotal)
                .totalPrice(totalPrice)
                .lineItems(lineItems)
                .build();
    }
}
