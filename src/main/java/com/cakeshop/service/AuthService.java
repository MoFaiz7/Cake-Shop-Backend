package com.cakeshop.service;

import com.cakeshop.dto.request.LoginRequest;
import com.cakeshop.dto.request.OtpRequest;
import com.cakeshop.dto.request.RegisterRequest;
import com.cakeshop.dto.request.VerifyOtpRequest;
import com.cakeshop.dto.response.AuthResponse;
import com.cakeshop.dto.response.UserResponse;

public interface AuthService {

    /**
     * Register a new user. User will be disabled until OTP is verified.
     */
    AuthResponse register(RegisterRequest request);

    /**
     * Verify email OTP and enable user account.
     */
    AuthResponse verifyEmailOtp(VerifyOtpRequest request);

    /**
     * Request a new OTP for existing user.
     */
    void requestOtp(OtpRequest request);

    /**
     * Login with email and password.
     */
    AuthResponse login(LoginRequest request);

    /**
     * Refresh access token using refresh token.
     */
    AuthResponse refreshToken(String refreshToken);

    /**
     * Get current authenticated user details.
     */
    UserResponse getCurrentUser(String email);

    /**
     * Logout user (invalidate token).
     */
    void logout(String token);
}
