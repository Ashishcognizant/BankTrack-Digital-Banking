package com.cts.model;
 
import jakarta.persistence.*;
import java.time.LocalDateTime;
 
@Entity
public class Transaction {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long transactionId;
 
    private String type;   // DEPOSIT / WITHDRAWAL / TRANSFER
    private Double amount;
    private LocalDateTime date;
    private String status;
 
    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;
 
    // Getters and Setters
 
    public Long getTransactionId() {
        return transactionId;
    }
 
    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }
 
    public String getType() {
        return type;
    }
 
    public void setType(String type) {
        this.type = type;
    }
 
    public Double getAmount() {
        return amount;
    }
 
    public void setAmount(Double amount) {
        this.amount = amount;
    }
 
    public LocalDateTime getDate() {
        return date;
    }
 
    public void setDate(LocalDateTime date) {
        this.date = date;
    }
 
    public String getStatus() {
        return status;
    }
 
    public void setStatus(String status) {
        this.status = status;
    }
 
    public Account getAccount() {
        return account;
    }
 
    public void setAccount(Account account) {
        this.account = account;
    }
}