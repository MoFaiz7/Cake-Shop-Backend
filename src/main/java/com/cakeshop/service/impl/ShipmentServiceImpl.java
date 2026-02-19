package com.cakeshop.service.impl;

import com.cakeshop.dto.response.ShipmentResponse;
import com.cakeshop.entity.Order;
import com.cakeshop.entity.Shipment;
import com.cakeshop.enums.OrderStatus;
import com.cakeshop.enums.ShipmentStatus;
import com.cakeshop.exception.ResourceNotFoundException;
import com.cakeshop.mapper.ShipmentMapper;
import com.cakeshop.repository.OrderRepository;
import com.cakeshop.repository.ShipmentRepository;
import com.cakeshop.service.ShipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class ShipmentServiceImpl implements ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final OrderRepository orderRepository;
    private final ShipmentMapper shipmentMapper;

    @Override
    public ShipmentResponse createShipment(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        Shipment shipment = shipmentRepository.findByOrderId(orderId)
                .orElseGet(() -> Shipment.builder()
                        .order(order)
                        .status(ShipmentStatus.PENDING)
                        .build());

        shipment = shipmentRepository.save(shipment);
        return shipmentMapper.toResponse(shipment);
    }

    @Override
    @Transactional(readOnly = true)
    public ShipmentResponse getByOrderId(Long orderId) {
        Shipment shipment = shipmentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment for order", "orderId", orderId));
        return shipmentMapper.toResponse(shipment);
    }

    @Override
    @Transactional(readOnly = true)
    public ShipmentResponse getByTrackingNumber(String trackingNumber) {
        Shipment shipment = shipmentRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", "trackingNumber", trackingNumber));
        return shipmentMapper.toResponse(shipment);
    }

    @Override
    public ShipmentResponse updateStatus(Long shipmentId, ShipmentStatus status) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", "id", shipmentId));

        shipment.setStatus(status);

        // Update order status based on shipment status
        Order order = shipment.getOrder();
        switch (status) {
            case OUT_FOR_DELIVERY:
                order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
                break;
            case DELIVERED:
                order.setStatus(OrderStatus.DELIVERED);
                shipment.setActualDeliveryDate(LocalDateTime.now());
                break;
            default:
                break;
        }
        orderRepository.save(order);

        shipment = shipmentRepository.save(shipment);
        return shipmentMapper.toResponse(shipment);
    }

    @Override
    public ShipmentResponse updateTracking(Long shipmentId, String trackingNumber, String courierName) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", "id", shipmentId));

        shipment.setTrackingNumber(trackingNumber);
        shipment.setCourierName(courierName);
        shipment.setStatus(ShipmentStatus.PICKED_UP);

        shipment = shipmentRepository.save(shipment);
        return shipmentMapper.toResponse(shipment);
    }
}
