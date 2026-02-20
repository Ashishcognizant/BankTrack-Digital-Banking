package com.cts.service;

import java.util.List;

import javax.security.auth.login.AccountNotFoundException;

import org.springframework.stereotype.Service;

import com.cts.model.Account;
import com.cts.repository.AccountRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor // Lombok generates constructor for final fields
public class AccountService {

    private final AccountRepository accountRepository;
    private final NotificationService notificationService; // 🔔 inject notifications

    // Create Account
    public Account createAccount(Account account) {
        if (account.getStatus() == null || account.getStatus().isBlank()) {
            account.setStatus("Active");
        }
        if (account.getBalance() == null) {
            account.setBalance(0.0);
        }
        Account saved = accountRepository.save(account);

        // 🔔 Notify owner about new account
        if (saved.getCustomerID() != null) {
            String msg = String.format(
                    "New account created: #%d (Type: %s). Status: %s. Opening balance: ₹%.2f",
                    saved.getAccountID(),
                    saved.getAccountType() != null ? saved.getAccountType().name() : "N/A",
                    saved.getStatus(),
                    saved.getBalance()
            );
            notificationService.create(saved.getCustomerID(), msg);
        }
        return saved;
    }

    // Get Account by ID
    public Account getAccount(Long id) throws AccountNotFoundException {
        return accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));
    }

    // Get All Accounts
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    // Update Account Status
    public Account updateAccountStatus(Long id, String status) throws AccountNotFoundException {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));
        account.setStatus(status);
        Account saved = accountRepository.save(account);

        // 🔔 Notify owner about status change
        if (saved.getCustomerID() != null) {
            String msg = String.format(
                    "Account #%d status changed to: %s",
                    saved.getAccountID(), saved.getStatus()
            );
            notificationService.create(saved.getCustomerID(), msg);
        }
        return saved;
    }

    // Track Balance
    public Double getBalance(Long id) throws AccountNotFoundException {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));
        return account.getBalance();
    }
}