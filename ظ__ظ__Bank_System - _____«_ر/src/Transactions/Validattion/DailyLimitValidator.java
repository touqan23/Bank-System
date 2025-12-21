/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Transactions.Validattion;

import Transactions.Transaction;
import Transactions.TransactionType;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author Touqa2003
 */
public class DailyLimitValidator extends TransactionValidator{
    private static final double DAILY_WITHDRAWAL_LIMIT = 5000.00;
    private static final double DAILY_TRANSFER_LIMIT = 10000.00;
    
    // Track daily amounts per account (in real system, use database)
    private Map<String, Double> dailyWithdrawals = new HashMap<>();
    private Map<String, Double> dailyTransfers = new HashMap<>();
    
    @Override
    public boolean validate(Transaction transaction) {
        if (transaction.getType() == TransactionType.DEPOSIT) {
            System.out.println("✓ Daily limit check skipped (deposit)");
            return passToNext(transaction);
        }
        
        String accountNumber = transaction.getSourceAccount().getAccountNumber();
        double amount = transaction.getAmount();
        
        if (transaction.getType() == TransactionType.WITHDRAWAL) {
            double todayTotal = dailyWithdrawals.getOrDefault(accountNumber, 0.0);
            if (todayTotal + amount > DAILY_WITHDRAWAL_LIMIT) {
                transaction.setFailureReason(
                    String.format("Daily withdrawal limit exceeded. Limit: $%.2f, Used today: $%.2f", 
                        DAILY_WITHDRAWAL_LIMIT, todayTotal)
                );
                return false;
            }
            dailyWithdrawals.put(accountNumber, todayTotal + amount);
        }
        
        if (transaction.getType() == TransactionType.TRANSFER) {
            double todayTotal = dailyTransfers.getOrDefault(accountNumber, 0.0);
            if (todayTotal + amount > DAILY_TRANSFER_LIMIT) {
                transaction.setFailureReason(
                    String.format("Daily transfer limit exceeded. Limit: $%.2f, Used today: $%.2f", 
                        DAILY_TRANSFER_LIMIT, todayTotal)
                );
                return false;
            }
            dailyTransfers.put(accountNumber, todayTotal + amount);
        }
        
        System.out.println("✓ Daily limit validation passed");
        return passToNext(transaction);
    }
}
