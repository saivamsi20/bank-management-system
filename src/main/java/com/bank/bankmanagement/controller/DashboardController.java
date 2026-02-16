package com.bank.bankmanagement.controller;

import com.bank.bankmanagement.model.Account;
import com.bank.bankmanagement.repository.AccountRepository;
import com.bank.bankmanagement.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    
    private final AccountRepository accountRepository;
    private final TransactionService transactionService;
    
    @Autowired
    public DashboardController(AccountRepository accountRepository, TransactionService transactionService) {
        this.accountRepository = accountRepository;
        this.transactionService = transactionService;
    }
    
    /**
     * Show user dashboard
     */
    @GetMapping("/dashboard")
    public String showDashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Account account = accountRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        
        // Check if admin - redirect to admin dashboard
        if ("ROLE_ADMIN".equals(account.getRole())) {
            return "redirect:/admin/dashboard";
        }
        
        // Get transaction statistics
        Double totalDeposits = transactionService.getTotalDeposits(account);
        Double totalWithdrawals = transactionService.getTotalWithdrawals(account);
        long transactionCount = transactionService.getTransactionCount(account);
        
        model.addAttribute("account", account);
        model.addAttribute("totalDeposits", totalDeposits);
        model.addAttribute("totalWithdrawals", totalWithdrawals);
        model.addAttribute("transactionCount", transactionCount);
        
        return "dashboard";
    }
}
