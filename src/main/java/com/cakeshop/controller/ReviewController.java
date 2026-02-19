package com.cakeshop.controller;

import com.cakeshop.dto.request.ReviewRequest;
import com.cakeshop.dto.response.MessageResponse;
import com.cakeshop.dto.response.ReviewResponse;
import com.cakeshop.entity.User;
import com.cakeshop.exception.ResourceNotFoundException;
import com.cakeshop.repository.UserRepository;
import com.cakeshop.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Review management")
public class ReviewController {

    private final ReviewService reviewService;
    private final UserRepository userRepository;

    @PostMapping
    @Operation(summary = "Create a new review", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ReviewResponse> create(Authentication authentication,
            @Valid @RequestBody ReviewRequest request) {
        Long userId = getUserId(authentication);
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.create(userId, request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get review by ID")
    public ResponseEntity<ReviewResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(reviewService.getById(id));
    }

    @GetMapping("/cake/{cakeId}")
    @Operation(summary = "Get reviews for a cake")
    public ResponseEntity<Page<ReviewResponse>> getByCake(
            @PathVariable Long cakeId,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(reviewService.getByCake(cakeId, pageable));
    }

    @GetMapping("/my-reviews")
    @Operation(summary = "Get current user's reviews", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<ReviewResponse>> getMyReviews(Authentication authentication) {
        Long userId = getUserId(authentication);
        return ResponseEntity.ok(reviewService.getByUser(userId));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all reviews (Admin only)", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Page<ReviewResponse>> getAll(
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(reviewService.getAll(pageable));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a review", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ReviewResponse> update(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequest request) {
        Long userId = getUserId(authentication);
        return ResponseEntity.ok(reviewService.update(userId, id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a review (Admin only)", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        reviewService.delete(id);
        return ResponseEntity.ok(MessageResponse.of("Review deleted successfully"));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Approve or reject a review (Admin only)", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ReviewResponse> approve(@PathVariable Long id, @RequestParam boolean approved) {
        return ResponseEntity.ok(reviewService.approve(id, approved));
    }

    private Long getUserId(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", authentication.getName()));
        return user.getId();
    }
}
