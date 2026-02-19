package com.cakeshop.mapper;

import com.cakeshop.dto.request.FlavorRequest;
import com.cakeshop.dto.response.FlavorResponse;
import com.cakeshop.entity.Flavor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface FlavorMapper {

    FlavorResponse toResponse(Flavor flavor);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Flavor toEntity(FlavorRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(FlavorRequest request, @MappingTarget Flavor flavor);
}
