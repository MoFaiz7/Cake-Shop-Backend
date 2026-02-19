package com.cakeshop.mapper;

import com.cakeshop.dto.request.OccasionRequest;
import com.cakeshop.dto.response.OccasionResponse;
import com.cakeshop.entity.Occasion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface OccasionMapper {

    OccasionResponse toResponse(Occasion occasion);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cakes", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Occasion toEntity(OccasionRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cakes", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(OccasionRequest request, @MappingTarget Occasion occasion);
}
