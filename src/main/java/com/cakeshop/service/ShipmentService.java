package com.cakeshop.service;

import com.cakeshop.dto.response.ShipmentResponse;
import com.cakeshop.enums.ShipmentStatus;

public interface ShipmentService {

    ShipmentResponse createShipment(Long orderId);

    ShipmentResponse getByOrderId(Long orderId);

    ShipmentResponse getByTrackingNumber(String trackingNumber);

    ShipmentResponse updateStatus(Long shipmentId, ShipmentStatus status);

    ShipmentResponse updateTracking(Long shipmentId, String trackingNumber, String courierName);
}
