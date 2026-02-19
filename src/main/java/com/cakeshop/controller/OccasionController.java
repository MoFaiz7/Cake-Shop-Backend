package com.cakeshop.controller;

import com.cakeshop.dto.request.OccasionRequest;
import com.cakeshop.dto.response.MessageResponse;
import com.cakeshop.dto.response.OccasionResponse;
import com.cakeshop.service.OccasionService;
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

import java.util.List;

@RestController
@RequestMapping("/api/occasions")
@RequiredArgsConstructor
@Tag(name = "Occasions", description = "Occasion management")
public class OccasionController {

    private final OccasionService occasionService;

    @PostMapping
    @Operation(summary = "Create a new occasion", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<OccasionResponse> create(@Valid @RequestBody OccasionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(occasionService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get occasion by ID")
    public ResponseEntity<OccasionResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(occasionService.getById(id));
    }

    @GetMapping("/name/{name}")
    @Operation(summary = "Get occasion by name")
    public ResponseEntity<OccasionResponse> getByName(@PathVariable String name) {
        return ResponseEntity.ok(occasionService.getByName(name));
    }

    @GetMapping
    @Operation(summary = "Get all occasions with pagination")
    public ResponseEntity<Page<OccasionResponse>> getAll(
            @PageableDefault(size = 10, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(occasionService.getAll(pageable));
    }

    @GetMapping("/active")
    @Operation(summary = "Get all active occasions")
    public ResponseEntity<List<OccasionResponse>> getAllActive() {
        return ResponseEntity.ok(occasionService.getAllActive());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an occasion", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<OccasionResponse> update(@PathVariable Long id, @Valid @RequestBody OccasionRequest request) {
        return ResponseEntity.ok(occasionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an occasion", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        occasionService.delete(id);
        return ResponseEntity.ok(MessageResponse.of("Occasion deleted successfully"));
    }
}
