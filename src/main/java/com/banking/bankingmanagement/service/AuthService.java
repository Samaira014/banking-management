package com.banking.bankingmanagement.service;

import com.banking.bankingmanagement.dto.AuthResponse;
import com.banking.bankingmanagement.dto.LoginRequest;
import com.banking.bankingmanagement.model.User;
import com.banking.bankingmanagement.repository.UserRepository;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Slf4j
@Service
public class AuthService {

    private static final String REFRESH_PREFIX   = "auth:refresh:";
    private static final String BLACKLIST_PREFIX = "auth:blacklist:";

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final StringRedisTemplate redis;

    public AuthService(UserRepository userRepository, JwtService jwtService,
                       StringRedisTemplate redis) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.redis = redis;
    }

    // ---------- LOGIN ----------
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        // NOTE: plain-text comparison kept from your code. Switch to BCrypt before production.
        if (user.getPassword() == null || !user.getPassword().equals(request.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }
        if (request.getRole() != null && !request.getRole().equals(user.getRole())) {
            throw new BadCredentialsException("Invalid username or password");
        }

        return issueTokens(user.getUsername(), user.getRole());
    }

    // ---------- REFRESH (with rotation) ----------
    public AuthResponse refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BadCredentialsException("Refresh token is required");
        }

        String username;
        try {
            if (!jwtService.isRefreshToken(refreshToken)) {
                throw new BadCredentialsException("Invalid refresh token");
            }
            username = jwtService.extractUsername(refreshToken);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BadCredentialsException("Invalid or expired refresh token");
        }

        String stored = redis.opsForValue().get(REFRESH_PREFIX + username);
        if (!refreshToken.equals(stored)) {
            throw new BadCredentialsException("Refresh token revoked or already used");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("User no longer exists"));

        log.info("Token refreshed for user: {}", username);
        return issueTokens(user.getUsername(), user.getRole()); // rotates refresh token
    }

    // ---------- LOGOUT ----------
    public void logout(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new BadCredentialsException("Invalid or missing Authorization header");
        }
        String token = authHeader.substring(7);

        String username;
        long remaining = 0;
        try {
            username = jwtService.extractUsername(token);
            remaining = jwtService.remainingMillis(token);
        } catch (ExpiredJwtException ex) {
            username = ex.getClaims().getSubject(); // already expired, just kill refresh token
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BadCredentialsException("Invalid token");
        }

        // Revoke refresh token
        redis.delete(REFRESH_PREFIX + username);

        // Blacklist the access token until it would have expired anyway
        if (remaining > 0) {
            redis.opsForValue().set(BLACKLIST_PREFIX + token, "1", Duration.ofMillis(remaining));
        }
        log.info("Logout successful for user: {}", username);
    }

    public boolean isBlacklisted(String accessToken) {
        return Boolean.TRUE.equals(redis.hasKey(BLACKLIST_PREFIX + accessToken));
    }

    // ---------- helper ----------
    private AuthResponse issueTokens(String username, String role) {
        String access  = jwtService.generateAccessToken(username, role);
        String refresh = jwtService.generateRefreshToken(username);

        redis.opsForValue().set(REFRESH_PREFIX + username, refresh,
                Duration.ofMillis(jwtService.getRefreshExpiration()));

        return new AuthResponse(access, refresh);
    }
}