package com.bank.bankmanagement.service;

import com.bank.bankmanagement.model.Account;
import com.bank.bankmanagement.model.Transaction;
import com.bank.bankmanagement.repository.AccountRepository;
import com.bank.bankmanagement.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class TransactionService {
    
    private static final Logger logger = LoggerFactory.getLogger(TransactionService.class);
    
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    
    @Autowired
    public TransactionService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }
    
    /**
     * Deposit money into account
     */
    public void deposit(Account account, BigDecimal amount) {
        logger.info("Deposit request: accountId={}, amount={}", account.getAccountId(), amount);

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            logger.warn("Invalid deposit amount: {}", amount);
            throw new IllegalArgumentException("Deposit amount must be greater than zero");
        }

        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalArgumentException("Account is blocked. Cannot perform transactions.");
        }

        BigDecimal newBalance = account.getBalance().add(amount);
        account.setBalance(newBalance);
        accountRepository.save(account);

        Transaction transaction = new Transaction();
        transaction.setAccount(account);
        transaction.setType("DEPOSIT");
        transaction.setAmount(amount);
        transactionRepository.save(transaction);

        logger.info("Deposit successful: accountId={}, newBalance={}", account.getAccountId(), newBalance);
    }

    public void withdraw(Account account, BigDecimal amount) {
        logger.info("Withdraw request: accountId={}, amount={}", account.getAccountId(), amount);

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero");
        }

        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalArgumentException("Account is blocked. Cannot perform transactions.");
        }

        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance. Available: ₹" + account.getBalance());
        }

        BigDecimal newBalance = account.getBalance().subtract(amount);
        account.setBalance(newBalance);
        accountRepository.save(account);

        Transaction transaction = new Transaction();
        transaction.setAccount(account);
        transaction.setType("WITHDRAW");
        transaction.setAmount(amount);
        transactionRepository.save(transaction);

        logger.info("Withdrawal successful: accountId={}, newBalance={}", account.getAccountId(), newBalance);
    }
    
    /**
     * Get transaction history for an account
     */
    public List<Transaction> getTransactionHistory(Account account) {
        return transactionRepository.findByAccountOrderByTransactionDateDesc(account);
    }
    
    /**
     * Get transaction history with pagination
     */
    public Page<Transaction> getTransactionHistory(Account account, Pageable pageable) {
        return transactionRepository.findByAccountOrderByTransactionDateDesc(account, pageable);
    }
    
    /**
     * Get all transactions (admin)
     */
    public Page<Transaction> getAllTransactions(Pageable pageable) {
        return transactionRepository.findAllByOrderByTransactionDateDesc(pageable);
    }
    
    /**
     * Get transaction statistics for an account
     */
    public Double getTotalDeposits(Account account) {
        Double total = transactionRepository.getTotalDeposits(account);
        return total != null ? total : 0.0;
    }
    
    public Double getTotalWithdrawals(Account account) {
        Double total = transactionRepository.getTotalWithdrawals(account);
        return total != null ? total : 0.0;
    }
    
    public long getTransactionCount(Account account) {
        return transactionRepository.countByAccount(account);
    }
}
