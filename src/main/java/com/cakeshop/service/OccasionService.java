package com.cakeshop.service;

import com.cakeshop.dto.request.OccasionRequest;
import com.cakeshop.dto.response.OccasionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface OccasionService {

    OccasionResponse create(OccasionRequest request);

    OccasionResponse getById(Long id);

    OccasionResponse getByName(String name);

    Page<OccasionResponse> getAll(Pageable pageable);

    List<OccasionResponse> getAllActive();

    OccasionResponse update(Long id, OccasionRequest request);

    void delete(Long id);
}
