package com.cakeshop.mapper;

import com.cakeshop.dto.response.WishlistResponse;
import com.cakeshop.entity.Wishlist;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = { CakeMapper.class })
public interface WishlistMapper {

    @Mapping(target = "count", expression = "java(wishlist.getCakes() != null ? wishlist.getCakes().size() : 0)")
    @Mapping(target = "cakes", source = "cakes")
    WishlistResponse toResponse(Wishlist wishlist);
}
