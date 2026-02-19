package com.cakeshop.mapper;

import com.cakeshop.dto.request.CakeRequest;
import com.cakeshop.dto.request.CakeVariantRequest;
import com.cakeshop.dto.response.CakeResponse;
import com.cakeshop.dto.response.CakeSummaryResponse;
import com.cakeshop.dto.response.CakeVariantResponse;
import com.cakeshop.entity.Cake;
import com.cakeshop.entity.CakeVariant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = { CategoryMapper.class, FlavorMapper.class, OccasionMapper.class,
        AddonMapper.class })
public interface CakeMapper {

    @Mapping(target = "flavor", source = "primaryFlavor")
    CakeResponse toResponse(Cake cake);

    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "flavorName", source = "primaryFlavor.name")
    CakeSummaryResponse toSummaryResponse(Cake cake);

    CakeVariantResponse toVariantResponse(CakeVariant variant);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "primaryFlavor", ignore = true)
    @Mapping(target = "occasions", ignore = true)
    @Mapping(target = "variants", ignore = true)
    @Mapping(target = "availableAddons", ignore = true)
    @Mapping(target = "averageRating", ignore = true)
    @Mapping(target = "reviewCount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Cake toEntity(CakeRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "primaryFlavor", ignore = true)
    @Mapping(target = "occasions", ignore = true)
    @Mapping(target = "variants", ignore = true)
    @Mapping(target = "availableAddons", ignore = true)
    @Mapping(target = "averageRating", ignore = true)
    @Mapping(target = "reviewCount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(CakeRequest request, @MappingTarget Cake cake);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cake", ignore = true)
    CakeVariant toVariantEntity(CakeVariantRequest request);
}
