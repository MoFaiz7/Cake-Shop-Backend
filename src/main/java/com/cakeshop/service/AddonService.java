package com.cakeshop.service;

import com.cakeshop.dto.request.AddonRequest;
import com.cakeshop.dto.response.AddonResponse;
import com.cakeshop.enums.AddonCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AddonService {

    AddonResponse create(AddonRequest request);

    AddonResponse getById(Long id);

    Page<AddonResponse> getAll(Pageable pageable);

    List<AddonResponse> getAllActive();

    List<AddonResponse> getByCategory(AddonCategory category);

    AddonResponse update(Long id, AddonRequest request);

    void delete(Long id);
}
