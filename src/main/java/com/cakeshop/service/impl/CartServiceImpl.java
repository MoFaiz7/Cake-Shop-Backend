package com.cakeshop.service.impl;

import com.cakeshop.dto.request.CartItemRequest;
import com.cakeshop.dto.request.CustomCakeConfigRequest;
import com.cakeshop.dto.response.CartResponse;
import com.cakeshop.entity.*;
import com.cakeshop.enums.CartItemType;
import com.cakeshop.exception.BadRequestException;
import com.cakeshop.exception.ResourceNotFoundException;
import com.cakeshop.mapper.CartMapper;
import com.cakeshop.repository.*;
import com.cakeshop.service.CartService;
import com.cakeshop.service.CustomCakePricingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final CakeRepository cakeRepository;
    private final CakeVariantRepository cakeVariantRepository;
    private final AddonRepository addonRepository;
    private final FlavorRepository flavorRepository;
    private final CartMapper cartMapper;
    private final CustomCakePricingService pricingService;

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCart(Long userId) {
        ShoppingCart cart = getOrCreateCart(userId);
        return cartMapper.toResponse(cart);
    }

    @Override
    public CartResponse addItem(Long userId, CartItemRequest request) {
        ShoppingCart cart = getOrCreateCart(userId);
        CartItem item;

        if (request.getItemType() == CartItemType.CUSTOM) {
            // Build custom cake cart item
            item = buildCustomCakeCartItem(cart, request);
        } else {
            // Default: build regular cake cart item
            item = buildRegularCakeCartItem(cart, request);
        }

        cart.addItem(item);
        cart = cartRepository.save(cart);
        return cartMapper.toResponse(cart);
    }

    /**
     * Build a cart item for a regular catalog cake.
     */
    private CartItem buildRegularCakeCartItem(ShoppingCart cart, CartItemRequest request) {
        if (request.getCakeId() == null) {
            throw new BadRequestException("Cake ID is required for regular cake items");
        }
        if (request.getVariantId() == null) {
            throw new BadRequestException("Variant ID is required for regular cake items");
        }

        Cake cake = cakeRepository.findById(request.getCakeId())
                .orElseThrow(() -> new ResourceNotFoundException("Cake", "id", request.getCakeId()));

        CakeVariant variant = cakeVariantRepository.findById(request.getVariantId())
                .orElseThrow(() -> new ResourceNotFoundException("CakeVariant", "id", request.getVariantId()));

        if (!variant.getCake().getId().equals(cake.getId())) {
            throw new BadRequestException("Variant does not belong to the specified cake");
        }

        CartItem item = CartItem.builder()
                .cart(cart)
                .itemType(CartItemType.REGULAR)
                .cake(cake)
                .variant(variant)
                .quantity(request.getQuantity())
                .eggless(request.isEggless())
                .build();

        // Add selected addons
        if (request.getAddonIds() != null && !request.getAddonIds().isEmpty()) {
            Set<Addon> addons = new HashSet<>();
            for (Long addonId : request.getAddonIds()) {
                Addon addon = addonRepository.findById(addonId)
                        .orElseThrow(() -> new ResourceNotFoundException("Addon", "id", addonId));
                addons.add(addon);
            }
            item.setSelectedAddons(addons);
        }

        return item;
    }

    /**
     * Build a cart item for a custom cake configuration.
     */
    private CartItem buildCustomCakeCartItem(ShoppingCart cart, CartItemRequest request) {
        CustomCakeConfigRequest configRequest = request.getCustomCakeConfig();
        if (configRequest == null) {
            throw new BadRequestException("Custom cake configuration is required for custom cake items");
        }

        // Resolve flavor
        Flavor flavor = flavorRepository.findById(configRequest.getFlavorId())
                .orElseThrow(() -> new ResourceNotFoundException("Flavor", "id", configRequest.getFlavorId()));

        // Resolve filling flavor if provided
        Flavor fillingFlavor = null;
        if (configRequest.getFillingFlavorId() != null) {
            fillingFlavor = flavorRepository.findById(configRequest.getFillingFlavorId())
                    .orElseThrow(
                            () -> new ResourceNotFoundException("Flavor", "id", configRequest.getFillingFlavorId()));
        }

        // Create custom cake config
        CustomCakeConfig config = CustomCakeConfig.builder()
                .shape(configRequest.getShape())
                .shapeDescription(configRequest.getShapeDescription())
                .size(configRequest.getSize())
                .layers(configRequest.getLayers())
                .flavor(flavor)
                .fillingFlavor(fillingFlavor)
                .frostingType(configRequest.getFrostingType())
                .frostingColor(configRequest.getFrostingColor())
                .customMessage(configRequest.getCustomMessage())
                .messageColor(configRequest.getMessageColor())
                .referencePhotoUrl(configRequest.getReferencePhotoUrl())
                .specialInstructions(configRequest.getSpecialInstructions())
                .eggless(configRequest.isEggless())
                .vegan(configRequest.isVegan())
                .glutenFree(configRequest.isGlutenFree())
                .sugarFree(configRequest.isSugarFree())
                .basePrice(pricingService.calculateBasePrice(configRequest))
                .build();

        // Add selected addons
        if (configRequest.getAddonIds() != null && !configRequest.getAddonIds().isEmpty()) {
            Set<Addon> addons = new HashSet<>(addonRepository.findAllById(configRequest.getAddonIds()));
            config.setAddons(addons);
        }

        return CartItem.builder()
                .cart(cart)
                .itemType(CartItemType.CUSTOM)
                .customCakeConfig(config)
                .quantity(request.getQuantity())
                .eggless(configRequest.isEggless())
                .build();
    }

    @Override
    public CartResponse updateItemQuantity(Long userId, Long itemId, int quantity) {
        ShoppingCart cart = getOrCreateCart(userId);

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", itemId));

        if (quantity <= 0) {
            cart.removeItem(item);
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(quantity);
        }

        cart = cartRepository.save(cart);
        return cartMapper.toResponse(cart);
    }

    @Override
    public CartResponse removeItem(Long userId, Long itemId) {
        ShoppingCart cart = getOrCreateCart(userId);

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", itemId));

        cart.removeItem(item);
        cartItemRepository.delete(item);
        cart = cartRepository.save(cart);
        return cartMapper.toResponse(cart);
    }

    @Override
    public void clearCart(Long userId) {
        ShoppingCart cart = getOrCreateCart(userId);
        cart.clearItems();
        cartRepository.save(cart);
    }

    private ShoppingCart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
                    ShoppingCart newCart = ShoppingCart.builder().user(user).build();
                    return cartRepository.save(newCart);
                });
    }
}
