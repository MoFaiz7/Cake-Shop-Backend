package com.cakeshop.config;

import com.cakeshop.repository.EmailOtpRepository;
import com.cakeshop.repository.TokenDenyListRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Scheduled task to clean up expired tokens and OTPs from the database.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@EnableScheduling
public class TokenCleanupTask {

    private final TokenDenyListRepository tokenDenyListRepository;
    private final EmailOtpRepository emailOtpRepository;

    /**
     * Runs at midnight every day to purge expired denied tokens.
     */
    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional
    public void purgeExpiredTokens() {
        log.info("Running scheduled task to purge expired denied tokens.");
        tokenDenyListRepository.deleteByExpiryDateBefore(Instant.now());
        log.info("Expired denied tokens purged successfully.");
    }

    /**
     * Runs every hour to purge expired OTPs.
     */
    @Scheduled(cron = "0 0 * * * ?")
    @Transactional
    public void purgeExpiredOtps() {
        log.info("Running scheduled task to purge expired OTPs.");
        emailOtpRepository.deleteByExpiryDateBefore(Instant.now());
        log.info("Expired OTPs purged successfully.");
    }
}
