package com.banking.bankingmanagement.service;

import com.banking.bankingmanagement.dto.OtpVerificationRequest;
import com.banking.bankingmanagement.dto.SignupRequest;
import com.banking.bankingmanagement.model.AccountType;
import com.banking.bankingmanagement.model.User;
import com.banking.bankingmanagement.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private SignupRequest signupRequest;
    private User mockUser;

    @BeforeEach
    void setUp() {
        signupRequest = new SignupRequest();
        signupRequest.setUsername("samaira");
        signupRequest.setPassword("Samaira@123");
        signupRequest.setEmail("samaira@gmail.com");
        signupRequest.setContactNo("8468945747");
        signupRequest.setFullName("Samaira Singh");
        signupRequest.setDateOfBirth(LocalDate.of(2003, 7, 9));
        signupRequest.setAccountType(AccountType.SAVINGS);
        signupRequest.setRole("ROLE_USER");

        mockUser = new User();
        mockUser.setUsername("samaira");
        mockUser.setEmail("samaira@gmail.com");
        mockUser.setEmailOtp("123456");
        mockUser.setPhoneOtp("654321");
        mockUser.setOtpGeneratedTime(LocalDateTime.now());
    }

    @Test
    void initiateSignup_Success() {
        when(userRepository.existsByUsername("samaira")).thenReturn(false);
        when(userRepository.existsByEmail("samaira@gmail.com")).thenReturn(false);
        when(passwordEncoder.encode("Samaira@123")).thenReturn("encodedPassword123");
        when(userRepository.save(any(User.class))).thenReturn(mockUser);

        String result = userService.initiateSignup(signupRequest);

        assertNotNull(result);
        assertTrue(result.contains("OTPs sent successfully"));
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void initiateSignup_UsernameAlreadyTaken_ThrowsException() {
        when(userRepository.existsByUsername("samaira")).thenReturn(true);

        assertThrows(RuntimeException.class, () -> userService.initiateSignup(signupRequest));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void initiateSignup_EmailAlreadyRegistered_ThrowsException() {
        when(userRepository.existsByUsername("samaira")).thenReturn(false);
        when(userRepository.existsByEmail("samaira@gmail.com")).thenReturn(true);

        assertThrows(RuntimeException.class, () -> userService.initiateSignup(signupRequest));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void verifyOtps_Success() {
        OtpVerificationRequest otpRequest = new OtpVerificationRequest();
        otpRequest.setEmail("samaira@gmail.com");
        otpRequest.setEmailOtp("123456");
        otpRequest.setPhoneOtp("654321");

        when(userRepository.findByEmail("samaira@gmail.com")).thenReturn(Optional.of(mockUser));
        when(userRepository.save(any(User.class))).thenReturn(mockUser);

        boolean verified = userService.verifyOtps(otpRequest);

        assertTrue(verified);
        assertTrue(mockUser.isEmailVerified());
        assertTrue(mockUser.isPhoneVerified());
        assertNotNull(mockUser.getAccountNumber());
        verify(userRepository, times(1)).save(mockUser);
    }

    @Test
    void verifyOtps_ExpiredOtp_ThrowsException() {
        mockUser.setOtpGeneratedTime(LocalDateTime.now().minusMinutes(10)); // Expired (past 5 min window)
        
        OtpVerificationRequest otpRequest = new OtpVerificationRequest();
        otpRequest.setEmail("samaira@gmail.com");
        otpRequest.setEmailOtp("123456");
        otpRequest.setPhoneOtp("654321");

        when(userRepository.findByEmail("samaira@gmail.com")).thenReturn(Optional.of(mockUser));

        assertThrows(RuntimeException.class, () -> userService.verifyOtps(otpRequest));
    }

    @Test
    void verifyOtps_InvalidOtp_ThrowsException() {
        OtpVerificationRequest otpRequest = new OtpVerificationRequest();
        otpRequest.setEmail("samaira@gmail.com");
        otpRequest.setEmailOtp("999999"); // Wrong OTP
        otpRequest.setPhoneOtp("654321");

        when(userRepository.findByEmail("samaira@gmail.com")).thenReturn(Optional.of(mockUser));

        assertThrows(RuntimeException.class, () -> userService.verifyOtps(otpRequest));
    }
}