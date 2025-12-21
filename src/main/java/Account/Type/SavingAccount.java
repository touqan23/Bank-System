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
public  class SavingAccount extends Account{

    public SavingAccount(String accountNumber, Customer owner, double balance) {
        super(accountNumber, owner, balance);
    }
    
        @Override
        public double deposite (double amount){
            if(amount <= 0){
                throw  new IllegalArgumentException("Deposit must be positive");
            }
            
          balance += amount;
          
            System.out.println("New Balance = " + balance );
            ///
            /// Edit By Jamil
            ///
            super.updateAll();

            return balance;
        }

    @Override
    public double withdraw(double amount){
        if(balance ==0 ){
            System.out.println("You Can Not withdraw because the account is empty");
        }
        if(amount>balance){
            System.out.println("Not enough balance in saving account");
        }
        
        balance-= amount;
        System.out.println("New Balance = " + balance);

        ///
        /// Edit By Jamil
        ///
        super.updateAll();

        return balance;
    }
        
   public void displayInfo(){
       super.display();
       System.out.println("Saving Account ");
   }
    
}

// class InsufficientBalanceException extends Exception{
//    public InsufficientBalanceException(String message){
//        super(message);
//    }
//}
