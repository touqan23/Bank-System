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
public class DepositExecutor implements TransactionExecutor{
    @Override
    public boolean execute(Transaction transaction) {
        try {
            transaction.getDestinationAccount().deposite(transaction.getAmount());
            System.out.println("✓ Deposit executed successfully");

            return true;
        } catch (Exception e) {
            transaction.setFailureReason("Deposit execution failed: " + e.getMessage());
            return false;
        }
    }
}
