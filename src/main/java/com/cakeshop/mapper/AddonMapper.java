package com.cakeshop.mapper;

import com.cakeshop.dto.request.AddonRequest;
import com.cakeshop.dto.response.AddonResponse;
import com.cakeshop.entity.Addon;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AddonMapper {

    AddonResponse toResponse(Addon addon);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Addon toEntity(AddonRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(AddonRequest request, @MappingTarget Addon addon);
}
