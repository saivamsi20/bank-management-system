package com.bank.bankmanagement.repository;

import com.bank.bankmanagement.model.Account;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    
    /**
     * Find account by email address
     */
    Optional<Account> findByEmail(String email);
    
    /**
     * Check if email already exists
     */
    boolean existsByEmail(String email);
    
    /**
     * Find all accounts with pagination
     */
    Page<Account> findAll(Pageable pageable);
    
    /**
     * Find accounts by status
     */
    Page<Account> findByStatus(String status, Pageable pageable);
    
    /**
     * Find accounts by role
     */
    Page<Account> findByRole(String role, Pageable pageable);
    
    /**
     * Get total balance of all accounts
     */
    @Query("SELECT SUM(a.balance) FROM Account a WHERE a.status = 'ACTIVE'")
    Double getTotalActiveBalance();
    
    /**
     * Count accounts by status
     */
    long countByStatus(String status);
}
