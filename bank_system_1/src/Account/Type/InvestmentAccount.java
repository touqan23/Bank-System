/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Account.Type;

import Account.Account;
import Classes.Customer;

/**
 *
 * @author Touqa2003
 */
public class InvestmentAccount extends Account {

    private double portfolioValue;  // قيمة الاستثمار (الأسهم/الصناديق/السندات)

    public InvestmentAccount(String accountNumber, Customer owner, double initialBalance) {
        super(accountNumber, owner, initialBalance);
        this.portfolioValue = 0;
    }

    // -------------------------------
    //      Cash Deposit
    // -------------------------------
    @Override
    public double deposite(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit must be positive.");
        }

        balance += amount;
        System.out.println("Cash Balance updated: " + balance);

        ///
        /// Edit By Jamil
        ///
        super.updateAll();

        return balance;
    }

    // -------------------------------
    //      Cash Withdraw
    // -------------------------------
    @Override
    public double withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdraw must be positive.");
        }

        if (amount > balance) {
            System.out.println("Not enough cash to withdraw.");
            return balance;
        }

        balance -= amount;
        System.out.println("Cash Balance after withdrawal: " + balance);

        ///
        /// Edit By Jamil
        ///
        super.updateAll();

        return balance;
    }

    // -------------------------------
    //      Invest (buy)
    //      من الكاش → إلى الاستثمار
    // -------------------------------
    public void invest(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Investment must be positive.");
        }
        if (amount > balance) {
            System.out.println("Not enough cash to invest.");
            return;
        }

        balance -= amount;
        portfolioValue += amount;

        System.out.println("Invested: " + amount);
        System.out.println("Portfolio Value: " + portfolioValue);

        ///
        /// Edit By Jamil
        ///
        super.updateAll();
    }

    // -------------------------------
    //      Sell Investment (New)
    //      من الاستثمار → إلى الكاش
    // -------------------------------
    public void sellInvestment(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Sell amount must be positive.");
        }

        if (amount > portfolioValue) {
            System.out.println("Not enough investment value to sell.");
            return;
        }

        portfolioValue -= amount;
        balance += amount;

        System.out.println("Sold investment amount: " + amount);
        System.out.println("Portfolio Value now: " + portfolioValue);
        System.out.println("Cash Balance now: " + balance);

        ///
        /// Edit By Jamil
        ///
        super.updateAll();
    }

    // -------------------------------
    //      Update Portfolio Value
    //      تحديث القيمة حسب السوق
    // -------------------------------
    public void updatePortfolio(double percent) {
        double change = portfolioValue * percent;
        portfolioValue += change;

        System.out.println("Portfolio updated by " + (percent * 100) + "%");
        System.out.println("New Portfolio Value: " + portfolioValue);
    }

    // -------------------------------
    //      Display Info
    // -------------------------------
    @Override
    public void display() {
        super.display();
        System.out.println("Investment Account");
        System.out.println("Cash Balance: " + balance);
        System.out.println("Portfolio Value: " + portfolioValue);
    }
}
