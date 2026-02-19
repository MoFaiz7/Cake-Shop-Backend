package com.cakeshop.service;

import com.cakeshop.dto.request.ReviewRequest;
import com.cakeshop.dto.response.ReviewResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ReviewService {

    ReviewResponse create(Long userId, ReviewRequest request);

    ReviewResponse getById(Long id);

    Page<ReviewResponse> getByCake(Long cakeId, Pageable pageable);

    List<ReviewResponse> getByUser(Long userId);

    Page<ReviewResponse> getAll(Pageable pageable);

    ReviewResponse update(Long userId, Long id, ReviewRequest request);

    void delete(Long id);

    ReviewResponse approve(Long id, boolean approved);
}
