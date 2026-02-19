package com.cakeshop.repository;

import com.cakeshop.entity.CustomCakeConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for CustomCakeConfig entity.
 */
@Repository
public interface CustomCakeConfigRepository extends JpaRepository<CustomCakeConfig, Long> {

    // Could be used if we want to track who created configs (add createdByUserId
    // field)
    // List<CustomCakeConfig> findByCreatedByUserId(Long userId);
}
