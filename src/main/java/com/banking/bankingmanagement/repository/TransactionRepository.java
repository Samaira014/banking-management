package com.banking.bankingmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.banking.bankingmanagement.dto.Transaction;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    // Find all transactions where the account is either sending or receiving money
    List<Transaction> findBySenderAccountNumberOrReceiverAccountNumber(String senderAcc, String receiverAcc);
}