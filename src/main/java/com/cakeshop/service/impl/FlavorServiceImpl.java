package com.cakeshop.service.impl;

import com.cakeshop.dto.request.FlavorRequest;
import com.cakeshop.dto.response.FlavorResponse;
import com.cakeshop.entity.Flavor;
import com.cakeshop.exception.BadRequestException;
import com.cakeshop.exception.ResourceNotFoundException;
import com.cakeshop.mapper.FlavorMapper;
import com.cakeshop.repository.FlavorRepository;
import com.cakeshop.service.FlavorService;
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
public class FlavorServiceImpl implements FlavorService {

    private final FlavorRepository flavorRepository;
    private final FlavorMapper flavorMapper;

    @Override
    public FlavorResponse create(FlavorRequest request) {
        if (flavorRepository.existsByName(request.getName())) {
            throw new BadRequestException("Flavor with name '" + request.getName() + "' already exists");
        }
        Flavor flavor = flavorMapper.toEntity(request);
        flavor.setActive(request.getActive() != null ? request.getActive() : true);
        flavor = flavorRepository.save(flavor);
        return flavorMapper.toResponse(flavor);
    }

    @Override
    @Transactional(readOnly = true)
    public FlavorResponse getById(Long id) {
        Flavor flavor = flavorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flavor", "id", id));
        return flavorMapper.toResponse(flavor);
    }

    @Override
    @Transactional(readOnly = true)
    public FlavorResponse getByName(String name) {
        Flavor flavor = flavorRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Flavor", "name", name));
        return flavorMapper.toResponse(flavor);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FlavorResponse> getAll(Pageable pageable) {
        return flavorRepository.findAll(pageable).map(flavorMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FlavorResponse> getAllActive() {
        return flavorRepository.findByActiveTrue().stream()
                .map(flavorMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public FlavorResponse update(Long id, FlavorRequest request) {
        Flavor flavor = flavorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flavor", "id", id));

        if (!flavor.getName().equals(request.getName()) && flavorRepository.existsByName(request.getName())) {
            throw new BadRequestException("Flavor with name '" + request.getName() + "' already exists");
        }

        flavorMapper.updateEntity(request, flavor);
        if (request.getActive() != null) {
            flavor.setActive(request.getActive());
        }
        flavor = flavorRepository.save(flavor);
        return flavorMapper.toResponse(flavor);
    }

    @Override
    public void delete(Long id) {
        Flavor flavor = flavorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flavor", "id", id));
        flavorRepository.delete(flavor);
    }
}
