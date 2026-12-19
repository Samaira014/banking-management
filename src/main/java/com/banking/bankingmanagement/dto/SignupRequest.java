package com.banking.bankingmanagement.dto;

import com.banking.bankingmanagement.model.AccountType;
import java.time.LocalDate;

public class SignupRequest {
    private String username;
    private String password;
    private String email;
    private String contactNo;
    private String fullName;
    private LocalDate dateOfBirth;
    private AccountType accountType;
    private String role; // e.g., ROLE_USER or ROLE_ADMIN

    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getContactNo() { return contactNo; }
    public void setContactNo(String contactNo) { this.contactNo = contactNo; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public AccountType getAccountType() { return accountType; }
    public void setAccountType(AccountType accountType) { this.accountType = accountType; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}