package com.cakeshop.service;

import com.cakeshop.dto.response.WishlistResponse;

public interface WishlistService {

    WishlistResponse getWishlist(Long userId);

    WishlistResponse addCake(Long userId, Long cakeId);

    WishlistResponse removeCake(Long userId, Long cakeId);

    void clearWishlist(Long userId);

    boolean isCakeInWishlist(Long userId, Long cakeId);
}
