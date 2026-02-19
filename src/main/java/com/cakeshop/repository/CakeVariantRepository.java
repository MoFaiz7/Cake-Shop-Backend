package com.cakeshop.repository;

import com.cakeshop.entity.CakeVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CakeVariantRepository extends JpaRepository<CakeVariant, Long> {

    List<CakeVariant> findByCakeId(Long cakeId);
}
