/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Account;

import Classes.User;
import Account.State.AccountState;
import Account.State.ActiveState;
import Classes.Customer;
import Customer.Support.Observer.*;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Touqa2003
 */
public abstract class Account implements AccountSubject {

    protected String accountNumber;
    protected Customer owner;
    protected double balance;
    protected AccountState state;        //dynmaic to do state pattern

    ///
    /// Jamil Edit
    ///
    public List<AccountObserver> observers = new ArrayList<>();


    public Account(String accountNumber, Customer owner, double balance) {
        this.accountNumber = accountNumber;
        this.owner = owner;
        this.balance = balance;
        this.state = new ActiveState();

        new Notification(this);
        new Sms(this);
        new Email(this);

    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public User getOwner() {
        return owner;
    }

    public double getBalance() {
        return balance;
    }

    public AccountState getState() {
        return state;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public void setOwner(Customer owner) {
        this.owner = owner;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public void setState(AccountState state) {
        this.state = state;
    }

    //withdraw
    public abstract double deposite(double amount);

    public abstract double withdraw(double amount);

    public void transferMoney(Account destination, double amount) {
        if (destination == null) {
            System.out.println("Destination account cannot be null!");
            return;
        }

        if (amount <= 0) {
            System.out.println("Amount must be greater than zero!");
            return;
        }

        // Call withdraw ONLY for its side effect (balance change)
        double beforeBalance = this.balance;

        this.withdraw(amount);

        // Check if withdrawal actually happened
        if (this.balance < beforeBalance) {
            destination.deposite(amount); // ✅ deposit the amount, NOT withdraw return
            System.out.println("Successfully transferred " + amount + " from "
                    + this.getAccountNumber() + " to " + destination.getAccountNumber());
        } else {
            System.out.println("Transfer failed. Insufficient balance or operation not allowed.");
        }
    }


    public void display() {
        System.out.println("Acount number" + accountNumber);
        System.out.println("Acount Holder" + owner.getName());
        System.out.println("Balance" + balance);
        System.out.println("Account State" + state.getStateName());
    }

    ///////////////////composit design pattern
    public void add(Account account) {
        throw new UnsupportedOperationException(
                "Cannot add accounts to " + this.getClass().getSimpleName()
        );
    }

    /**
     * Remove a child account (only for composite nodes)
     *
     * @param account
     */
    public void remove(Account account) {
        throw new UnsupportedOperationException(
                "Cannot remove accounts from " + this.getClass().getSimpleName()
        );
    }

    /**
     * Get child accounts (only for composite nodes) Leaf nodes return empty
     * list
     *
     * @return
     */
    public List<Account> getChildren() {
        return new ArrayList<>();
    }

    /**
     * Check if this is a composite node
     *
     * @return
     */
    public boolean isComposite() {
        return false;
    }

    /**
     * Get account type name for display
     *
     * @return
     */
    public String getAccountType() {
        return this.getClass().getSimpleName();
    }



    ///
    /// Jamil Edit
    ///

    @Override
    public String getAccountName() {
        return owner.getName();
    }

    @Override
    public void subscribe(AccountObserver observer) {
        observers.add(observer);
    }

    @Override
    public void
    updateAll() {
        observers.forEach(
                observer -> {
                    observer.update(this.balance);
                }
        );
    }

}
