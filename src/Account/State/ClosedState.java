/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Account.State;

import Account.Account;

/**
 *
 * @author Touqa2003
 */
public class ClosedState implements AccountState{
     
    @Override
    public boolean canDeposit(Account account){
        return false;
    }
    
    @Override
    public boolean canWithdraw(Account account){
        return false;
    }
    
     @Override
    public boolean canViewBalance(Account account){
        return false;
    }
    
    @Override
    public String getStateName(){
        return "Closed";
    }
}
