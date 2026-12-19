package com.banking.bankingmanagement.dto;

import lombok.Data;

@Data
public class OtpVerificationRequest {
    private String email;
    private String emailOtp;
    private String phoneOtp;
}