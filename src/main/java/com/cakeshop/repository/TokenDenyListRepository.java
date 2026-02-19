package com.cakeshop.repository;

import com.cakeshop.entity.TokenDenyList;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

public interface TokenDenyListRepository extends JpaRepository<TokenDenyList, Long> {
    boolean existsByJti(String jti);

    void deleteByExpiryDateBefore(Instant now);
}
