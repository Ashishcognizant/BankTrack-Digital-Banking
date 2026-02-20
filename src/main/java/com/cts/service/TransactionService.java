package com.cts.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cts.dto.TransactionRequest;
import com.cts.dto.TransactionResponse;
import com.cts.exception.InsufficientFundsException;
import com.cts.model.Account;
import com.cts.model.Transaction;
import com.cts.repository.AccountRepository;
import com.cts.repository.TransactionRepository;

import java.time.LocalDateTime;

@Service
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final NotificationService notificationService;

    public TransactionService(AccountRepository accountRepository,
                              TransactionRepository transactionRepository,
                              NotificationService notificationService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public TransactionResponse deposit(TransactionRequest request) {

        Account account = accountRepository.findById(request.getAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        // ✅ Only Active accounts can accept deposits
        ensureActive(account, "Deposit not allowed: account is not Active");

        double amt = safeAmount(request.getAmount());
        double current = safeBalance(account.getBalance());
        account.setBalance(current + amt);

        Transaction transaction = new Transaction();
        transaction.setType("DEPOSIT");
        transaction.setAmount(amt);
        transaction.setDate(LocalDateTime.now());
        transaction.setStatus("SUCCESS");
        transaction.setAccount(account);

        transactionRepository.save(transaction);
        accountRepository.save(account);

        if (account.getCustomerID() != null) {
            String msg = String.format(
                    "Deposit of ₹%.2f to Account #%d successful. New balance: ₹%.2f",
                    amt, account.getAccountID(), account.getBalance()
            );
            notificationService.create(account.getCustomerID(), msg);
        }

        return new TransactionResponse("Deposit Successful", account.getBalance());
    }

    @Transactional
    public TransactionResponse withdraw(TransactionRequest request) {

        Account account = accountRepository.findById(request.getAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        // ✅ Only Active accounts can withdraw
        ensureActive(account, "Withdrawal not allowed: account is not Active");

        double amt = safeAmount(request.getAmount());
        double current = safeBalance(account.getBalance());

        if (current < amt) {
            throw new InsufficientFundsException(
                    String.format("Insufficient Balance: available ₹%.2f, requested ₹%.2f", current, amt)
            );
        }

        account.setBalance(current - amt);

        Transaction transaction = new Transaction();
        transaction.setType("WITHDRAWAL");
        transaction.setAmount(amt);
        transaction.setDate(LocalDateTime.now());
        transaction.setStatus("SUCCESS");
        transaction.setAccount(account);

        transactionRepository.save(transaction);
        accountRepository.save(account);

        if (account.getCustomerID() != null) {
            String msg = String.format(
                    "Withdrawal of ₹%.2f from Account #%d successful. New balance: ₹%.2f",
                    amt, account.getAccountID(), account.getBalance()
            );
            notificationService.create(account.getCustomerID(), msg);
        }

        return new TransactionResponse("Withdrawal Successful", account.getBalance());
    }

    @Transactional
    public TransactionResponse transfer(TransactionRequest request) {

        Account fromAccount = accountRepository.findById(request.getAccountId())
                .orElseThrow(() -> new RuntimeException("Sender account not found"));

        Account toAccount = accountRepository.findById(request.getToAccountId())
                .orElseThrow(() -> new RuntimeException("Receiver account not found"));

        // ✅ Both accounts must be Active
        ensureActive(fromAccount, "Transfer not allowed: sender account is not Active");
        ensureActive(toAccount, "Transfer not allowed: receiver account is not Active");

        double amt = safeAmount(request.getAmount());
        double fromBal = safeBalance(fromAccount.getBalance());
        double toBal   = safeBalance(toAccount.getBalance());

        if (fromBal < amt) {
            throw new InsufficientFundsException(
                    String.format("Insufficient Balance: available ₹%.2f, requested ₹%.2f", fromBal, amt)
            );
        }

        fromAccount.setBalance(fromBal - amt);
        toAccount.setBalance(toBal + amt);

        Transaction transaction = new Transaction();
        transaction.setType("TRANSFER");
        transaction.setAmount(amt);
        transaction.setDate(LocalDateTime.now());
        transaction.setStatus("SUCCESS");
        transaction.setAccount(fromAccount); // record from sender perspective

        transactionRepository.save(transaction);
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        if (fromAccount.getCustomerID() != null) {
            String msg = String.format(
                    "Transfer of ₹%.2f from Account #%d to Account #%d successful. New balance: ₹%.2f",
                    amt, fromAccount.getAccountID(), toAccount.getAccountID(), fromAccount.getBalance()
            );
            notificationService.create(fromAccount.getCustomerID(), msg);
        }

        if (toAccount.getCustomerID() != null) {
            String msg = String.format(
                    "You received ₹%.2f in Account #%d from Account #%d. New balance: ₹%.2f",
                    amt, toAccount.getAccountID(), fromAccount.getAccountID(), toAccount.getBalance()
            );
            notificationService.create(toAccount.getCustomerID(), msg);
        }

        return new TransactionResponse("Transfer Successful", fromAccount.getBalance());
    }

    /** Helper: throw an IllegalStateException if account is not Active. */
    private void ensureActive(Account account, String messageIfNotActive) {
        String status = (account.getStatus() == null) ? "" : account.getStatus().trim();
        if (!"Active".equalsIgnoreCase(status)) {
            throw new IllegalStateException(messageIfNotActive + " (status: " + account.getStatus() + ")");
        }
    }

    /** Helper: validate amount presence and positivity. */
    private double safeAmount(Double amount) {
        if (amount == null) {
            throw new IllegalArgumentException("amount is required");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be > 0");
        }
        return amount;
    }

    /** Helper: normalize null balance to 0. */
    private double safeBalance(Double balance) {
        return balance == null ? 0.0 : balance;
    }
}