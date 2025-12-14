/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Transactions.Validattion;

import Transactions.Transaction;
import Transactions.TransactionType;

/**
 *
 * @author Touqa2003
 */
public class BalanceValidator extends TransactionValidator{
    @Override
    public boolean validate(Transaction transaction) {
        // Only check balance for withdrawals and transfers
        if (transaction.getType() == TransactionType.DEPOSIT) {
            System.out.println("✓ Balance check skipped (deposit)");
            return passToNext(transaction);
        }
        
        if (transaction.getSourceAccount() == null) {
            transaction.setFailureReason("Source account is null");
            return false;
        }
        
        double availableBalance = transaction.getSourceAccount().getBalance();
        double requiredAmount = transaction.getAmount();
        
        if (availableBalance < requiredAmount) {
            transaction.setFailureReason(
                String.format("Insufficient balance. Available: $%.2f, Required: $%.2f", 
                    availableBalance, requiredAmount)
            );
            return false;
        }
        
        System.out.println("✓ Balance validation passed");
        return passToNext(transaction);
    }

}
