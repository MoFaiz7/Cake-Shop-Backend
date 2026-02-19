package com.cakeshop.dto.request;

import com.cakeshop.enums.CakeShape;
import com.cakeshop.enums.FrostingType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * Request DTO for creating a custom cake configuration.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomCakeConfigRequest {

    @NotNull(message = "Cake shape is required")
    private CakeShape shape;

    // For custom/number/letter shapes
    private String shapeDescription;

    @NotBlank(message = "Size is required")
    private String size; // "500g", "1kg", "1.5kg", "2kg", "3kg"

    @Min(value = 1, message = "Minimum 1 layer required")
    @Max(value = 5, message = "Maximum 5 layers allowed")
    @Builder.Default
    private Integer layers = 1;

    @NotNull(message = "Flavor is required")
    private Long flavorId;

    private Long fillingFlavorId;

    @NotNull(message = "Frosting type is required")
    private FrostingType frostingType;

    private String frostingColor; // Hex color code

    @Size(max = 100, message = "Message must be under 100 characters")
    private String customMessage;

    private String messageColor; // Hex color for message

    private String referencePhotoUrl;

    @Size(max = 1000, message = "Special instructions must be under 1000 characters")
    private String specialInstructions;

    // Selected add-on IDs
    private Set<Long> addonIds;

    // Dietary options
    @Builder.Default
    private boolean eggless = false;

    @Builder.Default
    private boolean vegan = false;

    @Builder.Default
    private boolean glutenFree = false;

    @Builder.Default
    private boolean sugarFree = false;
}
