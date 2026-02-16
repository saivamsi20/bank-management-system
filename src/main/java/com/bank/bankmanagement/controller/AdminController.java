package com.bank.bankmanagement.controller;

import com.bank.bankmanagement.model.Account;
import com.bank.bankmanagement.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    private final AccountService accountService;
    
    @Autowired
    public AdminController(AccountService accountService) {
        this.accountService = accountService;
    }
    
    /**
     * Show admin dashboard with all accounts
     */
    @GetMapping("/dashboard")
    public String showAdminDashboard(@RequestParam(defaultValue = "0") int page,
                                    Model model) {
        Pageable pageable = PageRequest.of(page, 10);
        Page<Account> accounts = accountService.getAllAccounts(pageable);
        
        // Get statistics
        long totalAccounts = accountService.getTotalAccounts();
        long activeAccounts = accountService.getActiveAccounts();
        long blockedAccounts = accountService.getBlockedAccounts();
        Double totalBalance = accountService.getTotalBalance();
        
        model.addAttribute("accounts", accounts);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", accounts.getTotalPages());
        model.addAttribute("totalAccounts", totalAccounts);
        model.addAttribute("activeAccounts", activeAccounts);
        model.addAttribute("blockedAccounts", blockedAccounts);
        model.addAttribute("totalBalance", totalBalance);
        
        return "admin-dashboard";
    }
    
    /**
     * Block an account
     */
    @PostMapping("/block/{id}")
    public String blockAccount(@PathVariable Long id,
                              RedirectAttributes redirectAttributes) {
        try {
            accountService.blockAccount(id);
            redirectAttributes.addFlashAttribute("success", "Account blocked successfully");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/dashboard";
    }
    
    /**
     * Unblock an account
     */
    @PostMapping("/unblock/{id}")
    public String unblockAccount(@PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        try {
            accountService.unblockAccount(id);
            redirectAttributes.addFlashAttribute("success", "Account unblocked successfully");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/dashboard";
    }
}
