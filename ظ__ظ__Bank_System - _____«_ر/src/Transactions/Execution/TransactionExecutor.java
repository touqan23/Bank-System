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
public interface TransactionExecutor {
    boolean execute(Transaction transaction);
}
