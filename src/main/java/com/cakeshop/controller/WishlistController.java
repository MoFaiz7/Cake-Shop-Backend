package com.cakeshop.controller;

import com.cakeshop.dto.response.MessageResponse;
import com.cakeshop.dto.response.WishlistResponse;
import com.cakeshop.entity.User;
import com.cakeshop.exception.ResourceNotFoundException;
import com.cakeshop.repository.UserRepository;
import com.cakeshop.service.WishlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
@Tag(name = "Wishlist", description = "Wishlist management")
@SecurityRequirement(name = "bearerAuth")
public class WishlistController {

    private final WishlistService wishlistService;
    private final UserRepository userRepository;

    @GetMapping
    @Operation(summary = "Get current user's wishlist")
    public ResponseEntity<WishlistResponse> getWishlist(Authentication authentication) {
        Long userId = getUserId(authentication);
        return ResponseEntity.ok(wishlistService.getWishlist(userId));
    }

    @PostMapping("/cakes/{cakeId}")
    @Operation(summary = "Add cake to wishlist")
    public ResponseEntity<WishlistResponse> addCake(Authentication authentication, @PathVariable Long cakeId) {
        Long userId = getUserId(authentication);
        return ResponseEntity.ok(wishlistService.addCake(userId, cakeId));
    }

    @DeleteMapping("/cakes/{cakeId}")
    @Operation(summary = "Remove cake from wishlist")
    public ResponseEntity<WishlistResponse> removeCake(Authentication authentication, @PathVariable Long cakeId) {
        Long userId = getUserId(authentication);
        return ResponseEntity.ok(wishlistService.removeCake(userId, cakeId));
    }

    @DeleteMapping
    @Operation(summary = "Clear wishlist")
    public ResponseEntity<MessageResponse> clearWishlist(Authentication authentication) {
        Long userId = getUserId(authentication);
        wishlistService.clearWishlist(userId);
        return ResponseEntity.ok(MessageResponse.of("Wishlist cleared successfully"));
    }

    @GetMapping("/cakes/{cakeId}/check")
    @Operation(summary = "Check if cake is in wishlist")
    public ResponseEntity<Boolean> isCakeInWishlist(Authentication authentication, @PathVariable Long cakeId) {
        Long userId = getUserId(authentication);
        return ResponseEntity.ok(wishlistService.isCakeInWishlist(userId, cakeId));
    }

    private Long getUserId(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", authentication.getName()));
        return user.getId();
    }
}
