package com.cakeshop.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OccasionRequest {

    @NotBlank(message = "Occasion name is required")
    private String name;

    private String description;
    private String imageUrl;
    private Boolean active;
}
