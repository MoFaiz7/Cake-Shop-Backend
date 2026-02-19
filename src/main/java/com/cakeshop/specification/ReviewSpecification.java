package com.cakeshop.specification;

import com.cakeshop.entity.Review;
import org.springframework.data.jpa.domain.Specification;

public class ReviewSpecification {

    public static Specification<Review> hasCake(Long cakeId) {
        return (root, query, cb) -> {
            if (cakeId == null)
                return null;
            return cb.equal(root.get("cake").get("id"), cakeId);
        };
    }

    public static Specification<Review> hasUser(Long userId) {
        return (root, query, cb) -> {
            if (userId == null)
                return null;
            return cb.equal(root.get("user").get("id"), userId);
        };
    }

    public static Specification<Review> isApproved(Boolean approved) {
        return (root, query, cb) -> {
            if (approved == null)
                return null;
            return cb.equal(root.get("approved"), approved);
        };
    }

    public static Specification<Review> isVerified(Boolean verified) {
        return (root, query, cb) -> {
            if (verified == null)
                return null;
            return cb.equal(root.get("verified"), verified);
        };
    }

    public static Specification<Review> ratingEquals(Integer rating) {
        return (root, query, cb) -> {
            if (rating == null)
                return null;
            return cb.equal(root.get("rating"), rating);
        };
    }

    public static Specification<Review> ratingGreaterThanOrEqual(Integer minRating) {
        return (root, query, cb) -> {
            if (minRating == null)
                return null;
            return cb.greaterThanOrEqualTo(root.get("rating"), minRating);
        };
    }
}
