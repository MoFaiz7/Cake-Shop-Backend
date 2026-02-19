package com.cakeshop.service.impl;

import com.cakeshop.dto.request.LoginRequest;
import com.cakeshop.dto.request.OtpRequest;
import com.cakeshop.dto.request.RegisterRequest;
import com.cakeshop.dto.request.VerifyOtpRequest;
import com.cakeshop.dto.response.AuthResponse;
import com.cakeshop.dto.response.UserResponse;
import com.cakeshop.entity.EmailOtp;
import com.cakeshop.entity.User;
import com.cakeshop.enums.UserRole;
import com.cakeshop.exception.BadRequestException;
import com.cakeshop.exception.ResourceNotFoundException;
import com.cakeshop.mapper.UserMapper;
import com.cakeshop.repository.EmailOtpRepository;
import com.cakeshop.repository.UserRepository;
import com.cakeshop.security.JwtTokenProvider;
import com.cakeshop.service.AuthService;
import com.cakeshop.service.RefreshTokenService;
import com.cakeshop.service.TokenDenyListService;
import com.cakeshop.service.notification.CakeshopNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final EmailOtpRepository emailOtpRepository;
    private final CakeshopNotificationService notificationService;
    private final RefreshTokenService refreshTokenService;
    private final TokenDenyListService tokenDenyListService;

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            // Check if user exists but is not verified
            User existingUser = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new BadRequestException("Email already registered"));

            if (!existingUser.isEnabled()) {
                // Resend OTP for unverified user
                sendOtpEmail(existingUser);
                return AuthResponse.builder()
                        .message("Account exists but not verified. A new OTP has been sent to your email.")
                        .build();
            }
            throw new BadRequestException("Email already registered");
        }

        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.CUSTOMER);
        user.setEnabled(false); // User must verify OTP first
        user = userRepository.save(user);

        // Send OTP email
        sendOtpEmail(user);

        return AuthResponse.builder()
                .message("Registration successful. Please check your email for the OTP to verify your account.")
                .build();
    }

    @Override
    public AuthResponse verifyEmailOtp(VerifyOtpRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.getEmail()));

        EmailOtp emailOtp = emailOtpRepository.findByUser(user)
                .orElseThrow(() -> new BadRequestException("No OTP found for this user. Please request a new one."));

        // Check expiry
        if (emailOtp.getExpiryDate().isBefore(Instant.now())) {
            emailOtpRepository.delete(emailOtp);
            throw new BadRequestException("OTP has expired. Please request a new one.");
        }

        // Check OTP match
        if (!emailOtp.getOtp().equals(request.getOtp())) {
            throw new BadRequestException("Invalid OTP.");
        }

        // Verify user
        user.setEnabled(true);
        userRepository.save(user);
        emailOtpRepository.delete(emailOtp);

        log.info("User {} verified successfully", user.getEmail());

        // Generate tokens
        return buildAuthResponse(user);
    }

    @Override
    public void requestOtp(OtpRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.getEmail()));

        sendOtpEmail(user);
        log.info("OTP sent to {}", user.getEmail());
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.getEmail()));

            String accessToken = jwtTokenProvider.generateAccessToken(authentication);
            String refreshToken = jwtTokenProvider.generateRefreshToken(user.getEmail());

            return AuthResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtTokenProvider.getJwtExpiration())
                    .user(userMapper.toResponse(user))
                    .build();

        } catch (DisabledException e) {
            // User is not verified, send new OTP
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.getEmail()));
            sendOtpEmail(user);
            throw new BadRequestException("Account not verified. A new OTP has been sent to your email.");
        }
    }

    @Override
    public AuthResponse refreshToken(String refreshTokenStr) {
        // Find the refresh token in DB
        com.cakeshop.entity.RefreshToken storedToken = refreshTokenService.findByToken(refreshTokenStr)
                .orElseThrow(() -> new BadRequestException("Invalid refresh token"));

        // Verify it's not expired
        refreshTokenService.verifyExpiration(storedToken);

        User user = storedToken.getUser();
        if (!user.isEnabled()) {
            throw new BadRequestException("Account not verified");
        }

        // Generate new access token
        String newAccessToken = jwtTokenProvider.generateAccessToken(user.getEmail());

        // Create new refresh token (rotates the token)
        com.cakeshop.entity.RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user.getEmail());

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken.getToken())
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getJwtExpiration())
                .user(userMapper.toResponse(user))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return userMapper.toResponse(user);
    }

    @Override
    public void logout(String token) {
        // Remove "Bearer " prefix if present
        String jwt = token.startsWith("Bearer ") ? token.substring(7) : token;

        try {
            String jti = jwtTokenProvider.getJtiFromToken(jwt);
            java.time.Instant expiry = jwtTokenProvider.getExpirationFromToken(jwt);
            String email = jwtTokenProvider.getEmailFromToken(jwt);

            // Add token to deny list
            tokenDenyListService.denyToken(jti, expiry);

            // Delete refresh token for this user
            refreshTokenService.deleteByEmail(email);

            log.info("User {} logged out successfully", email);
        } catch (Exception e) {
            log.error("Error during logout: {}", e.getMessage());
        }
    }

    // ============================
    // Private Helper Methods
    // ============================

    private void sendOtpEmail(User user) {
        // Generate 6-digit OTP
        String otp = String.format("%06d", new Random().nextInt(1000000));

        // Delete existing OTP if any
        emailOtpRepository.findByUser(user).ifPresent(emailOtpRepository::delete);

        // Create new OTP with 10-minute expiry
        EmailOtp emailOtp = EmailOtp.builder()
                .user(user)
                .otp(otp)
                .expiryDate(Instant.now().plusSeconds(600))
                .build();
        emailOtpRepository.save(emailOtp);

        // Send via notification service
        notificationService.sendOtp(user, otp);
        log.info("OTP email sent to {}", user.getEmail());
    }

    private AuthResponse buildAuthResponse(User user) {
        String accessToken = jwtTokenProvider.generateAccessToken(user.getEmail());

        // Create database-persisted refresh token
        com.cakeshop.entity.RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getEmail());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getJwtExpiration())
                .user(userMapper.toResponse(user))
                .build();
    }
}
