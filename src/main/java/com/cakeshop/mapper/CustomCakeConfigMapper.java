package com.cakeshop.mapper;

import com.cakeshop.dto.request.CustomCakeConfigRequest;
import com.cakeshop.dto.response.CustomCakeConfigResponse;
import com.cakeshop.entity.CustomCakeConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;

/**
 * MapStruct mapper for CustomCakeConfig entity.
 */
@Mapper(componentModel = "spring", uses = { AddonMapper.class })
public interface CustomCakeConfigMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "flavor", ignore = true) // Set manually via flavorId
    @Mapping(target = "fillingFlavor", ignore = true) // Set manually via fillingFlavorId
    @Mapping(target = "addons", ignore = true) // Set manually via addonIds
    @Mapping(target = "basePrice", ignore = true) // Calculated by pricing service
    @Mapping(target = "addonsTotal", ignore = true) // Calculated
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    CustomCakeConfig toEntity(CustomCakeConfigRequest request);

    @Mapping(target = "flavorId", source = "flavor.id")
    @Mapping(target = "flavorName", source = "flavor.name")
    @Mapping(target = "fillingFlavorId", source = "fillingFlavor.id")
    @Mapping(target = "fillingFlavorName", source = "fillingFlavor.name")
    @Mapping(target = "totalPrice", expression = "java(calculateTotalPrice(entity))")
    CustomCakeConfigResponse toResponse(CustomCakeConfig entity);

    /**
     * Calculate total price for response.
     */
    default BigDecimal calculateTotalPrice(CustomCakeConfig entity) {
        if (entity == null) {
            return BigDecimal.ZERO;
        }
        return entity.calculateTotal();
    }
}
