package com.cakeshop.service;

import com.cakeshop.dto.request.CategoryRequest;
import com.cakeshop.dto.response.CategoryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CategoryService {

    CategoryResponse create(CategoryRequest request);

    CategoryResponse getById(Long id);

    CategoryResponse getByName(String name);

    Page<CategoryResponse> getAll(Pageable pageable);

    List<CategoryResponse> getAllActive();

    CategoryResponse update(Long id, CategoryRequest request);

    void delete(Long id);
}
