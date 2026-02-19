package com.cakeshop.controller;

import com.cakeshop.dto.request.AddonRequest;
import com.cakeshop.dto.response.AddonResponse;
import com.cakeshop.dto.response.MessageResponse;
import com.cakeshop.enums.AddonCategory;
import com.cakeshop.service.AddonService;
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
@RequestMapping("/api/addons")
@RequiredArgsConstructor
@Tag(name = "Addons", description = "Addon management")
public class AddonController {

    private final AddonService addonService;

    @PostMapping
    @Operation(summary = "Create a new addon", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<AddonResponse> create(@Valid @RequestBody AddonRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(addonService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get addon by ID")
    public ResponseEntity<AddonResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(addonService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Get all addons with pagination")
    public ResponseEntity<Page<AddonResponse>> getAll(
            @PageableDefault(size = 10, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(addonService.getAll(pageable));
    }

    @GetMapping("/active")
    @Operation(summary = "Get all active addons")
    public ResponseEntity<List<AddonResponse>> getAllActive() {
        return ResponseEntity.ok(addonService.getAllActive());
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Get addons by category")
    public ResponseEntity<List<AddonResponse>> getByCategory(@PathVariable AddonCategory category) {
        return ResponseEntity.ok(addonService.getByCategory(category));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an addon", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<AddonResponse> update(@PathVariable Long id, @Valid @RequestBody AddonRequest request) {
        return ResponseEntity.ok(addonService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an addon", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        addonService.delete(id);
        return ResponseEntity.ok(MessageResponse.of("Addon deleted successfully"));
    }
}
