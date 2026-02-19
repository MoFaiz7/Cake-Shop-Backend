package com.cakeshop.controller;

import com.cakeshop.dto.request.CustomCakeConfigRequest;
import com.cakeshop.dto.response.CustomCakeOptionsResponse;
import com.cakeshop.dto.response.CustomCakePriceBreakdown;
import com.cakeshop.dto.response.AddonResponse;
import com.cakeshop.dto.response.FlavorResponse;
import com.cakeshop.enums.CakeShape;
import com.cakeshop.enums.FrostingType;
import com.cakeshop.mapper.AddonMapper;
import com.cakeshop.mapper.FlavorMapper;
import com.cakeshop.repository.AddonRepository;
import com.cakeshop.repository.FlavorRepository;
import com.cakeshop.service.CustomCakePricingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Controller for Custom Cake Builder functionality.
 * Provides endpoints for getting available options and previewing prices.
 */
@RestController
@RequestMapping("/api/custom-cakes")
@RequiredArgsConstructor
@Tag(name = "Custom Cakes", description = "Custom Cake Builder APIs")
public class CustomCakeController {

    private final CustomCakePricingService pricingService;
    private final FlavorRepository flavorRepository;
    private final AddonRepository addonRepository;
    private final FlavorMapper flavorMapper;
    private final AddonMapper addonMapper;

    /**
     * Get all available options for the custom cake builder.
     * Returns shapes, sizes, flavors, frosting types, and add-ons.
     */
    @GetMapping("/options")
    @Operation(summary = "Get Custom Cake Options", description = "Returns all available customization options for the cake builder")
    public ResponseEntity<CustomCakeOptionsResponse> getOptions() {
        // Get all active flavors
        List<FlavorResponse> flavors = flavorRepository.findAll().stream()
                .filter(f -> f.isActive())
                .map(flavorMapper::toResponse)
                .collect(Collectors.toList());

        // Get all active add-ons
        List<AddonResponse> addons = addonRepository.findAll().stream()
                .filter(a -> a.isActive())
                .map(addonMapper::toResponse)
                .collect(Collectors.toList());

        // Build pricing info map
        Map<String, Object> pricingInfo = new LinkedHashMap<>();
        pricingInfo.put("basePrices", Map.of(
                "500g", 399,
                "1kg", 699,
                "1.5kg", 999,
                "2kg", 1299,
                "3kg", 1899));
        pricingInfo.put("perLayerPrice", 150);
        pricingInfo.put("messagePrice", 50);
        pricingInfo.put("photoPrice", 150);
        pricingInfo.put("currency", "INR");

        CustomCakeOptionsResponse response = CustomCakeOptionsResponse.builder()
                .shapes(Arrays.asList(CakeShape.values()))
                .sizes(Arrays.asList("500g", "1kg", "1.5kg", "2kg", "3kg"))
                .layerOptions(Arrays.asList(1, 2, 3, 4, 5))
                .flavors(flavors)
                .frostingTypes(Arrays.asList(FrostingType.values()))
                .availableAddons(addons)
                .pricingInfo(pricingInfo)
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Preview the price for a custom cake configuration.
     * Returns a detailed breakdown of all costs.
     */
    @PostMapping("/preview-price")
    @Operation(summary = "Preview Custom Cake Price", description = "Calculate and return a detailed price breakdown for the custom cake configuration")
    public ResponseEntity<CustomCakePriceBreakdown> previewPrice(
            @Valid @RequestBody CustomCakeConfigRequest request) {
        CustomCakePriceBreakdown breakdown = pricingService.getPriceBreakdown(request);
        return ResponseEntity.ok(breakdown);
    }

    /**
     * Validate a custom cake configuration.
     * Returns validation result with any errors.
     */
    @PostMapping("/validate")
    @Operation(summary = "Validate Custom Cake Configuration", description = "Validate the custom cake configuration and return any errors")
    public ResponseEntity<Map<String, Object>> validateConfig(
            @Valid @RequestBody CustomCakeConfigRequest request) {
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        // Validate flavor exists
        if (request.getFlavorId() != null) {
            boolean flavorExists = flavorRepository.existsById(request.getFlavorId());
            if (!flavorExists) {
                errors.add("Selected flavor does not exist");
            }
        }

        // Validate filling flavor if provided
        if (request.getFillingFlavorId() != null) {
            boolean fillingExists = flavorRepository.existsById(request.getFillingFlavorId());
            if (!fillingExists) {
                errors.add("Selected filling flavor does not exist");
            }
        }

        // Validate add-ons
        if (request.getAddonIds() != null && !request.getAddonIds().isEmpty()) {
            long foundCount = addonRepository.findAllById(request.getAddonIds()).size();
            if (foundCount != request.getAddonIds().size()) {
                errors.add("Some selected add-ons do not exist");
            }
        }

        // Validate tier shape with layers
        if (request.getShape() == CakeShape.TIER && request.getLayers() < 2) {
            warnings.add("Tier cakes typically have 2 or more layers");
        }

        // Validate message length
        if (request.getCustomMessage() != null && request.getCustomMessage().length() > 50) {
            warnings.add("Long messages may not fit well on smaller cakes");
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("valid", errors.isEmpty());
        result.put("errors", errors);
        result.put("warnings", warnings);

        if (errors.isEmpty()) {
            result.put("estimatedPrice", pricingService.calculateTotalPrice(request));
        }

        return ResponseEntity.ok(result);
    }
}
