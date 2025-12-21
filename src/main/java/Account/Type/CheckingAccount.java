/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Account.Type;

import Account.Account;
import Classes.Customer;
import Customer.Support.Observer.Notification;
import Customer.Support.Observer.Sms;

/**
 *
 * @author Touqa2003
 */
public class CheckingAccount extends Account {

    private double overdraftlimite;

    public CheckingAccount(String accountNumber, Customer owner, double balance, double overdraftlimite) {
        super(accountNumber, owner, balance);
        this.overdraftlimite = overdraftlimite;
    }

    @Override
    public double deposite(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit must be positive");
        }

        balance += amount;

        System.out.println("New Balance = " + balance);
        ///
        /// Edit By Jamil
        ///
        super.updateAll();

        return balance;
    }

    ;

    @Override
    public double withdraw(double amount) {
        if (amount > balance + overdraftlimite) {
            System.out.println("Overdraft limit exceeded");
        }

        balance -= amount;
        System.out.println("New Balance = " + balance);

        ///
        /// Edit By Jamil
        ///
        super.updateAll();

        return balance;
    }

    public void displayInfo() {
        super.display();
        System.out.println("Checking Account ");
    }
}
