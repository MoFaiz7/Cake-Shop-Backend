package com.cakeshop.controller;

import com.cakeshop.dto.response.ShipmentResponse;
import com.cakeshop.enums.ShipmentStatus;
import com.cakeshop.service.ShipmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shipments")
@RequiredArgsConstructor
@Tag(name = "Shipments", description = "Shipment tracking")
@SecurityRequirement(name = "bearerAuth")
public class ShipmentController {

    private final ShipmentService shipmentService;

    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get shipment by order ID")
    public ResponseEntity<ShipmentResponse> getByOrderId(@PathVariable Long orderId) {
        return ResponseEntity.ok(shipmentService.getByOrderId(orderId));
    }

    @GetMapping("/track/{trackingNumber}")
    @Operation(summary = "Track shipment by tracking number")
    public ResponseEntity<ShipmentResponse> getByTrackingNumber(@PathVariable String trackingNumber) {
        return ResponseEntity.ok(shipmentService.getByTrackingNumber(trackingNumber));
    }

    @PutMapping("/{shipmentId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update shipment status (Admin only)")
    public ResponseEntity<ShipmentResponse> updateStatus(
            @PathVariable Long shipmentId,
            @RequestParam ShipmentStatus status) {
        return ResponseEntity.ok(shipmentService.updateStatus(shipmentId, status));
    }

    @PutMapping("/{shipmentId}/tracking")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update tracking details (Admin only)")
    public ResponseEntity<ShipmentResponse> updateTracking(
            @PathVariable Long shipmentId,
            @RequestParam String trackingNumber,
            @RequestParam String courierName) {
        return ResponseEntity.ok(shipmentService.updateTracking(shipmentId, trackingNumber, courierName));
    }
}
