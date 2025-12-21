/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Transactions.Validattion;

import Account.Account;
import Transactions.Transaction;

/**
 *
 * @author Touqa2003
 */
public class AccountStateValidator extends TransactionValidator{
     @Override
    public boolean validate(Transaction transaction) {
        // Check source account state
        if (transaction.getSourceAccount() != null) {
            Account source = transaction.getSourceAccount();
            String state = source.getState().getStateName();
            
            if (!state.equalsIgnoreCase("Active")) {
                transaction.setFailureReason(
                    "Source account is not active. Current state: " + state
                );
                return false;
            }
        }
        
        // Check destination account state
        if (transaction.getDestinationAccount() != null) {
            Account dest = transaction.getDestinationAccount();
            String state = dest.getState().getStateName();
            
            if (!state.equalsIgnoreCase("Active")) {
                transaction.setFailureReason(
                    "Destination account is not active. Current state: " + state
                );
                return false;
            }
        }
        
        System.out.println("✓ Account state validation passed");
        return passToNext(transaction);
    }
}
