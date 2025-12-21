/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Transactions.Logging;

import Transactions.Transaction;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Touqa2003
 */
public class TransactionLogger {
     private static TransactionLogger instance;
    private List<Transaction> transactionHistory;
    private static final DateTimeFormatter formatter = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    private TransactionLogger() {
        this.transactionHistory = new ArrayList<>();
    }
    
    // Singleton pattern
    public static TransactionLogger getInstance() {
        if (instance == null) {
            instance = new TransactionLogger();
        }
        return instance;
    }
    
    public void logTransaction(Transaction transaction) {
        transactionHistory.add(transaction);
        
        // Log to console (in real system, log to database/file)
        System.out.println("\n═══════════════════════════════════════════");
        System.out.println("TRANSACTION LOGGED");
        System.out.println("═══════════════════════════════════════════");
        System.out.println("ID: " + transaction.getTransactionId());
        System.out.println("Type: " + transaction.getType());
        System.out.println("Amount: $" + String.format("%.2f", transaction.getAmount()));
        System.out.println("Status: " + transaction.getStatus());
        System.out.println("Time: " + transaction.getTimestamp().format(formatter));
        
        if (transaction.getSourceAccount() != null) {
            System.out.println("From: " + transaction.getSourceAccount().getAccountNumber());
        }
        if (transaction.getDestinationAccount() != null) {
            System.out.println("To: " + transaction.getDestinationAccount().getAccountNumber());
        }
        if (transaction.getFailureReason() != null) {
            System.out.println("Failure Reason: " + transaction.getFailureReason());
        }
        System.out.println("═══════════════════════════════════════════\n");
    }
    
    public List<Transaction> getTransactionHistory() {
        return new ArrayList<>(transactionHistory);
    }
    
    public List<Transaction> getAccountHistory(String accountNumber) {
        List<Transaction> accountTransactions = new ArrayList<>();
        
        for (Transaction t : transactionHistory) {
            boolean isSource = t.getSourceAccount() != null && 
                             t.getSourceAccount().getAccountNumber().equals(accountNumber);
            boolean isDestination = t.getDestinationAccount() != null && 
                                  t.getDestinationAccount().getAccountNumber().equals(accountNumber);
            
            if (isSource || isDestination) {
                accountTransactions.add(t);
            }
        }
        
        return accountTransactions;
    }
    
    public void printHistory() {
        System.out.println("\n╔═══════════════════════════════════════════════════╗");
        System.out.println("║           COMPLETE TRANSACTION HISTORY            ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");
        
        if (transactionHistory.isEmpty()) {
            System.out.println("No transactions recorded.");
            return;
        }
        
        for (Transaction t : transactionHistory) {
            System.out.println(t);
        }
    }
}
