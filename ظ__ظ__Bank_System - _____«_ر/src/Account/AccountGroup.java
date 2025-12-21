/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Account;

import Classes.Customer;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Touqa2003
 */
public class AccountGroup extends Account {

    private List<Account> Accounts;
    private String groupName;

    public AccountGroup(String accountNumber, Customer owner, String groupName) {
        super(accountNumber, owner, 0);
        this.groupName = groupName;
        this.Accounts = new ArrayList<>();
    }

    @Override
    public boolean isComposite() {
        return true;
    }

    @Override
    public void add(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("Cannot add null account to group");
        }

        if (account == this) {
            throw new IllegalArgumentException("Cannot add a group to itself");
        }

        // Check for circular reference (prevent infinite loops)
        if (account.isComposite() && containsInHierarchy((AccountGroup) account, this)) {
            throw new IllegalArgumentException("Cannot add group - would create circular reference");
        }

        Accounts.add(account);
        System.out.println("✓ Added " + account.getAccountType() + " ["
                + account.getAccountNumber() + "] to group '" + groupName + "'");
    }

    @Override
    public void remove(Account account) {
        if (Accounts.remove(account)) {
            System.out.println("✓ Removed " + account.getAccountType() + " ["
                    + account.getAccountNumber() + "] from group '" + groupName + "'");
        } else {
            System.out.println("✗ Account not found in group '" + groupName + "'");
        }
    }

    @Override
    public List<Account> getChildren() {
        // Return a copy to prevent external modification
        return new ArrayList<>(Accounts);
    }

    // ===== COMPOSITE OPERATIONS =====
    @Override
    public double getBalance() {
        double totalBalance = 0.0;

        for (Account account : Accounts) {
            totalBalance += account.getBalance();
            // If account is a group, this recursively gets its total balance
        }

        return totalBalance;
    }

    @Override
    public double deposite(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }

        if (Accounts.isEmpty()) {
            throw new IllegalStateException("Cannot deposit to empty account group");
        }

        double share = amount / Accounts.size();
        double totalDeposited = 0.0;

        System.out.println("\n>>> Depositing $" + String.format("%.2f", amount)
                + " to group '" + groupName + "'");
        System.out.println("    Distributing $" + String.format("%.2f", share)
                + " to each of " + Accounts.size() + " account(s)");

        for (Account account : Accounts) {
            try {
                account.deposite(share);
                totalDeposited += share;
            } catch (Exception e) {
                System.out.println("    ✗ Failed to deposit to "
                        + account.getAccountNumber() + ": " + e.getMessage());
            }
        }

        System.out.println("    Total deposited: $" + String.format("%.2f", totalDeposited));


        ///
        /// Edit By Jamil
        ///
        super.updateAll();

        return totalDeposited;
    }

    @Override
    public double withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }

        if (Accounts.isEmpty()) {
            throw new IllegalStateException("Cannot withdraw from empty account group");
        }

        double totalBalance = getBalance();

        if (amount > totalBalance) {
            throw new IllegalArgumentException(
                    "Insufficient balance in group. Available: $"
                    + String.format("%.2f", totalBalance)
            );
        }

        System.out.println("\n>>> Withdrawing $" + String.format("%.2f", amount)
                + " from group '" + groupName + "'");
        System.out.println("    Total group balance: $" + String.format("%.2f", totalBalance));

        double totalWithdrawn = 0.0;

        // Withdraw proportionally based on each account's share of total balance
        for (Account account : Accounts) {
            double accountBalance = account.getBalance();

            if (accountBalance <= 0) {
                continue; // Skip accounts with zero or negative balance
            }

            double proportion = accountBalance / totalBalance;
            double withdrawFromThis = amount * proportion;

            try {
                account.withdraw(withdrawFromThis);
                totalWithdrawn += withdrawFromThis;
                System.out.println("    ✓ Withdrew $" + String.format("%.2f", withdrawFromThis)
                        + " from " + account.getAccountNumber());
            } catch (Exception e) {
                System.out.println("    ✗ Failed to withdraw from "
                        + account.getAccountNumber() + ": " + e.getMessage());
            }
        }

        System.out.println("    Total withdrawn: $" + String.format("%.2f", totalWithdrawn));

        ///
        /// Edit By Jamil
        ///
        super.updateAll();

        return totalWithdrawn;
    }

    public String getGroupName() {
        return groupName;
    }

    ////helper functions 
    private boolean containsInHierarchy(AccountGroup groupToAdd, Account target) {
        for (Account child : groupToAdd.getChildren()) {
            if (child == target) {
                return true;
            }
            if (child.isComposite()) {
                if (containsInHierarchy((AccountGroup) child, target)) {
                    return true;
                }
            }
        }
        return false;
    }

    public int getTotalAccountCount() {
        int count = 0;
        for (Account account : Accounts) {
            if (account.isComposite()) {
                count += ((AccountGroup) account).getTotalAccountCount();
            } else {
                count++;
            }
        }
        return count;
    }

    /**
     * Get all leaf accounts (flattened list, excluding groups)
     */
    public List<Account> getAllLeafAccounts() {
        List<Account> leafAccounts = new ArrayList<>();

        for (Account account : Accounts) {
            if (account.isComposite()) {
                // Recursively get leaf accounts from nested groups
                leafAccounts.addAll(((AccountGroup) account).getAllLeafAccounts());
            } else {
                leafAccounts.add(account);
            }
        }

        return leafAccounts;
    }

    public Account findAccount(String accountNumber) {
        for (Account account : Accounts) {
            if (account.getAccountNumber().equals(accountNumber)) {
                return account;
            }

            if (account.isComposite()) {
                Account found = ((AccountGroup) account).findAccount(accountNumber);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static int displayDepth = 0;  // Shared across all instances

    @Override
    public void display() {
        String indent = "  ".repeat(displayDepth);  // "  ", "    ", "      "

        System.out.println(indent + "GROUP: " + groupName);

        displayDepth++;  // Increase for children
        for (Account account : Accounts) {
            account.display();
        }
        displayDepth--;  // Decrease when done
    }

}
