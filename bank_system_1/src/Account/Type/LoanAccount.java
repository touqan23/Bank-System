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
public class LoanAccount extends Account {

    private double loanAmount;
    private double interestRate;
    private int period;//مدة تسديد القرض
    public Account account;
    private double mounthlyPayment;
    private double remainingAmount;

    public LoanAccount(double loanAmount, double interestRate, String accountNumber, Customer owner, int period, Account account) {
        super(accountNumber, owner, -loanAmount);
        this.loanAmount = loanAmount;
        this.interestRate = interestRate;
        this.period = period;
        this.account = account;

        double total = loanAmount + (loanAmount * this.interestRate);
        this.mounthlyPayment = total / period;
        this.remainingAmount = total;

    }

    @Override
    public double deposite(double amount) {
        if (remainingAmount == 0) {
            System.out.println("Loan already paid of");
            return 0;
        }

        double payment = Math.min(mounthlyPayment, remainingAmount);

        if (account != null) {
            account.withdraw(payment);
        } else {
            if (amount <= 0) {
                throw new IllegalArgumentException("Deposit must be positive");
            }

            remainingAmount += amount;

            System.out.println("New Balance = " + balance);
            return remainingAmount;
        }

        ///
        /// Edit By Jamil
        ///
        super.updateAll();

        return remainingAmount +=payment;
        
    }

   
        
//        public void deductMonthly() {
//        if (remainingAmount == 0) {
//            System.out.println("Loan already paid of");
//            return;
//        }
//
//        double payment = Math.min(mounthlyPayment, remainingAmount);
//
//        if (account != null) {
//            account.withdraw(payment);
//        } else {
//            deposite(payment);
//        }
//
//        //remainingAmount +=payment;
//    }

    @Override
    public double withdraw(double amount) {
        System.out.println("You can not withdraw using loan Account");

        ///
        /// Edit By Jamil
        ///
        super.updateAll();

        return amount;
    }

    public void displayInfo() {
        super.display();
        System.out.println("Loan Account ");
    }

}
