package com.cakeshop.service;

import com.cakeshop.entity.TokenDenyList;
import com.cakeshop.repository.TokenDenyListRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class TokenDenyListService {

    private final TokenDenyListRepository tokenDenyListRepository;

    /**
     * Add a token's JTI to the deny list.
     * 
     * @param jti        The JWT ID (unique identifier)
     * @param expiryDate When the original token expires (for cleanup)
     */
    @Transactional
    public void denyToken(String jti, Instant expiryDate) {
        if (!tokenDenyListRepository.existsByJti(jti)) {
            TokenDenyList deniedToken = TokenDenyList.builder()
                    .jti(jti)
                    .expiryDate(expiryDate)
                    .build();
            tokenDenyListRepository.save(deniedToken);
            log.info("Token {} added to deny list", jti);
        }
    }

    /**
     * Check if a token's JTI is in the deny list.
     */
    public boolean isTokenDenied(String jti) {
        return tokenDenyListRepository.existsByJti(jti);
    }
}
