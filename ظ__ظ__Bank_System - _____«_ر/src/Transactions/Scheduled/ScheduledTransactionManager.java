/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Transactions.Scheduled;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Touqa2003
 */
public class ScheduledTransactionManager {
      private static ScheduledTransactionManager instance;
    private List<ScheduledTransaction> scheduledTransactions;
    
    private ScheduledTransactionManager() {
        this.scheduledTransactions = new ArrayList<>();
    }
    
    public static ScheduledTransactionManager getInstance() {
        if (instance == null) {
            instance = new ScheduledTransactionManager();
        }
        return instance;
    }
    
    public void addScheduledTransaction(ScheduledTransaction scheduled) {
        scheduledTransactions.add(scheduled);
        System.out.println("✓ Scheduled transaction added: " + scheduled.getScheduledId());
    }
    
    public void removeScheduledTransaction(String scheduledId) {
        scheduledTransactions.removeIf(st -> st.getScheduledId().equals(scheduledId));
        System.out.println("✓ Scheduled transaction removed: " + scheduledId);
    }
    
    public void processScheduledTransactions() {
        System.out.println("\n>>> Checking scheduled transactions...");
        
        for (ScheduledTransaction scheduled : scheduledTransactions) {
            if (scheduled.shouldExecute()) {
                scheduled.execute();
            }
        }
    }
    
    public List<ScheduledTransaction> getScheduledTransactions() {
        return new ArrayList<>(scheduledTransactions);
    }
}


