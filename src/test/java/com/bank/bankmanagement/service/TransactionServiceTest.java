package com.bank.bankmanagement.service;

import com.bank.bankmanagement.model.Account;
import com.bank.bankmanagement.model.Transaction;
import com.bank.bankmanagement.repository.AccountRepository;
import com.bank.bankmanagement.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    private Account activeAccount;

    @BeforeEach
    void setUp() {
        activeAccount = new Account();
        activeAccount.setAccountId(1L);
        activeAccount.setStatus("ACTIVE");
        activeAccount.setBalance(new BigDecimal("1000.00"));
    }

    @Test
    void deposit_shouldUpdateBalanceAndCreateTransaction() {
        transactionService.deposit(activeAccount, new BigDecimal("250.00"));

        assertEquals(new BigDecimal("1250.00"), activeAccount.getBalance());
        verify(accountRepository).save(activeAccount);

        ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(transactionCaptor.capture());
        assertEquals("DEPOSIT", transactionCaptor.getValue().getType());
        assertEquals(new BigDecimal("250.00"), transactionCaptor.getValue().getAmount());
    }

    @Test
    void withdraw_shouldFail_whenInsufficientBalance() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> transactionService.withdraw(activeAccount, new BigDecimal("5000.00")));

        assertTrue(exception.getMessage().contains("Insufficient balance"));
        verify(accountRepository, never()).save(any(Account.class));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void withdraw_shouldFail_whenAmountIsZeroOrNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> transactionService.withdraw(activeAccount, BigDecimal.ZERO));

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.withdraw(activeAccount, new BigDecimal("-1.00")));
    }
}
