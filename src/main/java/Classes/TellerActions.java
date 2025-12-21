package Classes;

import Account.Account;
import Account.AccountStore;

import java.util.List;

public class TellerActions {

    // Teller + (Manager/Admin كمان بيمرّوا)
    private static void requireTeller(User actor) {
        Authorization.requireRole(actor, Role.TELLER, Role.MANAGER, Role.ADMIN);
    }

    public static void viewAllAccounts(User actor, AccountStore store) {
        try {
            requireTeller(actor);

            if (store == null) { System.out.println("✗ Store is null."); return; }

            List<Account> accounts = store.getAllAccounts();
            System.out.println("\n=== ACCOUNTS (Teller View) ===");

            if (accounts.isEmpty()) { System.out.println("No accounts found."); return; }

            for (Account acc : accounts) {
                System.out.println(
                        acc.getAccountType()
                                + " | " + acc.getAccountNumber()
                                + " | Owner: " + (acc.getOwner() != null ? acc.getOwner().getName() : "N/A")
                                + " | Balance: $" + acc.getBalance()
                                + " | State: " + acc.getState().getStateName()
                );
            }

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void createAccount(User actor, AccountStore store, Account account) {
        try {
            requireTeller(actor);

            if (store == null) { System.out.println("✗ Store is null."); return; }
            if (account == null) { System.out.println("✗ Account is null."); return; }

            store.addAccount(account);
            System.out.println("✓ Teller created account: " + account.getAccountNumber());

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void depositToAccount(User actor, Account account, double amount) {
        try {
            requireTeller(actor);

            if (account == null) { System.out.println("✗ Account is null."); return; }
            if (amount <= 0) { System.out.println("✗ Amount must be > 0"); return; }

            if (!account.getState().canDeposit(account)) {
                System.out.println("✗ Cannot deposit while state is: " + account.getState().getStateName());
                return;
            }

            account.deposite(amount);
            System.out.println("✓ Teller deposited $" + amount + " to " + account.getAccountNumber());

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void withdrawFromAccount(User actor, Account account, double amount) {
        try {
            requireTeller(actor);

            if (account == null) { System.out.println("✗ Account is null."); return; }
            if (amount <= 0) { System.out.println("✗ Amount must be > 0"); return; }

            if (!account.getState().canWithdraw(account)) {
                System.out.println("✗ Cannot withdraw while state is: " + account.getState().getStateName());
                return;
            }

            double withdrawn = account.withdraw(amount);
            if (withdrawn > 0) {
                System.out.println("✓ Teller withdrew $" + withdrawn + " from " + account.getAccountNumber());
            } else {
                System.out.println("✗ Withdraw failed.");
            }

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }
}
