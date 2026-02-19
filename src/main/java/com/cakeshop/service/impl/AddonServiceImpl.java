package com.cakeshop.service.impl;

import com.cakeshop.dto.request.AddonRequest;
import com.cakeshop.dto.response.AddonResponse;
import com.cakeshop.entity.Addon;
import com.cakeshop.enums.AddonCategory;
import com.cakeshop.exception.ResourceNotFoundException;
import com.cakeshop.mapper.AddonMapper;
import com.cakeshop.repository.AddonRepository;
import com.cakeshop.service.AddonService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AddonServiceImpl implements AddonService {

    private final AddonRepository addonRepository;
    private final AddonMapper addonMapper;

    @Override
    public AddonResponse create(AddonRequest request) {
        Addon addon = addonMapper.toEntity(request);
        addon.setActive(request.getActive() != null ? request.getActive() : true);
        addon = addonRepository.save(addon);
        return addonMapper.toResponse(addon);
    }

    @Override
    @Transactional(readOnly = true)
    public AddonResponse getById(Long id) {
        Addon addon = addonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Addon", "id", id));
        return addonMapper.toResponse(addon);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AddonResponse> getAll(Pageable pageable) {
        return addonRepository.findAll(pageable).map(addonMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddonResponse> getAllActive() {
        return addonRepository.findByActiveTrue().stream()
                .map(addonMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddonResponse> getByCategory(AddonCategory category) {
        return addonRepository.findByCategoryAndActiveTrue(category).stream()
                .map(addonMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AddonResponse update(Long id, AddonRequest request) {
        Addon addon = addonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Addon", "id", id));

        addonMapper.updateEntity(request, addon);
        if (request.getActive() != null) {
            addon.setActive(request.getActive());
        }
        addon = addonRepository.save(addon);
        return addonMapper.toResponse(addon);
    }

    @Override
    public void delete(Long id) {
        Addon addon = addonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Addon", "id", id));
        addonRepository.delete(addon);
    }
}
