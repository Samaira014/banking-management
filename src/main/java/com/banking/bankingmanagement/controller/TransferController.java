package com.banking.bankingmanagement.controller;

import com.banking.bankingmanagement.dto.ApiResponse;
import com.banking.bankingmanagement.dto.Transaction;
import com.banking.bankingmanagement.dto.TransactionRequest;
import com.banking.bankingmanagement.dto.TransferRequest;
import com.banking.bankingmanagement.service.TransferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/banking")
public class TransferController {

    @Autowired
    private TransferService transferService;

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<String>> transferMoney(@RequestBody TransferRequest request) {
        String result = transferService.transferFundsViaProcedure(request);
        return ResponseEntity.ok(ApiResponse.success("Fund transfer completed successfully", result));
    }

    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<String>> deposit(@RequestBody TransactionRequest request) {
        String result = transferService.depositFunds(request);
        return ResponseEntity.ok(ApiResponse.success("Deposit successful", result));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<String>> withdraw(@RequestBody TransactionRequest request) {
        String result = transferService.withdrawFunds(request);
        return ResponseEntity.ok(ApiResponse.success("Withdrawal successful", result));
    }

    @GetMapping("/balance/{accountNumber}")
    public ResponseEntity<ApiResponse<BigDecimal>> getBalance(@PathVariable String accountNumber) {
        BigDecimal balance = transferService.getAccountBalance(accountNumber);
        return ResponseEntity.ok(ApiResponse.success("Account balance retrieved", balance));
    }

    @GetMapping("/statement/{accountNumber}")
    public ResponseEntity<ApiResponse<List<Transaction>>> getStatement(@PathVariable String accountNumber) {
        List<Transaction> statement = transferService.getAccountStatement(accountNumber);
        return ResponseEntity.ok(ApiResponse.success("Transaction statement retrieved", statement));
    }
}