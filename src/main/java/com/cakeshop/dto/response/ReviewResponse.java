package com.cakeshop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponse {
    private Long id;
    private Long cakeId;
    private String cakeName;
    private Long userId;
    private String userName;
    private Integer rating;
    private String comment;
    private boolean verified;
    private LocalDateTime createdAt;
}
