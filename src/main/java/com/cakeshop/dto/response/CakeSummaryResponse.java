package com.cakeshop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CakeSummaryResponse {
    private Long id;
    private String sku;
    private String name;
    private String imageUrl;
    private BigDecimal basePrice;
    private Double averageRating;
    private Integer reviewCount;
    private String categoryName;
    private String flavorName;
}
