package com.cakeshop.service.impl;

import com.cakeshop.dto.response.WishlistResponse;
import com.cakeshop.entity.Cake;
import com.cakeshop.entity.User;
import com.cakeshop.entity.Wishlist;
import com.cakeshop.exception.ResourceNotFoundException;
import com.cakeshop.mapper.WishlistMapper;
import com.cakeshop.repository.CakeRepository;
import com.cakeshop.repository.UserRepository;
import com.cakeshop.repository.WishlistRepository;
import com.cakeshop.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final CakeRepository cakeRepository;
    private final WishlistMapper wishlistMapper;

    @Override
    @Transactional(readOnly = true)
    public WishlistResponse getWishlist(Long userId) {
        Wishlist wishlist = getOrCreateWishlist(userId);
        return wishlistMapper.toResponse(wishlist);
    }

    @Override
    public WishlistResponse addCake(Long userId, Long cakeId) {
        Wishlist wishlist = getOrCreateWishlist(userId);
        Cake cake = cakeRepository.findById(cakeId)
                .orElseThrow(() -> new ResourceNotFoundException("Cake", "id", cakeId));

        wishlist.addCake(cake);
        wishlist = wishlistRepository.save(wishlist);
        return wishlistMapper.toResponse(wishlist);
    }

    @Override
    public WishlistResponse removeCake(Long userId, Long cakeId) {
        Wishlist wishlist = getOrCreateWishlist(userId);
        Cake cake = cakeRepository.findById(cakeId)
                .orElseThrow(() -> new ResourceNotFoundException("Cake", "id", cakeId));

        wishlist.removeCake(cake);
        wishlist = wishlistRepository.save(wishlist);
        return wishlistMapper.toResponse(wishlist);
    }

    @Override
    public void clearWishlist(Long userId) {
        Wishlist wishlist = getOrCreateWishlist(userId);
        wishlist.getCakes().clear();
        wishlistRepository.save(wishlist);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isCakeInWishlist(Long userId, Long cakeId) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId).orElse(null);
        if (wishlist == null)
            return false;
        return wishlist.getCakes().stream().anyMatch(c -> c.getId().equals(cakeId));
    }

    private Wishlist getOrCreateWishlist(Long userId) {
        return wishlistRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
                    Wishlist newWishlist = Wishlist.builder().user(user).build();
                    return wishlistRepository.save(newWishlist);
                });
    }
}
