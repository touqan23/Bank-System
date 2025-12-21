package Classes;

import Account.Account;
import Customer.Support.SupportTicket;
import Customer.Support.TicketManager;

import java.util.List;

public class CustomerActions {

    // =========================
    // BALANCE (OWN)
    // =========================
    public static void viewBalance(User actor, Account account) {
        try {
            Authorization.requireRole(actor, Role.CUSTOMER);

            if (account == null) { System.out.println("✗ Account is null."); return; }
            if (!isOwner(actor, account)) { denyOwner(); return; }

            if (!account.getState().canViewBalance(account)) {
                System.out.println("✗ Cannot view balance while state is: " + account.getState().getStateName());
                return;
            }

            System.out.println("✓ Balance for " + account.getAccountNumber() + " = $" + account.getBalance());

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }

    // =========================
    // DEPOSIT (OWN)
    // =========================
    public static void deposit(User actor, Account account, double amount) {
        try {
            Authorization.requireRole(actor, Role.CUSTOMER);

            if (account == null) { System.out.println("✗ Account is null."); return; }
            if (!isOwner(actor, account)) { denyOwner(); return; }

            if (amount <= 0) { System.out.println("✗ Amount must be > 0"); return; }

            if (!account.getState().canDeposit(account)) {
                System.out.println("✗ Cannot deposit while state is: " + account.getState().getStateName());
                return;
            }

            account.deposite(amount);
            System.out.println("✓ Customer deposited $" + amount + " to " + account.getAccountNumber());

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }

    // =========================
    // WITHDRAW (OWN)
    // =========================
    public static void withdraw(User actor, Account account, double amount) {
        try {
            Authorization.requireRole(actor, Role.CUSTOMER);

            if (account == null) { System.out.println("✗ Account is null."); return; }
            if (!isOwner(actor, account)) { denyOwner(); return; }

            if (amount <= 0) { System.out.println("✗ Amount must be > 0"); return; }

            if (!account.getState().canWithdraw(account)) {
                System.out.println("✗ Cannot withdraw while state is: " + account.getState().getStateName());
                return;
            }

            // نفّذ السحب
            account.withdraw(amount);

            // ✅ اطبع المبلغ الصح
            System.out.println("✓ Customer withdrew $" + amount + " from " + account.getAccountNumber());

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }


    // =========================
    // TRANSFER (OWN -> ANY)
    // =========================
    public static void transferOwnMoney(User actor, Account from, Account to, double amount) {
        try {
            Authorization.requireRole(actor, Role.CUSTOMER);

            if (from == null || to == null) { System.out.println("✗ Account is null."); return; }
            if (!isOwner(actor, from)) { System.out.println("✗ You can only transfer from your own account."); return; }
            if (amount <= 0) { System.out.println("✗ Amount must be > 0"); return; }

            // transferMoney internally calls withdraw() + deposite()
            from.transferMoney(to, amount);

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }

    // =========================
    // TICKETS (OWN)
    // =========================
    public static void createTicket(User actor, TicketManager manager, String description) {
        try {
            Authorization.requireRole(actor, Role.CUSTOMER);

            if (manager == null) { System.out.println("✗ TicketManager is null."); return; }
            if (description == null || description.isBlank()) { System.out.println("✗ Empty description."); return; }

            manager.createTicket(actor.getIdNumber(), description);
            System.out.println("✓ Customer created a ticket.");

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void listMyTickets(User actor, TicketManager manager) {
        try {
            Authorization.requireRole(actor, Role.CUSTOMER);

            if (manager == null) { System.out.println("✗ TicketManager is null."); return; }

            List<SupportTicket> tickets = manager.getAllTickets();
            System.out.println("\n=== MY TICKETS ===");

            boolean any = false;
            for (SupportTicket t : tickets) {
                if (actor.getIdNumber().equals(t.getCustomerId())) {
                    System.out.println(t);
                    any = true;
                }
            }
            if (!any) System.out.println("No tickets for this customer.");

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }

    // =========================
    // Helpers
    // =========================
    private static boolean isOwner(User actor, Account account) {
        if (account.getOwner() == null) return false;
        return actor.getIdNumber().equals(account.getOwner().getIdNumber());
    }

    private static void denyOwner() {
        System.out.println("✗ Access denied: not owner of this account");
    }
}
