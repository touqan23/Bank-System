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

public abstract class TransactionValidator {
    
    protected TransactionValidator next;

    public void setNext(TransactionValidator next) {
        this.next = next;
    }

    public abstract boolean validate(Transaction transaction);

    protected boolean passToNext(Transaction transaction) {
        if (next != null) {
            return next.validate(transaction);
        }
        return true; 
    }
    
}
