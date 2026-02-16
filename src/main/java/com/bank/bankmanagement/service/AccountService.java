package com.bank.bankmanagement.service;

import com.bank.bankmanagement.model.Account;
import com.bank.bankmanagement.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@Transactional
public class AccountService {
    
    private static final Logger logger = LoggerFactory.getLogger(AccountService.class);
    
    private final AccountRepository accountRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    
    @Autowired
    public AccountService(AccountRepository accountRepository, BCryptPasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    /**
     * Register a new account
     */
    public Account registerAccount(Account account) {
        logger.info("Registering new account: {}", account.getEmail());
        
        if (accountRepository.existsByEmail(account.getEmail())) {
            logger.warn("Registration failed: Email already exists - {}", account.getEmail());
            throw new IllegalArgumentException("Email already registered");
        }
        
        // Hash the password
        String hashedPassword = passwordEncoder.encode(account.getPassword());
        account.setPassword(hashedPassword);
        
        Account savedAccount = accountRepository.save(account);
        logger.info("Account registered successfully: accountId={}", savedAccount.getAccountId());
        return savedAccount;
    }
    
    /**
     * Login validation
     */
    public Account login(String email, String password) {
        logger.info("Login attempt for email: {}", email);
        
        Account account = accountRepository.findByEmail(email)
            .orElseThrow(() -> {
                logger.warn("Login failed: Invalid email - {}", email);
                return new IllegalArgumentException("Invalid email or password");
            });
        
        if (!passwordEncoder.matches(password, account.getPassword())) {
            logger.warn("Login failed: Invalid password for email - {}", email);
            throw new IllegalArgumentException("Invalid email or password");
        }
        
        if (!"ACTIVE".equals(account.getStatus())) {
            logger.warn("Login failed: Account blocked - {}", email);
            throw new IllegalArgumentException("Account is blocked. Contact bank admin.");
        }
        
        logger.info("Login successful: accountId={}", account.getAccountId());
        return account;
    }
    
    /**
     * Find account by ID
     */
    public Optional<Account> findById(Long id) {
        return accountRepository.findById(id);
    }
    
    /**
     * Find account by email
     */
    public Optional<Account> findByEmail(String email) {
        return accountRepository.findByEmail(email);
    }
    
    /**
     * Get all accounts with pagination
     */
    public Page<Account> getAllAccounts(Pageable pageable) {
        return accountRepository.findAll(pageable);
    }
    
    /**
     * Block an account
     */
    public void blockAccount(Long accountId) {
        logger.info("Blocking account: accountId={}", accountId);
        Account account = accountRepository.findById(accountId)
            .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        
        account.setStatus("BLOCKED");
        accountRepository.save(account);
        logger.info("Account blocked successfully: accountId={}", accountId);
    }
    
    /**
     * Unblock an account
     */
    public void unblockAccount(Long accountId) {
        logger.info("Unblocking account: accountId={}", accountId);
        Account account = accountRepository.findById(accountId)
            .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        
        account.setStatus("ACTIVE");
        accountRepository.save(account);
        logger.info("Account unblocked successfully: accountId={}", accountId);
    }
    
    /**
     * Update account balance
     */
    public void updateBalance(Account account, Double newBalance) {
        account.setBalance(BigDecimal.valueOf(newBalance));
        accountRepository.save(account);
    }
    
    /**
     * Get account statistics
     */
    public long getTotalAccounts() {
        return accountRepository.count();
    }
    
    public long getActiveAccounts() {
        return accountRepository.countByStatus("ACTIVE");
    }
    
    public long getBlockedAccounts() {
        return accountRepository.countByStatus("BLOCKED");
    }
    
    public Double getTotalBalance() {
        Double total = accountRepository.getTotalActiveBalance();
        return total != null ? total : 0.0;
    }
}
