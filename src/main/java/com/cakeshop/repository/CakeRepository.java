package com.cakeshop.repository;

import com.cakeshop.entity.Cake;
import com.cakeshop.entity.Category;
import com.cakeshop.entity.Flavor;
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
public interface CakeRepository extends JpaRepository<Cake, Long>, JpaSpecificationExecutor<Cake> {

    Optional<Cake> findBySku(String sku);

    boolean existsBySku(String sku);

    Page<Cake> findByActiveTrue(Pageable pageable);

    Page<Cake> findByCategoryAndActiveTrue(Category category, Pageable pageable);

    Page<Cake> findByPrimaryFlavorAndActiveTrue(Flavor flavor, Pageable pageable);

    @Query("SELECT c FROM Cake c JOIN c.occasions o WHERE o.id = :occasionId AND c.active = true")
    Page<Cake> findByOccasionIdAndActiveTrue(@Param("occasionId") Long occasionId, Pageable pageable);

    @Query("SELECT c FROM Cake c WHERE c.active = true AND (LOWER(c.name) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(c.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Cake> searchByNameOrDescription(@Param("query") String query, Pageable pageable);

    @Query("SELECT c FROM Cake c WHERE c.active = true ORDER BY c.averageRating DESC")
    List<Cake> findTopRatedCakes(Pageable pageable);

    Page<Cake> findByEgglessAndActiveTrue(boolean eggless, Pageable pageable);

    Page<Cake> findByVeganAndActiveTrue(boolean vegan, Pageable pageable);
}
