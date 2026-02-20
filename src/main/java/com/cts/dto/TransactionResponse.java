package com.cts.dto;
 
public class TransactionResponse {
 
    private String message;
    private Double updatedBalance;
 
    public TransactionResponse(String message, Double updatedBalance) {
        this.message = message;
        this.updatedBalance = updatedBalance;
    }
 
    public String getMessage() {
        return message;
    }
 
    public Double getUpdatedBalance() {
        return updatedBalance;
    }
}