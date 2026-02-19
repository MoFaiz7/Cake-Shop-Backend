package com.cakeshop.service.impl;

import com.cakeshop.dto.request.CakeRequest;
import com.cakeshop.dto.request.CakeVariantRequest;
import com.cakeshop.dto.response.CakeResponse;
import com.cakeshop.dto.response.CakeSummaryResponse;
import com.cakeshop.entity.*;
import com.cakeshop.exception.BadRequestException;
import com.cakeshop.exception.ResourceNotFoundException;
import com.cakeshop.mapper.CakeMapper;
import com.cakeshop.repository.*;
import com.cakeshop.service.CakeService;
import com.cakeshop.specification.CakeSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CakeServiceImpl implements CakeService {

    private final CakeRepository cakeRepository;
    private final CategoryRepository categoryRepository;
    private final FlavorRepository flavorRepository;
    private final OccasionRepository occasionRepository;
    private final AddonRepository addonRepository;
    private final CakeVariantRepository cakeVariantRepository;
    private final CakeMapper cakeMapper;

    @Override
    public CakeResponse create(CakeRequest request) {
        if (cakeRepository.existsBySku(request.getSku())) {
            throw new BadRequestException("Cake with SKU '" + request.getSku() + "' already exists");
        }

        Cake cake = cakeMapper.toEntity(request);
        cake.setActive(request.getActive() != null ? request.getActive() : true);

        // Set category
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
            cake.setCategory(category);
        }

        // Set flavor
        if (request.getFlavorId() != null) {
            Flavor flavor = flavorRepository.findById(request.getFlavorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Flavor", "id", request.getFlavorId()));
            cake.setPrimaryFlavor(flavor);
        }

        // Set occasions
        if (request.getOccasionIds() != null && !request.getOccasionIds().isEmpty()) {
            Set<Occasion> occasions = new HashSet<>();
            for (Long occasionId : request.getOccasionIds()) {
                Occasion occasion = occasionRepository.findById(occasionId)
                        .orElseThrow(() -> new ResourceNotFoundException("Occasion", "id", occasionId));
                occasions.add(occasion);
            }
            cake.setOccasions(occasions);
        }

        // Set addons
        if (request.getAddonIds() != null && !request.getAddonIds().isEmpty()) {
            Set<Addon> addons = new HashSet<>();
            for (Long addonId : request.getAddonIds()) {
                Addon addon = addonRepository.findById(addonId)
                        .orElseThrow(() -> new ResourceNotFoundException("Addon", "id", addonId));
                addons.add(addon);
            }
            cake.setAvailableAddons(addons);
        }

        cake = cakeRepository.save(cake);

        // Add variants
        if (request.getVariants() != null && !request.getVariants().isEmpty()) {
            for (CakeVariantRequest variantRequest : request.getVariants()) {
                CakeVariant variant = cakeMapper.toVariantEntity(variantRequest);
                cake.addVariant(variant);
            }
            cake = cakeRepository.save(cake);
        }

        return cakeMapper.toResponse(cake);
    }

    @Override
    @Transactional(readOnly = true)
    public CakeResponse getById(Long id) {
        Cake cake = cakeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cake", "id", id));
        return cakeMapper.toResponse(cake);
    }

    @Override
    @Transactional(readOnly = true)
    public CakeResponse getBySku(String sku) {
        Cake cake = cakeRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Cake", "sku", sku));
        return cakeMapper.toResponse(cake);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CakeResponse> getAll(Pageable pageable) {
        return cakeRepository.findAll(pageable).map(cakeMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CakeResponse> getAllActive(Pageable pageable) {
        return cakeRepository.findByActiveTrue(pageable).map(cakeMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CakeResponse> search(
            String keyword,
            Long categoryId,
            Long flavorId,
            Long occasionId,
            Boolean eggless,
            Boolean vegan,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Double minRating,
            Pageable pageable) {

        Specification<Cake> spec = Specification.where(CakeSpecification.isActive(true))
                .and(CakeSpecification.searchByKeyword(keyword))
                .and(CakeSpecification.hasCategory(categoryId))
                .and(CakeSpecification.hasFlavor(flavorId))
                .and(CakeSpecification.isEggless(eggless))
                .and(CakeSpecification.isVegan(vegan))
                .and(CakeSpecification.priceBetween(minPrice, maxPrice))
                .and(CakeSpecification.ratingGreaterThan(minRating));

        return cakeRepository.findAll(spec, pageable).map(cakeMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CakeSummaryResponse> getTopRated(int limit) {
        return cakeRepository.findTopRatedCakes(PageRequest.of(0, limit)).stream()
                .map(cakeMapper::toSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CakeResponse update(Long id, CakeRequest request) {
        Cake cake = cakeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cake", "id", id));

        if (!cake.getSku().equals(request.getSku()) && cakeRepository.existsBySku(request.getSku())) {
            throw new BadRequestException("Cake with SKU '" + request.getSku() + "' already exists");
        }

        cakeMapper.updateEntity(request, cake);
        if (request.getActive() != null) {
            cake.setActive(request.getActive());
        }

        // Update category
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
            cake.setCategory(category);
        }

        // Update flavor
        if (request.getFlavorId() != null) {
            Flavor flavor = flavorRepository.findById(request.getFlavorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Flavor", "id", request.getFlavorId()));
            cake.setPrimaryFlavor(flavor);
        }

        // Update occasions
        if (request.getOccasionIds() != null) {
            Set<Occasion> occasions = new HashSet<>();
            for (Long occasionId : request.getOccasionIds()) {
                Occasion occasion = occasionRepository.findById(occasionId)
                        .orElseThrow(() -> new ResourceNotFoundException("Occasion", "id", occasionId));
                occasions.add(occasion);
            }
            cake.setOccasions(occasions);
        }

        // Update addons
        if (request.getAddonIds() != null) {
            Set<Addon> addons = new HashSet<>();
            for (Long addonId : request.getAddonIds()) {
                Addon addon = addonRepository.findById(addonId)
                        .orElseThrow(() -> new ResourceNotFoundException("Addon", "id", addonId));
                addons.add(addon);
            }
            cake.setAvailableAddons(addons);
        }

        // Update variants
        if (request.getVariants() != null) {
            cake.getVariants().clear();
            for (CakeVariantRequest variantRequest : request.getVariants()) {
                CakeVariant variant = cakeMapper.toVariantEntity(variantRequest);
                cake.addVariant(variant);
            }
        }

        cake = cakeRepository.save(cake);
        return cakeMapper.toResponse(cake);
    }

    @Override
    public void delete(Long id) {
        Cake cake = cakeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cake", "id", id));
        cakeRepository.delete(cake);
    }
}
