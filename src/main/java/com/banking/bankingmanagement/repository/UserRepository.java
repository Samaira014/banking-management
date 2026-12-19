package com.banking.bankingmanagement.repository;

import com.banking.bankingmanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByUsername(String username);

    Optional<User> findByUsernameAndRole(String username, String role);
    
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);
    
    Optional<User> findByAccountNumber(String accountNumber);
    
}