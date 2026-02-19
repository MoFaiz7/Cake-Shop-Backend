package com.cakeshop.service;

import com.cakeshop.dto.request.FlavorRequest;
import com.cakeshop.dto.response.FlavorResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface FlavorService {

    FlavorResponse create(FlavorRequest request);

    FlavorResponse getById(Long id);

    FlavorResponse getByName(String name);

    Page<FlavorResponse> getAll(Pageable pageable);

    List<FlavorResponse> getAllActive();

    FlavorResponse update(Long id, FlavorRequest request);

    void delete(Long id);
}
