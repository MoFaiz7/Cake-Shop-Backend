package com.cakeshop.controller;

import com.cakeshop.dto.request.FlavorRequest;
import com.cakeshop.dto.response.FlavorResponse;
import com.cakeshop.dto.response.MessageResponse;
import com.cakeshop.service.FlavorService;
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
@RequestMapping("/api/flavors")
@RequiredArgsConstructor
@Tag(name = "Flavors", description = "Flavor management")
public class FlavorController {

    private final FlavorService flavorService;

    @PostMapping
    @Operation(summary = "Create a new flavor", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<FlavorResponse> create(@Valid @RequestBody FlavorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(flavorService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get flavor by ID")
    public ResponseEntity<FlavorResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(flavorService.getById(id));
    }

    @GetMapping("/name/{name}")
    @Operation(summary = "Get flavor by name")
    public ResponseEntity<FlavorResponse> getByName(@PathVariable String name) {
        return ResponseEntity.ok(flavorService.getByName(name));
    }

    @GetMapping
    @Operation(summary = "Get all flavors with pagination")
    public ResponseEntity<Page<FlavorResponse>> getAll(
            @PageableDefault(size = 10, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(flavorService.getAll(pageable));
    }

    @GetMapping("/active")
    @Operation(summary = "Get all active flavors")
    public ResponseEntity<List<FlavorResponse>> getAllActive() {
        return ResponseEntity.ok(flavorService.getAllActive());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a flavor", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<FlavorResponse> update(@PathVariable Long id, @Valid @RequestBody FlavorRequest request) {
        return ResponseEntity.ok(flavorService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a flavor", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        flavorService.delete(id);
        return ResponseEntity.ok(MessageResponse.of("Flavor deleted successfully"));
    }
}
