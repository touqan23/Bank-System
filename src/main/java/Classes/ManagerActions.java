package Classes;

import Account.Account;
import Account.AccountStore;
import Account.State.ActiveState;
import Account.State.ClosedState;
import Account.State.FrozenState;
import Account.State.SuspendedState;
import Customer.Support.SupportTicket;
import Customer.Support.TicketManager;

import java.util.List;

public class ManagerActions {

    // manager/admin
    private static void requireManagerOrAdmin(User actor) {
        Authorization.requireRole(actor, Role.MANAGER, Role.ADMIN);
    }

    // ===============================
    // View Accounts (Manager/Admin)
    // ===============================
    public static void viewAllAccounts(User actor, AccountStore store) {
        try {
            requireManagerOrAdmin(actor);

            if (store == null) {
                System.out.println("✗ Store is null.");
                return;
            }

            List<Account> accounts = store.getAllAccounts();
            System.out.println("\n=== ACCOUNTS (Manager View) ===");

            if (accounts.isEmpty()) {
                System.out.println("No accounts found.");
                return;
            }

            for (Account acc : accounts) {
                System.out.println(
                        acc.getAccountType() +
                                " | " + acc.getAccountNumber() +
                                " | Owner: " + acc.getOwner().getName() +
                                " | Balance: $" + acc.getBalance() +
                                " | State: " + acc.getState().getStateName()
                );
            }

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }

    // ===============================
    // Change Account State (Manager/Admin)
    // ===============================
    public static void changeAccountState(User actor, Account account, String state) {
        try {
            requireManagerOrAdmin(actor);

            if (account == null) {
                System.out.println("✗ Account is null.");
                return;
            }
            if (state == null) {
                System.out.println("✗ State is null.");
                return;
            }

            switch (state.toLowerCase()) {
                case "active" -> account.setState(new ActiveState());
                case "frozen" -> account.setState(new FrozenState());
                case "suspended" -> account.setState(new SuspendedState());
                case "closed" -> account.setState(new ClosedState());
                default -> {
                    System.out.println("✗ Unknown state: " + state);
                    return;
                }
            }

            System.out.println("✓ Manager changed account state -> " + account.getState().getStateName()
                    + " | Account: " + account.getAccountNumber());

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }

    // ===============================
    // Tickets (Manager/Admin)
    // ===============================
    public static void listAllTickets(User actor, TicketManager manager) {
        try {
            requireManagerOrAdmin(actor);

            if (manager == null) {
                System.out.println("✗ TicketManager is null.");
                return;
            }

            List<SupportTicket> tickets = manager.getAllTickets();
            System.out.println("\n=== TICKETS (Manager View) ===");

            if (tickets.isEmpty()) {
                System.out.println("No tickets.");
                return;
            }

            for (SupportTicket t : tickets) {
                System.out.println(t);
            }

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void advanceTicket(User actor, SupportTicket ticket) {
        try {
            requireManagerOrAdmin(actor);

            if (ticket == null) {
                System.out.println("✗ Ticket is null.");
                return;
            }

            String before = ticket.getStateName();
            ticket.advanceState();
            String after = ticket.getStateName();

            System.out.println("✓ Manager advanced ticket: " + before + " -> " + after);

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }
}
