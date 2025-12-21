/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Transactions;

import Account.Account;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 *
 * @author Touqa2003
 */

public class Transaction {
    
    private String transactionId;
    private TransactionType type;
    private Account sourceAccount;
    private Account destinationAccount;
    private double amount;
    private TransactionStatus status;
    private LocalDateTime timestamp;
    private String description;
    private String failureReason;

    public Transaction(TransactionType type, Account sourceAccount, 
                      Account destinationAccount, double amount, String description) {
        this.transactionId = UUID.randomUUID().toString();
        this.type = type;
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
        this.amount = amount;
        this.status = TransactionStatus.PENDING;
        this.timestamp = LocalDateTime.now();
        this.description = description;
    }
    
    // Getters and Setters
    public String getTransactionId() { return transactionId; }
    public TransactionType getType() { return type; }
    public Account getSourceAccount() { return sourceAccount; }
    public Account getDestinationAccount() { return destinationAccount; }
    public double getAmount() { return amount; }
    public TransactionStatus getStatus() { return status; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getDescription() { return description; }
    public String getFailureReason() { return failureReason; }
    
    public void setStatus(TransactionStatus status) { this.status = status; }
    public void setFailureReason(String reason) { this.failureReason = reason; }
    // ✅ Actor info (for Audit)
    private String actorId;     // مثال: "ID-001" أو "ADM-001"
    private String actorName;   // مثال: "John Smith"
    private String actorRole;   // مثال: "CUSTOMER" / "ADMIN" / "TELLER" ...

    public void setActor(String actorId, String actorName, String actorRole) {
        this.actorId = actorId;
        this.actorName = actorName;
        this.actorRole = actorRole;
    }

    public String getActorId() { return actorId; }
    public String getActorName() { return actorName; }
    public String getActorRole() { return actorRole; }

    @Override
    public String toString() {
        return String.format("[%s] %s - %s: $%.2f - %s", 
            transactionId.substring(0, 8), timestamp, type, amount, status);
    }
    
    
    
    
}

