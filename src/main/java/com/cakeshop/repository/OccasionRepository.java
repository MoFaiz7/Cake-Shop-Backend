package com.cakeshop.repository;

import com.cakeshop.entity.Occasion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OccasionRepository extends JpaRepository<Occasion, Long> {

    Optional<Occasion> findByName(String name);

    List<Occasion> findByActiveTrue();

    boolean existsByName(String name);
}
