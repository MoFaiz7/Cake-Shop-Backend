package com.cakeshop.service.impl;

import com.cakeshop.dto.request.OccasionRequest;
import com.cakeshop.dto.response.OccasionResponse;
import com.cakeshop.entity.Occasion;
import com.cakeshop.exception.BadRequestException;
import com.cakeshop.exception.ResourceNotFoundException;
import com.cakeshop.mapper.OccasionMapper;
import com.cakeshop.repository.OccasionRepository;
import com.cakeshop.service.OccasionService;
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
public class OccasionServiceImpl implements OccasionService {

    private final OccasionRepository occasionRepository;
    private final OccasionMapper occasionMapper;

    @Override
    public OccasionResponse create(OccasionRequest request) {
        if (occasionRepository.existsByName(request.getName())) {
            throw new BadRequestException("Occasion with name '" + request.getName() + "' already exists");
        }
        Occasion occasion = occasionMapper.toEntity(request);
        occasion.setActive(request.getActive() != null ? request.getActive() : true);
        occasion = occasionRepository.save(occasion);
        return occasionMapper.toResponse(occasion);
    }

    @Override
    @Transactional(readOnly = true)
    public OccasionResponse getById(Long id) {
        Occasion occasion = occasionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Occasion", "id", id));
        return occasionMapper.toResponse(occasion);
    }

    @Override
    @Transactional(readOnly = true)
    public OccasionResponse getByName(String name) {
        Occasion occasion = occasionRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Occasion", "name", name));
        return occasionMapper.toResponse(occasion);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OccasionResponse> getAll(Pageable pageable) {
        return occasionRepository.findAll(pageable).map(occasionMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OccasionResponse> getAllActive() {
        return occasionRepository.findByActiveTrue().stream()
                .map(occasionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public OccasionResponse update(Long id, OccasionRequest request) {
        Occasion occasion = occasionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Occasion", "id", id));

        if (!occasion.getName().equals(request.getName()) && occasionRepository.existsByName(request.getName())) {
            throw new BadRequestException("Occasion with name '" + request.getName() + "' already exists");
        }

        occasionMapper.updateEntity(request, occasion);
        if (request.getActive() != null) {
            occasion.setActive(request.getActive());
        }
        occasion = occasionRepository.save(occasion);
        return occasionMapper.toResponse(occasion);
    }

    @Override
    public void delete(Long id) {
        Occasion occasion = occasionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Occasion", "id", id));
        occasionRepository.delete(occasion);
    }
}
