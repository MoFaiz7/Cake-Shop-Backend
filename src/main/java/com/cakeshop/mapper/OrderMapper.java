package com.cakeshop.mapper;

import com.cakeshop.dto.response.OrderItemResponse;
import com.cakeshop.dto.response.OrderResponse;
import com.cakeshop.entity.Order;
import com.cakeshop.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = { AddonMapper.class, PaymentMapper.class, ShipmentMapper.class })
public interface OrderMapper {

    OrderResponse toResponse(Order order);

    @Mapping(target = "variantSize", source = "variantSize")
    @Mapping(target = "variantPrice", source = "variantPrice")
    OrderItemResponse toItemResponse(OrderItem item);
}
