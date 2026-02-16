package com.bank.bankmanagement.repository;

import com.bank.bankmanagement.model.Account;
import com.bank.bankmanagement.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    /**
     * Find all transactions for an account, ordered by date (latest first)
     */
    List<Transaction> findByAccountOrderByTransactionDateDesc(Account account);
    
    /**
     * Find transactions for an account with pagination
     */
    Page<Transaction> findByAccountOrderByTransactionDateDesc(Account account, Pageable pageable);
    
    /**
     * Find transactions by type for an account
     */
    List<Transaction> findByAccountAndType(Account account, String type);
    
    /**
     * Get total deposit amount for an account
     */
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.account = ?1 AND t.type = 'DEPOSIT'")
    Double getTotalDeposits(Account account);
    
    /**
     * Get total withdrawal amount for an account
     */
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.account = ?1 AND t.type = 'WITHDRAW'")
    Double getTotalWithdrawals(Account account);
    
    /**
     * Count total transactions for an account
     */
    long countByAccount(Account account);
    
    /**
     * Find all transactions with pagination (for admin)
     */
    Page<Transaction> findAllByOrderByTransactionDateDesc(Pageable pageable);
}
