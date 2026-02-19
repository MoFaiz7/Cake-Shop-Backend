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
public class CakeVariantResponse {
    private Long id;
    private String size;
    private BigDecimal price;
    private Integer servings;
}
