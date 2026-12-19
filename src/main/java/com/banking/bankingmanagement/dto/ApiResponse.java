package com.banking.bankingmanagement.dto;

public class ApiResponse<T> {

    private String status; // "SUCCESS", "FAIL", or "ERROR"
    private String message;
    private T result; // Holds data payload (Token, balance, statements, etc.)

    private ApiResponse(String status, String message, T result) {
        this.status = status;
        this.message = message;
        this.result = result;
    }

    // 1. Success with result data
    public static <T> ApiResponse<T> success(String message, T result) {
        return new ApiResponse<>("SUCCESS", message, result);
    }

    // 2. Success without result data (e.g., Logout, OTP sent)
    public static <T> ApiResponse<T> success(String message) {
        return new ApiResponse<>("SUCCESS", message, null);
    }

    // 3. Business Failures (e.g., Invalid OTP, insufficient balance, wrong password) -> FAIL
    public static <T> ApiResponse<Void> fail(String message) {
        return new ApiResponse<>("FAIL", message, null);
    }

    // 4. Unexpected System Crashes -> ERROR
    public static <T> ApiResponse<Void> error(String message) {
        return new ApiResponse<>("ERROR", message, null);
    }

    // Getters and Setters
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public T getResult() { return result; }
    public void setResult(T result) { this.result = result; }
}