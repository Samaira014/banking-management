package com.banking.bankingmanagement.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    // --- New Banking & Contact Fields ---
    @Column(unique = true, nullable = false)
    private String email;

    @Column(unique = true, nullable = false)
    private String contactNo;

    // OTP & Verification Fields
    private String emailOtp;
    private String phoneOtp;
    private LocalDateTime otpGeneratedTime;
    
    @Column(nullable = false)
    private boolean emailVerified = false;
    
    @Column(nullable = false)
    private boolean phoneVerified = false;

    // KYC & Banking Details
    private String fullName;
    private LocalDate dateOfBirth;
    
    @Enumerated(EnumType.STRING) // Saves it as "SAVINGS" or "CURRENT" in PostgreSQL database text format
    private AccountType accountType; // e.g., SAVINGS, CURRENT
    
    @Column(unique = true)
    private String accountNumber; // Auto-generated unique bank account number

    @Column(length = 500)
    private String refreshToken;
    
    private String role; // e.g., "ROLE_USER"
    
    @Column(name = "kyc_document_path")
    private String kycDocumentPath;

    @Column(name = "kyc_verified")
    private boolean kycVerified = false;

    // Add getters and setters for these fields
    
    @Column(nullable = false)
    private BigDecimal balance = BigDecimal.valueOf(1000.00);

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
    
    @Override
    @JsonIgnore
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role));
    }

    @Override
    @JsonIgnore
    public boolean isAccountNonExpired() { return true; }
    
    @Override
    @JsonIgnore
    public boolean isAccountNonLocked() { return true; }
    
    @Override
    @JsonIgnore
    public boolean isCredentialsNonExpired() { return true; }
    
    @Override
    @JsonIgnore
    public boolean isEnabled() { return true; }
}