package com.banking.bankingmanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDTO {
    private int id;
    private String username;
    private String password; // Note: Security ke liye password response mein bhejna recommend nahi hota, par agar aapko chahiye toh rakh sakte hain
    private String refreshToken;
    private String role;
}