package com.banking.bankingmanagement.service;

import com.banking.bankingmanagement.dto.AuthResponse;
import com.banking.bankingmanagement.dto.LoginRequest;
import com.banking.bankingmanagement.model.User;
import com.banking.bankingmanagement.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.authentication.BadCredentialsException;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private JwtService jwtService;
    @Mock private StringRedisTemplate redis;
    @Mock private ValueOperations<String, String> valueOps;

    @InjectMocks
    private AuthService authService;

    private User mockUser;

    @BeforeEach
    void setUp() {
        mockUser = new User();
        mockUser.setUsername("samaira");
        mockUser.setPassword("encodedPassword123");
        mockUser.setRole("ROLE_USER");
        mockUser.setEmail("samaira@gmail.com");
    }

    @Test
    void login_Success() {
        LoginRequest request = new LoginRequest();
        request.setUsername("samaira");
        request.setPassword("encodedPassword123");

        when(userRepository.findByUsername("samaira")).thenReturn(Optional.of(mockUser));
        when(jwtService.generateAccessToken("samaira", "ROLE_USER")).thenReturn("mock-access-token");
        when(jwtService.generateRefreshToken("samaira")).thenReturn("mock-refresh-token");
        when(jwtService.getRefreshExpiration()).thenReturn(604800000L);
        when(redis.opsForValue()).thenReturn(valueOps);

        AuthResponse response = authService.login(request);

        assertEquals("mock-access-token", response.accessToken());
        assertEquals("mock-refresh-token", response.refreshToken());
        assertEquals("Bearer", response.tokenType());
        verify(valueOps).set(eq("auth:refresh:samaira"), eq("mock-refresh-token"), any(Duration.class));
    }

    @Test
    void login_UserNotFound_ThrowsException() {
        LoginRequest request = new LoginRequest();
        request.setUsername("unknown");
        request.setPassword("password");

        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(BadCredentialsException.class, () -> authService.login(request));
        verifyNoInteractions(redis);
    }

    @Test
    void login_WrongPassword_ThrowsException() {
        LoginRequest request = new LoginRequest();
        request.setUsername("samaira");
        request.setPassword("WrongPassword");

        when(userRepository.findByUsername("samaira")).thenReturn(Optional.of(mockUser));

        assertThrows(BadCredentialsException.class, () -> authService.login(request));
        verifyNoInteractions(redis);
    }

    @Test
    void logout_Success() {
        when(jwtService.extractUsername("mock-jwt-token")).thenReturn("samaira");
        when(jwtService.remainingMillis("mock-jwt-token")).thenReturn(60000L);
        when(redis.opsForValue()).thenReturn(valueOps);

        authService.logout("Bearer mock-jwt-token");

        verify(redis).delete("auth:refresh:samaira");
        verify(valueOps).set(eq("auth:blacklist:mock-jwt-token"), eq("1"), any(Duration.class));
    }

    @Test
    void logout_InvalidHeader_ThrowsException() {
        assertThrows(BadCredentialsException.class, () -> authService.logout("garbage"));
    }

    @Test
    void refresh_Success() {
        when(jwtService.isRefreshToken("old-refresh")).thenReturn(true);
        when(jwtService.extractUsername("old-refresh")).thenReturn("samaira");
        when(redis.opsForValue()).thenReturn(valueOps);
        when(valueOps.get("auth:refresh:samaira")).thenReturn("old-refresh");
        when(userRepository.findByUsername("samaira")).thenReturn(Optional.of(mockUser));
        when(jwtService.generateAccessToken("samaira", "ROLE_USER")).thenReturn("new-access");
        when(jwtService.generateRefreshToken("samaira")).thenReturn("new-refresh");
        when(jwtService.getRefreshExpiration()).thenReturn(604800000L);

        AuthResponse response = authService.refresh("old-refresh");

        assertEquals("new-access", response.accessToken());
        assertEquals("new-refresh", response.refreshToken());
        verify(valueOps).set(eq("auth:refresh:samaira"), eq("new-refresh"), any(Duration.class));
    }

    @Test
    void refresh_TokenNotInRedis_ThrowsException() {
        when(jwtService.isRefreshToken("stolen")).thenReturn(true);
        when(jwtService.extractUsername("stolen")).thenReturn("samaira");
        when(redis.opsForValue()).thenReturn(valueOps);
        when(valueOps.get("auth:refresh:samaira")).thenReturn("different-token");

        assertThrows(BadCredentialsException.class, () -> authService.refresh("stolen"));
    }
}