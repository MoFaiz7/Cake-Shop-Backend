package com.cakeshop.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CakeRequest {

    @NotBlank(message = "SKU is required")
    private String sku;

    @NotBlank(message = "Name is required")
    private String name;

    private String description;
    private String ingredients;

    @NotNull(message = "Base price is required")
    @Positive(message = "Base price must be positive")
    private BigDecimal basePrice;

    private String imageUrl;

    // Dietary options
    private boolean eggless;
    private boolean vegan;
    private boolean glutenFree;
    private boolean sugarFree;

    private Integer minServings;
    private Integer maxServings;

    // Relationships - IDs
    private Long categoryId;
    private Long flavorId;
    private Set<Long> occasionIds;
    private Set<Long> addonIds;

    // Variants
    private List<CakeVariantRequest> variants;

    private Boolean active;
}
