package com.cakeshop.service;

import com.cakeshop.dto.request.CartItemRequest;
import com.cakeshop.dto.response.CartResponse;

public interface CartService {

    CartResponse getCart(Long userId);

    CartResponse addItem(Long userId, CartItemRequest request);

    CartResponse updateItemQuantity(Long userId, Long itemId, int quantity);

    CartResponse removeItem(Long userId, Long itemId);

    void clearCart(Long userId);
}
