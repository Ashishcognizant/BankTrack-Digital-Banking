package com.cts.dto;
 
public class TransactionRequest {
 
    private Long accountId;
    private Long toAccountId;   // for transfer
    private Double amount;
 
    // Getters and Setters
 
    public Long getAccountId() {
        return accountId;
    }
 
    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }
 
    public Long getToAccountId() {
        return toAccountId;
    }
 
    public void setToAccountId(Long toAccountId) {
        this.toAccountId = toAccountId;
    }
 
    public Double getAmount() {
        return amount;
    }
 
    public void setAmount(Double amount) {
        this.amount = amount;
    }
}