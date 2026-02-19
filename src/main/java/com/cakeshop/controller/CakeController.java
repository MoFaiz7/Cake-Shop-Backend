package com.cakeshop.controller;

import com.cakeshop.dto.request.CakeRequest;
import com.cakeshop.dto.response.CakeResponse;
import com.cakeshop.dto.response.CakeSummaryResponse;
import com.cakeshop.dto.response.MessageResponse;
import com.cakeshop.service.CakeService;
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
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/cakes")
@RequiredArgsConstructor
@Tag(name = "Cakes", description = "Cake catalog management")
public class CakeController {

    private final CakeService cakeService;

    @PostMapping
    @Operation(summary = "Create a new cake", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<CakeResponse> create(@Valid @RequestBody CakeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cakeService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get cake by ID")
    public ResponseEntity<CakeResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(cakeService.getById(id));
    }

    @GetMapping("/sku/{sku}")
    @Operation(summary = "Get cake by SKU")
    public ResponseEntity<CakeResponse> getBySku(@PathVariable String sku) {
        return ResponseEntity.ok(cakeService.getBySku(sku));
    }

    @GetMapping
    @Operation(summary = "Get all cakes with pagination")
    public ResponseEntity<Page<CakeResponse>> getAll(
            @PageableDefault(size = 12, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(cakeService.getAllActive(pageable));
    }

    @GetMapping("/search")
    @Operation(summary = "Search and filter cakes")
    public ResponseEntity<Page<CakeResponse>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long flavorId,
            @RequestParam(required = false) Long occasionId,
            @RequestParam(required = false) Boolean eggless,
            @RequestParam(required = false) Boolean vegan,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Double minRating,
            @PageableDefault(size = 12, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(cakeService.search(keyword, categoryId, flavorId, occasionId,
                eggless, vegan, minPrice, maxPrice, minRating, pageable));
    }

    @GetMapping("/top-rated")
    @Operation(summary = "Get top rated cakes")
    public ResponseEntity<List<CakeSummaryResponse>> getTopRated(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(cakeService.getTopRated(limit));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a cake", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<CakeResponse> update(@PathVariable Long id, @Valid @RequestBody CakeRequest request) {
        return ResponseEntity.ok(cakeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a cake", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        cakeService.delete(id);
        return ResponseEntity.ok(MessageResponse.of("Cake deleted successfully"));
    }
}
