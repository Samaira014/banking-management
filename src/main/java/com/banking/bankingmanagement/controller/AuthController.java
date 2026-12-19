package com.banking.bankingmanagement.controller;
import com.banking.bankingmanagement.dto.AuthResponse;
import com.banking.bankingmanagement.dto.RefreshTokenRequest;
import com.banking.bankingmanagement.dto.ApiResponse;
import com.banking.bankingmanagement.dto.ForgotPasswordRequest;
import com.banking.bankingmanagement.dto.LoginRequest;
import com.banking.bankingmanagement.dto.OtpVerificationRequest;
import com.banking.bankingmanagement.dto.ResetPasswordRequest;
import com.banking.bankingmanagement.dto.SignupRequest;
import com.banking.bankingmanagement.service.AuthService;
import com.banking.bankingmanagement.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Login successful", authService.login(request)));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Token refreshed", authService.refresh(request.refreshToken())));
    }

    @PostMapping("/initiate-signup")
    public ResponseEntity<ApiResponse<Void>> initiateSignup(@RequestBody SignupRequest request) {
        String message = userService.initiateSignup(request);
        return ResponseEntity.ok(ApiResponse.success(message));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<Void>> verifyOtp(@RequestBody OtpVerificationRequest request) {
        userService.verifyOtps(request);
        return ResponseEntity.ok(ApiResponse.success("OTP verified successfully! Account created with a unique account number."));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logoutUser(@RequestHeader("Authorization") String authHeader) {
        authService.logout(authHeader);
        return ResponseEntity.ok(ApiResponse.success("Successfully logged out. Token has been revoked."));
    }
    
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        String responseMessage = userService.initiatePasswordReset(request);
        return ResponseEntity.ok(ApiResponse.success(responseMessage));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@RequestBody ResetPasswordRequest request) {
        String responseMessage = userService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.success(responseMessage));
    }
}