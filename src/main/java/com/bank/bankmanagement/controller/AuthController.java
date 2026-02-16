package com.bank.bankmanagement.controller;

import com.bank.bankmanagement.model.Account;
import com.bank.bankmanagement.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    
    private final AccountService accountService;
    
    @Autowired
    public AuthController(AccountService accountService) {
        this.accountService = accountService;
    }
    
    /**
     * Home page - redirect to dashboard or login
     */
    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }
    
    /**
     * Show login page
     */
    @GetMapping("/login")
    public String showLoginPage(@RequestParam(required = false) String error,
                                @RequestParam(required = false) String logout,
                                Model model) {
        if (error != null) {
            model.addAttribute("error", "Invalid email or password");
        }
        if (logout != null) {
            model.addAttribute("message", "You have been logged out successfully");
        }
        return "login";
    }
    
    /**
     * Show registration page
     */
    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("account", new Account());
        return "register";
    }
    
    /**
     * Handle registration form submission
     */
    @PostMapping("/register")
    public String registerAccount(@Valid @ModelAttribute("account") Account account,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {
        if (result.hasErrors()) {
            return "register";
        }
        
        try {
            accountService.registerAccount(account);
            redirectAttributes.addFlashAttribute("message", 
                "Registration successful! Please login.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }
}
