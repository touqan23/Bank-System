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

public class AdminActions {

    // ===============================
    // Account State
    // ===============================
    public static void changeAccountState(User actor, Account account, String state) {
        try {
            Authorization.requireRole(actor, Role.ADMIN);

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

            System.out.println("✓ Admin changed account state -> " + account.getState().getStateName()
                    + " | Account: " + account.getAccountNumber());

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }

    // ===============================
    // Accounts CRUD via Store
    // ===============================
    public static void viewAllAccounts(User actor, AccountStore store) {
        try {
            Authorization.requireRole(actor, Role.ADMIN);

            if (store == null) {
                System.out.println("✗ Store is null.");
                return;
            }

            List<Account> accounts = store.getAllAccounts();
            System.out.println("\n=== ALL ACCOUNTS IN SYSTEM ===");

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

    public static void createAccount(User actor, AccountStore store, Account account) {
        try {
            Authorization.requireRole(actor, Role.ADMIN);

            if (store == null) {
                System.out.println("✗ Store is null.");
                return;
            }
            if (account == null) {
                System.out.println("✗ Account is null.");
                return;
            }

            store.addAccount(account);
            System.out.println("✓ Admin created account: " + account.getAccountNumber());

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void deleteAccount(User actor, AccountStore store, String accountNumber) {
        try {
            Authorization.requireRole(actor, Role.ADMIN);

            if (store == null) {
                System.out.println("✗ Store is null.");
                return;
            }
            if (accountNumber == null || accountNumber.isBlank()) {
                System.out.println("✗ Account number is empty.");
                return;
            }

            Account removed = store.removeAccount(accountNumber);
            if (removed == null) {
                System.out.println("✗ Account not found: " + accountNumber);
            } else {
                System.out.println("✓ Admin deleted account: " + accountNumber);
            }

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }

    // ===============================
    // Tickets
    // ===============================
    public static void listAllTickets(User actor, TicketManager manager) {
        try {
            Authorization.requireRole(actor, Role.ADMIN);

            if (manager == null) {
                System.out.println("✗ TicketManager is null.");
                return;
            }

            List<SupportTicket> tickets = manager.getAllTickets();
            System.out.println("\n=== ALL SUPPORT TICKETS ===");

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
            Authorization.requireRole(actor, Role.ADMIN);

            if (ticket == null) {
                System.out.println("✗ Ticket is null.");
                return;
            }

            String before = ticket.getStateName();
            ticket.advanceState();
            String after = ticket.getStateName();

            System.out.println("✓ Admin advanced ticket: " + before + " -> " + after);

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void advanceTicket(User actor, SupportTicket ticket, int times) {
        if (times <= 0) return;
        for (int i = 0; i < times; i++) {
            advanceTicket(actor, ticket);
        }
    }
    public static void printTicket(User actor, SupportTicket ticket) {
        try {
            Authorization.requireRole(actor, Role.ADMIN);

            if (ticket == null) {
                System.out.println("✗ Ticket is null.");
                return;
            }

            System.out.println(ticket);
            System.out.println("State: " + ticket.getStateName());

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }

}
