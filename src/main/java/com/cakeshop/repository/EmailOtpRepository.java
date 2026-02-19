package com.cakeshop.repository;

import com.cakeshop.entity.EmailOtp;
import com.cakeshop.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EmailOtpRepository extends JpaRepository<EmailOtp, UUID> {

    Optional<EmailOtp> findByUser(User user);

    Optional<EmailOtp> findByOtpAndUser_Email(String otp, String email);

    void deleteByExpiryDateBefore(java.time.Instant now);
}
