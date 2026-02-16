package com.bank.bankmanagement.controller;

import com.bank.bankmanagement.model.Account;
import com.bank.bankmanagement.model.Transaction;
import com.bank.bankmanagement.repository.AccountRepository;
import com.bank.bankmanagement.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
public class TransactionController {
    
    private final AccountRepository accountRepository;
    private final TransactionService transactionService;
    
    @Autowired
    public TransactionController(AccountRepository accountRepository, TransactionService transactionService) {
        this.accountRepository = accountRepository;
        this.transactionService = transactionService;
    }
    
    /**
     * Handle deposit request
     */
    @PostMapping("/deposit")
    public String deposit(@RequestParam String amount,
                          @AuthenticationPrincipal UserDetails userDetails,
                          RedirectAttributes redirectAttributes) {
        try {
            Account account = accountRepository.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new IllegalArgumentException("Account not found"));

            BigDecimal depositAmount = new BigDecimal(amount);
            transactionService.deposit(account, depositAmount);

            redirectAttributes.addFlashAttribute("success",
                    "Deposit successful! Amount: ₹" + depositAmount);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/dashboard";
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestParam String amount,
                           @AuthenticationPrincipal UserDetails userDetails,
                           RedirectAttributes redirectAttributes) {
        try {
            Account account = accountRepository.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new IllegalArgumentException("Account not found"));

            BigDecimal withdrawAmount = new BigDecimal(amount);
            transactionService.withdraw(account, withdrawAmount);

            redirectAttributes.addFlashAttribute("success",
                    "Withdrawal successful! Amount: ₹" + withdrawAmount);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/dashboard";
    }
    
    /**
     * Show transaction history
     */
    @GetMapping("/transactions")
    public String showTransactions(@AuthenticationPrincipal UserDetails userDetails,
                                   @RequestParam(defaultValue = "0") int page,
                                   Model model) {
        Account account = accountRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        
        Pageable pageable = PageRequest.of(page, 10);
        Page<Transaction> transactions = transactionService.getTransactionHistory(account, pageable);
        
        model.addAttribute("account", account);
        model.addAttribute("transactions", transactions);
        model.addAttribute("currentPage", page);
        
        return "transactions";
    }
}
