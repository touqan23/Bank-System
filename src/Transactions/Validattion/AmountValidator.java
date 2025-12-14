/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Transactions.Validattion;

import Transactions.Transaction;

/**
 *
 * @author Touqa2003
 */
public class AmountValidator extends TransactionValidator{
    private static final double MIN_AMOUNT = 0.01;
    private static final double MAX_AMOUNT = 1000000.00;

    @Override
    public boolean validate(Transaction transaction) {
        double amount = transaction.getAmount();
        
        if (amount < MIN_AMOUNT) {
            transaction.setFailureReason("Amount too small. Minimum: $" + MIN_AMOUNT);
            return false;
        }
        
        if (amount > MAX_AMOUNT) {
            transaction.setFailureReason("Amount exceeds limit. Maximum: $" + MAX_AMOUNT);
            return false;
        }
        
        System.out.println("✓ Amount validation passed");
        return passToNext(transaction);
    }
}
