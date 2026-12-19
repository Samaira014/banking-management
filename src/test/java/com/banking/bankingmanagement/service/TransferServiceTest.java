package com.banking.bankingmanagement.service;

import com.banking.bankingmanagement.dto.TransactionRequest;
import com.banking.bankingmanagement.dto.TransferRequest;

import com.banking.bankingmanagement.repository.TransactionRepository;
import com.banking.bankingmanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransferService transferService;

    @Test
    void transferFundsViaProcedure_Success() {
        TransferRequest request = new TransferRequest();
        request.setSenderAccountNumber("ACC1234567");
        request.setReceiverAccountNumber("ACC7654321");
        request.setAmount(new BigDecimal("500.00"));

        // JdbcTemplate update returns number of affected rows
        when(jdbcTemplate.update(anyString(), eq("ACC1234567"), eq("ACC7654321"), eq(new BigDecimal("500.00"))))
                .thenReturn(1);

        String result = transferService.transferFundsViaProcedure(request);

        assertNotNull(result);
        assertTrue(result.contains("successfully completed"));
        verify(transactionRepository, times(1)).save(any());
    }

    @Test
    void depositFunds_Success() {
        TransactionRequest request = new TransactionRequest();
        request.setAccountNumber("ACC1234567");
        request.setAmount(new BigDecimal("1000.00"));

        when(jdbcTemplate.update(anyString(), eq("ACC1234567"), eq(new BigDecimal("1000.00"))))
                .thenReturn(1);

        String result = transferService.depositFunds(request);

        assertNotNull(result);
        assertTrue(result.contains("Successfully deposited"));
    }

    @Test
    void getAccountBalance_AccountNotFound_ThrowsException() {
        String accountNumber = "ACC9999999";

        when(userRepository.findByAccountNumber(accountNumber)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> transferService.getAccountBalance(accountNumber));
    }
}