package com.banking.bankingmanagement.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class ProcedureService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Call the PostgreSQL stored procedure
    @Transactional
    public void updateUserRole(int userId, String newRole) {
        log.info("PROCEDURE EXECUTION: Initiating 'update_user_role' for User ID: '{}', New Role: '{}'", userId, newRole);

        try {
            String sql = "CALL update_user_role(?, ?)";
            jdbcTemplate.update(sql, userId, newRole);
            
            log.info("PROCEDURE SUCCESS: Role successfully updated to '{}' for User ID: '{}'", newRole, userId);

        } catch (Exception e) {
            log.error("PROCEDURE FAILED: Error executing 'update_user_role' for User ID: {}. Reason: {}", userId, e.getMessage(), e);
            
            // Re-throw as RuntimeException so Spring rolls back the transaction 
            // and your GlobalExceptionHandler catches it as a "FAIL" response.
            throw new RuntimeException("Failed to update user role: " + e.getMessage());
        }
    }
 // Call the PostgreSQL stored procedure for password reset
    @Transactional
    public void resetPasswordViaProcedure(String email, String encodedPassword) {
        log.info("PROCEDURE EXECUTION: Initiating 'reset_user_password' for email: '{}'", email);

        try {
            String sql = "CALL reset_user_password(?, ?)";
            jdbcTemplate.update(sql, email, encodedPassword);
            
            log.info("PROCEDURE SUCCESS: Password successfully updated via database procedure for email: '{}'", email);

        } catch (Exception e) {
            log.error("PROCEDURE FAILED: Error executing 'reset_user_password' for email: {}. Reason: {}", email, e.getMessage(), e);
            
            // Re-throw as RuntimeException so Spring rolls back the transaction 
            // and your GlobalExceptionHandler catches it cleanly.
            throw new RuntimeException("Failed to reset password: " + e.getMessage());
        }
    }
}