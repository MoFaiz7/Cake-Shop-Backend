package com.cakeshop.service;

import com.cakeshop.dto.request.CakeRequest;
import com.cakeshop.dto.response.CakeResponse;
import com.cakeshop.dto.response.CakeSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface CakeService {

    CakeResponse create(CakeRequest request);

    CakeResponse getById(Long id);

    CakeResponse getBySku(String sku);

    Page<CakeResponse> getAll(Pageable pageable);

    Page<CakeResponse> getAllActive(Pageable pageable);

    Page<CakeResponse> search(
            String keyword,
            Long categoryId,
            Long flavorId,
            Long occasionId,
            Boolean eggless,
            Boolean vegan,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Double minRating,
            Pageable pageable);

    List<CakeSummaryResponse> getTopRated(int limit);

    CakeResponse update(Long id, CakeRequest request);

    void delete(Long id);
}
