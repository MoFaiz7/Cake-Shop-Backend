package com.cakeshop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CakeResponse {
    private Long id;
    private String sku;
    private String name;
    private String description;
    private String ingredients;
    private BigDecimal basePrice;
    private String imageUrl;

    // Dietary options
    private boolean eggless;
    private boolean vegan;
    private boolean glutenFree;
    private boolean sugarFree;

    private boolean active;
    private Integer minServings;
    private Integer maxServings;
    private Double averageRating;
    private Integer reviewCount;

    // Related entities
    private CategoryResponse category;
    private FlavorResponse flavor;
    private Set<OccasionResponse> occasions;
    private List<CakeVariantResponse> variants;
    private Set<AddonResponse> availableAddons;

    private LocalDateTime createdAt;
}
