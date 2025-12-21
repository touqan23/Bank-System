/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Transactions.Execution;

import Transactions.Transaction;

/**
 *
 * @author Touqa2003
 */
public class TransferExecutor implements TransactionExecutor{
     @Override
    public boolean execute(Transaction transaction) {
        try {
            // Withdraw from source
            transaction.getSourceAccount().withdraw(transaction.getAmount());
            
            // Deposit to destination
            transaction.getDestinationAccount().deposite(transaction.getAmount());
            
            System.out.println("✓ Transfer executed successfully");

            return true;
        } catch (Exception e) {
            // Rollback if needed
            transaction.setFailureReason("Transfer execution failed: " + e.getMessage());
            return false;
        }
    }
}
