package com.cakeshop.repository;

import com.cakeshop.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long>, JpaSpecificationExecutor<Review> {

    Page<Review> findByCakeIdAndApprovedTrue(Long cakeId, Pageable pageable);

    List<Review> findByUserId(Long userId);

    Optional<Review> findByUserIdAndCakeId(Long userId, Long cakeId);

    Optional<Review> findByUserIdAndOrderId(Long userId, Long orderId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.cake.id = :cakeId AND r.approved = true")
    Double calculateAverageRating(@Param("cakeId") Long cakeId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.cake.id = :cakeId AND r.approved = true")
    Integer countApprovedReviews(@Param("cakeId") Long cakeId);
}
