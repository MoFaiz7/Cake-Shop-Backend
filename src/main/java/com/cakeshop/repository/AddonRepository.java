package com.cakeshop.repository;

import com.cakeshop.entity.Addon;
import com.cakeshop.enums.AddonCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AddonRepository extends JpaRepository<Addon, Long> {

    List<Addon> findByActiveTrue();

    List<Addon> findByCategory(AddonCategory category);

    List<Addon> findByCategoryAndActiveTrue(AddonCategory category);
}
