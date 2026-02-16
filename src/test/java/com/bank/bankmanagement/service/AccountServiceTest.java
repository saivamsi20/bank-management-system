package com.bank.bankmanagement.service;

import com.bank.bankmanagement.model.Account;
import com.bank.bankmanagement.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    private AccountService accountService;

    @Test
    void registerAccount_shouldHashPasswordAndPersist_whenEmailIsUnique() {
        Account account = new Account();
        account.setEmail("new@bank.com");
        account.setPassword("plainPassword");

        when(accountRepository.existsByEmail("new@bank.com")).thenReturn(false);
        when(passwordEncoder.encode("plainPassword")).thenReturn("hashedPassword");
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Account saved = accountService.registerAccount(account);

        assertEquals("hashedPassword", saved.getPassword());
        verify(accountRepository).save(account);
    }

    @Test
    void registerAccount_shouldFail_whenEmailAlreadyExists() {
        Account account = new Account();
        account.setEmail("existing@bank.com");

        when(accountRepository.existsByEmail("existing@bank.com")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> accountService.registerAccount(account));

        assertEquals("Email already registered", exception.getMessage());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void login_shouldFail_whenAccountIsBlocked() {
        Account blocked = new Account();
        blocked.setEmail("blocked@bank.com");
        blocked.setPassword("hashedPassword");
        blocked.setStatus("BLOCKED");

        when(accountRepository.findByEmail("blocked@bank.com")).thenReturn(Optional.of(blocked));
        when(passwordEncoder.matches("plainPassword", "hashedPassword")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> accountService.login("blocked@bank.com", "plainPassword"));

        assertEquals("Account is blocked. Contact bank admin.", exception.getMessage());
    }
}
