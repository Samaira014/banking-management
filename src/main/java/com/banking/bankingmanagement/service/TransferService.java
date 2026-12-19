package com.banking.bankingmanagement.service;

import com.banking.bankingmanagement.dto.Transaction;
import com.banking.bankingmanagement.dto.TransactionRequest;
import com.banking.bankingmanagement.dto.TransferRequest;
import com.banking.bankingmanagement.model.User;
import com.banking.bankingmanagement.repository.TransactionRepository;
import com.banking.bankingmanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class TransferService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    // 1. Transfer funds using the Database Stored Procedure (with ACID safety & row-locking)
    @Transactional
    public String transferFundsViaProcedure(TransferRequest request) {
    	log.info("INITIATE TRANSFER: From account {} to account {}, Amount: {}", 
                request.getSenderAccountNumber(), request.getReceiverAccountNumber(), request.getAmount());
    	
    	try {
        // SQL statement to call the PostgreSQL stored procedure
        String sql = "CALL transfer_funds(?, ?, ?)";

        // Execute stored procedure via JdbcTemplate
        jdbcTemplate.update(
            sql, 
            request.getSenderAccountNumber(), 
            request.getReceiverAccountNumber(), 
            request.getAmount()
        );

        // Optional: Save to the transactions table for statement logging
        Transaction tx = new Transaction(
            request.getSenderAccountNumber(), 
            request.getReceiverAccountNumber(), 
            request.getAmount(), 
            "SUCCESS"
        );
        transactionRepository.save(tx);
        
        log.info("TRANSFER SUCCESS: Successfully transferred {} from {} to {}", 
                request.getAmount(), request.getSenderAccountNumber(), request.getReceiverAccountNumber());

        return "Transfer of " + request.getAmount() + " successfully completed via Stored Procedure from " 
                + request.getSenderAccountNumber() + " to " + request.getReceiverAccountNumber();
        
    	} catch (Exception e) {
            log.error("TRANSFER FAILED: Error during transfer from {} to {}. Reason: {}", 
                    request.getSenderAccountNumber(), request.getReceiverAccountNumber(), e.getMessage(), e);
            
            // Re-throw so @Transactional rolls back the DB changes and GlobalExceptionHandler catches it
            throw new RuntimeException("Fund transfer failed: " + e.getMessage());
        }
    }

    // 2. Fetch Account Statement Logs
    public List<Transaction> getAccountStatement(String accountNumber) {
        log.debug("Fetching statement logs for account number: {}", accountNumber);
        
        userRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> {
                    log.warn("Account statement requested for non-existent account: {}", accountNumber);
                    return new RuntimeException("Account not found: " + accountNumber);
                });

        List<Transaction> statement = transactionRepository.findBySenderAccountNumberOrReceiverAccountNumber(accountNumber, accountNumber);
        log.info("Statement retrieved: Found {} transaction records for account {}", statement.size(), accountNumber);
        
        return statement;
    }
    
    // 3. Check Account Balance
    public BigDecimal getAccountBalance(String accountNumber) {
        log.debug("Checking balance for account number: {}", accountNumber);
        
        User user = userRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> {
                    log.warn("Balance check failed - account not found: {}", accountNumber);
                    return new RuntimeException("Account not found: " + accountNumber);
                });
                
        log.info("Balance checked successfully for account {}: {}", accountNumber, user.getBalance());
        return user.getBalance();
    }
    
    @Transactional
    public String depositFunds(TransactionRequest request) {
        log.info("INITIATE DEPOSIT: Amount {} into account {}", request.getAmount(), request.getAccountNumber());
        
        try {
            String sql = "CALL deposit_money(?, ?)";
            jdbcTemplate.update(sql, request.getAccountNumber(), request.getAmount());
            
            log.info("DEPOSIT SUCCESS: Successfully deposited {} into account {}", request.getAmount(), request.getAccountNumber());
            return "Successfully deposited " + request.getAmount() + " into account " + request.getAccountNumber();
            
        } catch (Exception e) {
            log.error("DEPOSIT FAILED: Failed to deposit into account {}. Reason: {}", request.getAccountNumber(), e.getMessage(), e);
            throw new RuntimeException("Deposit failed: " + e.getMessage());
        }
    }
    
    @Transactional
    public String withdrawFunds(TransactionRequest request) {
        log.info("INITIATE WITHDRAWAL: Amount {} from account {}", request.getAmount(), request.getAccountNumber());
        
        try {
            String sql = "CALL withdraw_money(?, ?)";
            jdbcTemplate.update(sql, request.getAccountNumber(), request.getAmount());
            
            log.info("WITHDRAWAL SUCCESS: Successfully withdrew {} from account {}", request.getAmount(), request.getAccountNumber());
            return "Successfully withdrew " + request.getAmount() + " from account " + request.getAccountNumber();
            
        } catch (Exception e) {
            log.error("WITHDRAWAL FAILED: Failed to withdraw from account {}. Reason: {}", request.getAccountNumber(), e.getMessage(), e);
            throw new RuntimeException("Withdrawal failed: " + e.getMessage());
        }
    }
}