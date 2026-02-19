package com.cakeshop.specification;

import com.cakeshop.entity.Cake;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class CakeSpecification {

    public static Specification<Cake> hasCategory(Long categoryId) {
        return (root, query, cb) -> {
            if (categoryId == null)
                return null;
            return cb.equal(root.get("category").get("id"), categoryId);
        };
    }

    public static Specification<Cake> hasFlavor(Long flavorId) {
        return (root, query, cb) -> {
            if (flavorId == null)
                return null;
            return cb.equal(root.get("primaryFlavor").get("id"), flavorId);
        };
    }

    public static Specification<Cake> hasOccasion(Long occasionId) {
        return (root, query, cb) -> {
            if (occasionId == null)
                return null;
            return cb.isMember(occasionId, root.get("occasions"));
        };
    }

    public static Specification<Cake> isActive(Boolean active) {
        return (root, query, cb) -> {
            if (active == null)
                return null;
            return cb.equal(root.get("active"), active);
        };
    }

    public static Specification<Cake> isEggless(Boolean eggless) {
        return (root, query, cb) -> {
            if (eggless == null)
                return null;
            return cb.equal(root.get("eggless"), eggless);
        };
    }

    public static Specification<Cake> isVegan(Boolean vegan) {
        return (root, query, cb) -> {
            if (vegan == null)
                return null;
            return cb.equal(root.get("vegan"), vegan);
        };
    }

    public static Specification<Cake> isGlutenFree(Boolean glutenFree) {
        return (root, query, cb) -> {
            if (glutenFree == null)
                return null;
            return cb.equal(root.get("glutenFree"), glutenFree);
        };
    }

    public static Specification<Cake> isSugarFree(Boolean sugarFree) {
        return (root, query, cb) -> {
            if (sugarFree == null)
                return null;
            return cb.equal(root.get("sugarFree"), sugarFree);
        };
    }

    public static Specification<Cake> priceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
        return (root, query, cb) -> {
            if (minPrice == null && maxPrice == null)
                return null;
            if (minPrice != null && maxPrice != null) {
                return cb.between(root.get("basePrice"), minPrice, maxPrice);
            } else if (minPrice != null) {
                return cb.greaterThanOrEqualTo(root.get("basePrice"), minPrice);
            } else {
                return cb.lessThanOrEqualTo(root.get("basePrice"), maxPrice);
            }
        };
    }

    public static Specification<Cake> ratingGreaterThan(Double minRating) {
        return (root, query, cb) -> {
            if (minRating == null)
                return null;
            return cb.greaterThanOrEqualTo(root.get("averageRating"), minRating);
        };
    }

    public static Specification<Cake> nameContains(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isEmpty())
                return null;
            return cb.like(cb.lower(root.get("name")), "%" + keyword.toLowerCase() + "%");
        };
    }

    public static Specification<Cake> searchByKeyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isEmpty())
                return null;
            String pattern = "%" + keyword.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern),
                    cb.like(cb.lower(root.get("sku")), pattern));
        };
    }
}
