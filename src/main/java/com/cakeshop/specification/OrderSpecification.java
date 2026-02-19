package com.cakeshop.specification;

import com.cakeshop.entity.Order;
import com.cakeshop.enums.OrderStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class OrderSpecification {

    public static Specification<Order> hasUser(Long userId) {
        return (root, query, cb) -> {
            if (userId == null)
                return null;
            return cb.equal(root.get("user").get("id"), userId);
        };
    }

    public static Specification<Order> hasStatus(OrderStatus status) {
        return (root, query, cb) -> {
            if (status == null)
                return null;
            return cb.equal(root.get("status"), status);
        };
    }

    public static Specification<Order> hasOrderNumber(String orderNumber) {
        return (root, query, cb) -> {
            if (orderNumber == null || orderNumber.isEmpty())
                return null;
            return cb.like(cb.lower(root.get("orderNumber")), "%" + orderNumber.toLowerCase() + "%");
        };
    }

    public static Specification<Order> createdBetween(LocalDateTime startDate, LocalDateTime endDate) {
        return (root, query, cb) -> {
            if (startDate == null && endDate == null)
                return null;
            if (startDate != null && endDate != null) {
                return cb.between(root.get("createdAt"), startDate, endDate);
            } else if (startDate != null) {
                return cb.greaterThanOrEqualTo(root.get("createdAt"), startDate);
            } else {
                return cb.lessThanOrEqualTo(root.get("createdAt"), endDate);
            }
        };
    }

    public static Specification<Order> deliveryCity(String city) {
        return (root, query, cb) -> {
            if (city == null || city.isEmpty())
                return null;
            return cb.like(cb.lower(root.get("deliveryCity")), "%" + city.toLowerCase() + "%");
        };
    }
}
