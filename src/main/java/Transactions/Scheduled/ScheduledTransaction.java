/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Transactions.Scheduled;

import Transactions.Transaction;
import java.time.LocalDateTime;

/**
 *
 * @author Touqa2003
 */


public class ScheduledTransaction {
 private String scheduledId;
    private Transaction transaction;
    private ScheduleFrequency frequency;
    private LocalDateTime nextExecutionTime;
    private boolean active;
    
    public ScheduledTransaction(Transaction transaction, ScheduleFrequency frequency) {
        this.scheduledId = "SCH-" + System.currentTimeMillis();
        this.transaction = transaction;
        this.frequency = frequency;
        this.nextExecutionTime = calculateNextExecution();
        this.active = true;
    }
    
    private LocalDateTime calculateNextExecution() {
        LocalDateTime now = LocalDateTime.now();
        
        switch (frequency) {
            case DAILY:
                return now.plusDays(1);
            case WEEKLY:
                return now.plusWeeks(1);
            case MONTHLY:
                return now.plusMonths(1);
            case YEARLY:
                return now.plusYears(1);
            default:
                return now.plusDays(1);
        }
    }
    
    public boolean shouldExecute() {
        return active && LocalDateTime.now().isAfter(nextExecutionTime);
    }
    
    public void execute() {
        // This would trigger the transaction processor
        System.out.println("Executing scheduled transaction: " + scheduledId);
        nextExecutionTime = calculateNextExecution();
    }
    
    // Getters and Setters
    public String getScheduledId() { return scheduledId; }
    public Transaction getTransaction() { return transaction; }
    public ScheduleFrequency getFrequency() { return frequency; }
    public LocalDateTime getNextExecutionTime() { return nextExecutionTime; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

}

