package com.cts.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cts.dto.TransactionRequest;
import com.cts.dto.TransactionResponse;
import com.cts.service.TransactionService;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    // Constructor injection
    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    /**
     * Deposit money into an account.
     * Body:
     * {
     *   "accountId": 10,
     *   "amount": 500
     * }
     */
    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(@RequestBody TransactionRequest request) {
        TransactionResponse resp = transactionService.deposit(request);
        return ResponseEntity.ok(resp);
    }

    /**
     * Withdraw money from an account.
     * Body:
     * {
     *   "accountId": 10,
     *   "amount": 200
     * }
     */
    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(@RequestBody TransactionRequest request) {
        TransactionResponse resp = transactionService.withdraw(request);
        return ResponseEntity.ok(resp);
    }

    /**
     * Transfer money from one account to another.
     * Body:
     * {
     *   "accountId": 10,
     *   "toAccountId": 11,
     *   "amount": 300
     * }
     */
    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(@RequestBody TransactionRequest request) {
        TransactionResponse resp = transactionService.transfer(request);
        return ResponseEntity.ok(resp);
    }
}