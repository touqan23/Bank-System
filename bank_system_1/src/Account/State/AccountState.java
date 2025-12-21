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
public interface AccountState {
    boolean canDeposit(Account account);
    boolean canWithdraw(Account account);
    boolean canViewBalance(Account account);
    
    String getStateName();
}
