package com.banking.bankingmanagement.service;

import com.banking.bankingmanagement.dto.ForgotPasswordRequest;
import com.banking.bankingmanagement.dto.OtpVerificationRequest;
import com.banking.bankingmanagement.dto.ResetPasswordRequest;
import com.banking.bankingmanagement.dto.SignupRequest;
import com.banking.bankingmanagement.model.User;
import com.banking.bankingmanagement.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Slf4j
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProcedureService procedureService;

    // Step 1: Initiate Signup & Generate OTPs
    public String initiateSignup(SignupRequest request) {
        log.info("INITIATE SIGNUP: Processing registration request for username: '{}', email: '{}'",
                request.getUsername(), request.getEmail());

        if (userRepository.existsByUsername(request.getUsername())) {
            log.warn("SIGNUP FAILED: Username is already taken -> '{}'", request.getUsername());
            throw new RuntimeException("Username is already taken!");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("SIGNUP FAILED: Email is already registered -> '{}'", request.getEmail());
            throw new RuntimeException("Email is already registered!");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setEmail(request.getEmail());
        user.setContactNo(request.getContactNo());
        user.setFullName(request.getFullName());
        user.setDateOfBirth(request.getDateOfBirth());
        user.setAccountType(request.getAccountType());
        user.setRole(request.getRole() != null ? request.getRole() : "ROLE_USER");

        // Generate 6-digit random OTPs
        String emailOtp = String.format("%06d", new Random().nextInt(999999));
        String phoneOtp = String.format("%06d", new Random().nextInt(999999));

        user.setEmailOtp(emailOtp);
        user.setPhoneOtp(phoneOtp);
        user.setOtpGeneratedTime(LocalDateTime.now());

        user.setEmailVerified(false);
        user.setPhoneVerified(false);

        userRepository.save(user);
        log.info("SIGNUP SUCCESS: User '{}' saved successfully with pending verification flags.", user.getUsername());

        // Mock output for console testing (Replace with JavaMailSender & SMS Gateway later)
        System.out.println("--- MOCK OTP ---");
        System.out.println("Email OTP for " + request.getEmail() + ": " + emailOtp);
        System.out.println("Phone OTP for " + request.getContactNo() + ": " + phoneOtp);
        System.out.println("----------------");

        log.debug("Generated mock OTPs for email: {} and phone: {}", request.getEmail(), request.getContactNo());

        return "OTPs sent successfully to your email and phone.";
    }

    // Step 2: Verify OTPs & Create Account Number
    public boolean verifyOtps(OtpVerificationRequest request) {
        log.info("VERIFY OTP: Attempting verification for email: '{}'", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.warn("VERIFICATION FAILED: User not found with email -> '{}'", request.getEmail());
                    return new RuntimeException("User not found with email: " + request.getEmail());
                });

        // Check if OTP has expired (5-minute window)
        if (user.getOtpGeneratedTime() == null ||
            user.getOtpGeneratedTime().plusMinutes(5).isBefore(LocalDateTime.now())) {
            log.warn("VERIFICATION FAILED: OTP expired for user -> '{}'. Generated at: {}",
                    user.getEmail(), user.getOtpGeneratedTime());
            throw new RuntimeException("OTP has expired. Please request a new one.");
        }

        // Validate both Email and Phone OTPs
        if (user.getEmailOtp() != null && user.getEmailOtp().equals(request.getEmailOtp()) &&
            user.getPhoneOtp() != null && user.getPhoneOtp().equals(request.getPhoneOtp())) {

            user.setEmailVerified(true);
            user.setPhoneVerified(true);

            // Clear OTP fields after successful verification for security
            user.setEmailOtp(null);
            user.setPhoneOtp(null);
            user.setOtpGeneratedTime(null);

            // Generate a unique 10-digit bank account number upon successful verification
            String accountNumber = "ACC" + (1000000000L + new Random().nextLong(9000000000L));
            user.setAccountNumber(accountNumber);

            userRepository.save(user);

            log.info("OTP VERIFIED SUCCESSFULLY: Account created and assigned Account Number '{}' for user '{}'",
                    accountNumber, user.getUsername());

            return true;
        }

        log.warn("VERIFICATION FAILED: Invalid Email or Phone OTP provided for user -> '{}'", request.getEmail());
        throw new RuntimeException("Invalid Email or Phone OTP.");
    }

    // Step 2: Verify OTP & Reset Password via Stored Procedure
    public String resetPassword(ResetPasswordRequest request) {
        log.info("PASSWORD RESET EXECUTION: Attempting password update for email: '{}'", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.warn("PASSWORD RESET FAILED: User not found with email -> '{}'", request.getEmail());
                    return new RuntimeException("User not found with email: " + request.getEmail());
                });

        // Check if OTP has expired (5-minute window)
        if (user.getOtpGeneratedTime() == null ||
            user.getOtpGeneratedTime().plusMinutes(5).isBefore(LocalDateTime.now())) {
            log.warn("PASSWORD RESET FAILED: OTP expired for user -> '{}'", user.getEmail());
            throw new RuntimeException("OTP has expired. Please request a new one.");
        }

        // Validate OTP
        if (user.getEmailOtp() != null && user.getEmailOtp().equals(request.getOtp())) {

            // Execute the PostgreSQL Stored Procedure with plain password
            procedureService.resetPasswordViaProcedure(request.getEmail(), request.getNewPassword());

            log.info("PASSWORD RESET SUCCESS: Password successfully updated via procedure for user '{}'", user.getUsername());
            return "Password has been reset successfully.";
        }

        log.warn("PASSWORD RESET FAILED: Invalid OTP provided for user -> '{}'", request.getEmail());
        throw new RuntimeException("Invalid OTP provided.");
    }

    // Step 1: Initiate Password Reset & Generate OTP
    public String initiatePasswordReset(ForgotPasswordRequest request) {
        log.info("PASSWORD RESET INITIATED: Request received for email: '{}'", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.warn("PASSWORD RESET FAILED: User not found with email -> '{}'", request.getEmail());
                    return new RuntimeException("User not found with email: " + request.getEmail());
                });

        // Generate 6-digit random OTP
        String resetOtp = String.format("%06d", new Random().nextInt(999999));

        user.setEmailOtp(resetOtp);
        user.setOtpGeneratedTime(LocalDateTime.now());
        userRepository.save(user);

        log.info("PASSWORD RESET OTP GENERATED: OTP created for user '{}'", user.getUsername());

        // Mock output for console testing (Replace with JavaMailSender later)
        System.out.println("--- PASSWORD RESET OTP ---");
        System.out.println("Reset OTP for " + request.getEmail() + ": " + resetOtp);
        System.out.println("--------------------------");

        return "Password reset OTP sent successfully to your email.";
    }
}