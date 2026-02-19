package com.cakeshop.service;

import com.cakeshop.dto.request.OrderRequest;
import com.cakeshop.dto.response.OrderResponse;
import com.cakeshop.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface OrderService {

    OrderResponse create(Long userId, OrderRequest request);

    OrderResponse getById(Long id);

    OrderResponse getByOrderNumber(String orderNumber);

    Page<OrderResponse> getByUser(Long userId, Pageable pageable);

    Page<OrderResponse> getAll(Pageable pageable);

    Page<OrderResponse> search(
            Long userId,
            OrderStatus status,
            String orderNumber,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable);

    OrderResponse updateStatus(Long id, OrderStatus status);

    OrderResponse cancel(Long id);
}
