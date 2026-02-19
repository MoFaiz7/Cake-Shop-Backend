package com.cakeshop.dto.response;

import com.cakeshop.enums.CakeShape;
import com.cakeshop.enums.FrostingType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Response DTO containing all available options for custom cake builder.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomCakeOptionsResponse {

    private List<CakeShape> shapes;
    private List<String> sizes;
    private List<Integer> layerOptions; // [1, 2, 3, 4, 5]
    private List<FlavorResponse> flavors;
    private List<FrostingType> frostingTypes;
    private List<AddonResponse> availableAddons;

    // Pricing information for UI
    private Map<String, Object> pricingInfo;
}
