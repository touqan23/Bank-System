package org.example;

import Account.*;
import Account.Type.*;
import Classes.*;
import Customer.Support.*;
import Transactions.*;
import Transactions.Scheduled.*;
import Classes.Reports.*;
import Classes.Reports.strategy.*;

import java.util.Scanner;
import java.util.List;

public class Main {

    private static Scanner scanner = new Scanner(System.in);
    private static AccountStore accountStore = new AccountStore();
    private static TicketManager ticketManager = new TicketManager();
    private static TransactionProcessor transactionProcessor = TransactionProcessor.getInstance();
    private static ScheduledTransactionManager scheduledManager = ScheduledTransactionManager.getInstance();

    // Sample users
    private static Customer customer1;
    private static Customer customer2;
    private static Admin admin;
    private static Manager manager;
    private static Teller teller;

    // Sample accounts
    private static SavingAccount savingAcc1;
    private static CheckingAccount checkingAcc1;
    private static SavingAccount savingAcc2;
    private static InvestmentAccount investmentAcc1;

    public static void main(String[] args) {
        initializeSystem();

        System.out.println("╔═══════════════════════════════════════════════════╗");
        System.out.println("║     WELCOME TO THE BANKING MANAGEMENT SYSTEM      ║");
        System.out.println("╚═══════════════════════════════════════════════════╝\n");

        boolean exitSystem = false;

        while (!exitSystem) {
            User currentUser = login();

            if (currentUser == null) {
                System.out.println("\n✗ Login failed.");
                System.out.print("Do you want to try again? (yes/no): ");
                scanner.nextLine();
                String retry = scanner.nextLine();
                if (!retry.equalsIgnoreCase("yes")) {
                    exitSystem = true;
                }
                continue;
            }

            System.out.println("\n✓ Login successful! Welcome, " + currentUser.getName() + " (" + currentUser.getRole() + ")\n");

            boolean logout = false;
            while (!logout) {
                logout = showMenuForRole(currentUser);
            }

            System.out.println("\n✓ Logged out successfully!\n");
        }

        System.out.println("\n╔═══════════════════════════════════════════════════╗");
        System.out.println("║          THANK YOU FOR USING OUR SYSTEM           ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");

        scanner.close();
    }

    private static void initializeSystem() {
        // Create users
        customer1 = new Customer("C001", "John Smith");
        customer2 = new Customer("C002", "Alice Johnson");
        admin = new Admin("A001", "Admin Mike");
        manager = new Manager("M001", "Manager Sarah");
        teller = new Teller("T001", "Teller Bob");

        // Create accounts
        savingAcc1 = new SavingAccount("SAV-001", customer1, 5000.0);
        checkingAcc1 = new CheckingAccount("CHK-001", customer1, 3000.0, 1000.0);
        savingAcc2 = new SavingAccount("SAV-002", customer2, 10000.0);
        investmentAcc1 = new InvestmentAccount("INV-001", customer1, 2000.0);

        // Add accounts to store
        accountStore.addAccount(savingAcc1);
        accountStore.addAccount(checkingAcc1);
        accountStore.addAccount(savingAcc2);
        accountStore.addAccount(investmentAcc1);

        System.out.println("✓ System initialized with sample data...\n");
    }

    private static User login() {
        System.out.println("\n═══════════════ LOGIN ═══════════════");
        System.out.println("Available Users:");
        System.out.println("1. Customer - John Smith (ID: C001)");
        System.out.println("2. Customer - Alice Johnson (ID: C002)");
        System.out.println("3. Admin - Admin Mike (ID: A001)");
        System.out.println("4. Manager - Manager Sarah (ID: M001)");
        System.out.println("5. Teller - Teller Bob (ID: T001)");
        System.out.println("0. Exit System");
        System.out.print("\nSelect user (0-5): ");

        int choice = getIntInput();

        switch (choice) {
            case 1: return customer1;
            case 2: return customer2;
            case 3: return admin;
            case 4: return manager;
            case 5: return teller;
            case 0: return null;
            default:
                System.out.println("Invalid choice!");
                return null;
        }
    }

    private static boolean showMenuForRole(User user) {
        switch (user.getRole()) {
            case CUSTOMER:
                return showCustomerMenu((Customer) user);
            case ADMIN:
                return showAdminMenu((Admin) user);
            case MANAGER:
                return showManagerMenu((Manager) user);
            case TELLER:
                return showTellerMenu((Teller) user);
            default:
                System.out.println("Unknown role!");
                return true;
        }
    }

    // ═══════════════════════════════════════════════════════════
    //                    CUSTOMER MENU
    // ═══════════════════════════════════════════════════════════
    private static boolean showCustomerMenu(Customer customer) {
        System.out.println("\n╔═══════════════════════════════════════════════════╗");
        System.out.println("║              CUSTOMER MENU                        ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");
        System.out.println("1. View My Accounts");
        System.out.println("2. View Account Balance");
        System.out.println("3. Deposit Money (via Transaction Processor)");
        System.out.println("4. Withdraw Money (via Transaction Processor)");
        System.out.println("5. Transfer Money (via Transaction Processor)");
        System.out.println("6. View Transaction History");
        System.out.println("7. Schedule Recurring Transaction");
        System.out.println("8. View Scheduled Transactions");
        System.out.println("9. Investment Operations (if applicable)");
        System.out.println("10. Create Support Ticket");
        System.out.println("11. View My Support Tickets");
        System.out.println("12. Logout");
        System.out.print("\nEnter choice: ");

        int choice = getIntInput();

        switch (choice) {
            case 1:
                viewMyAccounts(customer);
                break;
            case 2:
                viewAccountBalance(customer);
                break;
            case 3:
                customerDepositViaProcessor(customer);
                break;
            case 4:
                customerWithdrawViaProcessor(customer);
                break;
            case 5:
                customerTransferViaProcessor(customer);
                break;
            case 6:
                customerViewTransactionHistory(customer);
                break;
            case 7:
                customerScheduleTransaction(customer);
                break;
            case 8:
                customerViewScheduledTransactions();
                break;
            case 9:
                customerInvestmentOperations(customer);
                break;
            case 10:
                createSupportTicket(customer);
                break;
            case 11:
                viewMyTickets(customer);
                break;
            case 12:
                return true; // Logout
            default:
                System.out.println("Invalid choice!");
        }

        return false;
    }

    private static void viewMyAccounts(Customer customer) {
        System.out.println("\n═══════════ MY ACCOUNTS ═══════════");
        boolean found = false;

        for (Account acc : accountStore.getAllAccounts()) {
            if (acc.getOwner().getIdNumber().equals(customer.getIdNumber())) {
                System.out.println("\n" + acc.getAccountType() + " [" + acc.getAccountNumber() + "]");
                System.out.println("Balance: $" + String.format("%.2f", acc.getBalance()));
                System.out.println("State: " + acc.getState().getStateName());

                // Special info for investment accounts
                if (acc instanceof InvestmentAccount) {
                    System.out.println("(Investment Account - use option 9 for investment operations)");
                }
                found = true;
            }
        }

        if (!found) {
            System.out.println("No accounts found.");
        }
    }

    private static void viewAccountBalance(Customer customer) {
        Account account = selectMyAccount(customer);
        if (account != null) {
            CustomerActions.viewBalance(customer, account);
        }
    }

    private static void customerDepositViaProcessor(Customer customer) {
        System.out.println("\n═══════════ DEPOSIT MONEY ═══════════");
        Account account = selectMyAccount(customer);
        if (account == null) return;

        System.out.print("Enter amount to deposit: $");
        double amount = getDoubleInput();

        System.out.print("Enter description (optional): ");
        scanner.nextLine();
        String description = scanner.nextLine();
        if (description.trim().isEmpty()) {
            description = "Customer deposit";
        }

        // Use TransactionProcessor with full validation
        boolean success = transactionProcessor.deposit(customer, account, amount, description);

        if (success) {
            System.out.println("\n✓ Deposit completed successfully!");
        } else {
            System.out.println("\n✗ Deposit failed! Check validation errors above.");
        }
    }

    private static void customerWithdrawViaProcessor(Customer customer) {
        System.out.println("\n═══════════ WITHDRAW MONEY ═══════════");
        Account account = selectMyAccount(customer);
        if (account == null) return;

        System.out.print("Enter amount to withdraw: $");
        double amount = getDoubleInput();

        System.out.print("Enter description (optional): ");
        scanner.nextLine();
        String description = scanner.nextLine();
        if (description.trim().isEmpty()) {
            description = "Customer withdrawal";
        }

        // Use TransactionProcessor with full validation
        boolean success = transactionProcessor.withdraw(customer, account, amount, description);

        if (success) {
            System.out.println("\n✓ Withdrawal completed successfully!");
        } else {
            System.out.println("\n✗ Withdrawal failed! Check validation errors above.");
        }
    }

    private static void customerTransferViaProcessor(Customer customer) {
        System.out.println("\n═══════════ TRANSFER MONEY ═══════════");

        System.out.println("\nSelect SOURCE account (your account):");
        Account fromAccount = selectMyAccount(customer);
        if (fromAccount == null) return;

        System.out.println("\nSelect DESTINATION account:");
        Account toAccount = selectAnyAccount();
        if (toAccount == null) return;

        System.out.print("Enter amount to transfer: $");
        double amount = getDoubleInput();

        System.out.print("Enter description (optional): ");
        scanner.nextLine();
        String description = scanner.nextLine();
        if (description.trim().isEmpty()) {
            description = "Customer transfer";
        }

        // Use TransactionProcessor with full validation
        boolean success = transactionProcessor.transfer(customer, fromAccount, toAccount, amount, description);

        if (success) {
            System.out.println("\n✓ Transfer completed successfully!");
        } else {
            System.out.println("\n✗ Transfer failed! Check validation errors above.");
        }
    }

    private static void customerViewTransactionHistory(Customer customer) {
        System.out.println("\n═══════════ MY TRANSACTION HISTORY ═══════════");
        System.out.println("1. All My Transactions");
        System.out.println("2. Specific Account");
        System.out.print("Select: ");

        int choice = getIntInput();

        if (choice == 2) {
            Account account = selectMyAccount(customer);
            if (account != null) {
                transactionProcessor.printAccountHistory(account.getAccountNumber());
            }
        } else {
            // Show all transactions for customer's accounts
            boolean found = false;
            for (Account acc : accountStore.getAllAccounts()) {
                if (acc.getOwner().getIdNumber().equals(customer.getIdNumber())) {
                    System.out.println("\n--- Account: " + acc.getAccountNumber() + " ---");
                    transactionProcessor.printAccountHistory(acc.getAccountNumber());
                    found = true;
                }
            }
            if (!found) {
                System.out.println("No transactions found.");
            }
        }
    }

    private static void customerScheduleTransaction(Customer customer) {
        System.out.println("\n═══════════ SCHEDULE RECURRING TRANSACTION ═══════════");
        System.out.println("1. Schedule Deposit");
        System.out.println("2. Schedule Withdrawal");
        System.out.println("3. Schedule Transfer");
        System.out.print("Select transaction type: ");

        int type = getIntInput();

        Transaction transaction = null;

        switch (type) {
            case 1: // Deposit
                Account depositAcc = selectMyAccount(customer);
                if (depositAcc == null) return;

                System.out.print("Amount: $");
                double depositAmount = getDoubleInput();

                transaction = new Transaction(
                        TransactionType.DEPOSIT,
                        null,
                        depositAcc,
                        depositAmount,
                        "Scheduled deposit"
                );
                transaction.setActor(customer.getIdNumber(), customer.getName(), customer.getRole().toString());
                break;

            case 2: // Withdrawal
                Account withdrawAcc = selectMyAccount(customer);
                if (withdrawAcc == null) return;

                System.out.print("Amount: $");
                double withdrawAmount = getDoubleInput();

                transaction = new Transaction(
                        TransactionType.WITHDRAWAL,
                        withdrawAcc,
                        null,
                        withdrawAmount,
                        "Scheduled withdrawal"
                );
                transaction.setActor(customer.getIdNumber(), customer.getName(), customer.getRole().toString());
                break;

            case 3: // Transfer
                System.out.println("Select SOURCE account:");
                Account from = selectMyAccount(customer);
                if (from == null) return;

                System.out.println("Select DESTINATION account:");
                Account to = selectAnyAccount();
                if (to == null) return;

                System.out.print("Amount: $");
                double transferAmount = getDoubleInput();

                transaction = new Transaction(
                        TransactionType.TRANSFER,
                        from,
                        to,
                        transferAmount,
                        "Scheduled transfer"
                );
                transaction.setActor(customer.getIdNumber(), customer.getName(), customer.getRole().toString());
                break;

            default:
                System.out.println("Invalid transaction type!");
                return;
        }

        // Select frequency
        System.out.println("\nSelect frequency:");
        System.out.println("1. Daily");
        System.out.println("2. Weekly");
        System.out.println("3. Monthly");
        System.out.println("4. Yearly");
        System.out.print("Select: ");

        int freqChoice = getIntInput();
        ScheduleFrequency frequency;

        switch (freqChoice) {
            case 1: frequency = ScheduleFrequency.DAILY; break;
            case 2: frequency = ScheduleFrequency.WEEKLY; break;
            case 3: frequency = ScheduleFrequency.MONTHLY; break;
            case 4: frequency = ScheduleFrequency.YEARLY; break;
            default:
                System.out.println("Invalid frequency!");
                return;
        }

        transactionProcessor.scheduleTransaction(transaction, frequency);
        System.out.println("\n✓ Transaction scheduled successfully!");
    }

    private static void customerViewScheduledTransactions() {
        System.out.println("\n═══════════ SCHEDULED TRANSACTIONS ═══════════");
        List<ScheduledTransaction> scheduled = scheduledManager.getScheduledTransactions();

        if (scheduled.isEmpty()) {
            System.out.println("No scheduled transactions.");
            return;
        }

        for (int i = 0; i < scheduled.size(); i++) {
            ScheduledTransaction st = scheduled.get(i);
            System.out.println("\n" + (i + 1) + ". ID: " + st.getScheduledId());
            System.out.println("   Type: " + st.getTransaction().getType());
            System.out.println("   Amount: $" + String.format("%.2f", st.getTransaction().getAmount()));
            System.out.println("   Frequency: " + st.getFrequency());
            System.out.println("   Next Execution: " + st.getNextExecutionTime());
            System.out.println("   Active: " + st.isActive());
        }
    }

    private static void customerInvestmentOperations(Customer customer) {
        System.out.println("\n═══════════ INVESTMENT OPERATIONS ═══════════");

        // Find investment accounts
        Account investmentAcc = null;
        for (Account acc : accountStore.getAllAccounts()) {
            if (acc.getOwner().getIdNumber().equals(customer.getIdNumber()) &&
                    acc instanceof InvestmentAccount) {
                investmentAcc = acc;
                break;
            }
        }

        if (investmentAcc == null) {
            System.out.println("You don't have an investment account.");
            return;
        }

        InvestmentAccount invAcc = (InvestmentAccount) investmentAcc;

        System.out.println("Account: " + invAcc.getAccountNumber());
        System.out.println("Cash Balance: $" + String.format("%.2f", invAcc.getBalance()));

        System.out.println("\n1. Invest (Buy)");
        System.out.println("2. Sell Investment");
        System.out.println("3. Update Portfolio Value");
        System.out.print("Select: ");

        int choice = getIntInput();

        switch (choice) {
            case 1:
                System.out.print("Amount to invest: $");
                double investAmount = getDoubleInput();
                invAcc.invest(investAmount);
                break;

            case 2:
                System.out.print("Amount to sell: $");
                double sellAmount = getDoubleInput();
                invAcc.sellInvestment(sellAmount);
                break;

            case 3:
                System.out.print("Enter market change percentage (e.g., 0.05 for +5%, -0.03 for -3%): ");
                double percent = getDoubleInput();
                invAcc.updatePortfolio(percent);
                break;

            default:
                System.out.println("Invalid choice!");
        }
    }

    private static void createSupportTicket(Customer customer) {
        System.out.println("\n═══════════ CREATE SUPPORT TICKET ═══════════");
        System.out.print("Enter issue description: ");
        scanner.nextLine();
        String description = scanner.nextLine();

        CustomerActions.createTicket(customer, ticketManager, description);
    }

    private static void viewMyTickets(Customer customer) {
        CustomerActions.listMyTickets(customer, ticketManager);
    }

    // ═══════════════════════════════════════════════════════════
    //                    TELLER MENU
    // ═══════════════════════════════════════════════════════════
    private static boolean showTellerMenu(Teller teller) {
        System.out.println("\n╔═══════════════════════════════════════════════════╗");
        System.out.println("║                TELLER MENU                        ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");
        System.out.println("1. View All Accounts");
        System.out.println("2. Create New Account");
        System.out.println("3. Process Deposit Transaction");
        System.out.println("4. Process Withdrawal Transaction");
        System.out.println("5. Process Transfer Transaction");
        System.out.println("6. View Transaction History");
        System.out.println("7. Logout");
        System.out.print("\nEnter choice: ");

        int choice = getIntInput();

        switch (choice) {
            case 1:
                TellerActions.viewAllAccounts(teller, accountStore);
                break;
            case 2:
                tellerCreateAccount(teller);
                break;
            case 3:
                tellerProcessDeposit(teller);
                break;
            case 4:
                tellerProcessWithdrawal(teller);
                break;
            case 5:
                tellerProcessTransfer(teller);
                break;
            case 6:
                viewTransactionHistory();
                break;
            case 7:
                return true; // Logout
            default:
                System.out.println("Invalid choice!");
        }

        return false;
    }

    private static void tellerCreateAccount(Teller teller) {
        System.out.println("\n═══════════ CREATE NEW ACCOUNT ═══════════");
        System.out.println("1. Saving Account");
        System.out.println("2. Checking Account");
        System.out.println("3. Investment Account");
        System.out.print("Select account type: ");

        int type = getIntInput();

        System.out.print("Enter account number: ");
        scanner.nextLine();
        String accountNumber = scanner.nextLine();

        System.out.println("\nSelect customer:");
        System.out.println("1. " + customer1.getName() + " (" + customer1.getIdNumber() + ")");
        System.out.println("2. " + customer2.getName() + " (" + customer2.getIdNumber() + ")");
        System.out.print("Select: ");
        int custChoice = getIntInput();
        Customer owner = (custChoice == 1) ? customer1 : customer2;

        System.out.print("Enter initial balance: $");
        double balance = getDoubleInput();

        Account newAccount = null;

        switch (type) {
            case 1:
                newAccount = new SavingAccount(accountNumber, owner, balance);
                break;
            case 2:
                System.out.print("Enter overdraft limit: $");
                double overdraft = getDoubleInput();
                newAccount = new CheckingAccount(accountNumber, owner, balance, overdraft);
                break;
            case 3:
                newAccount = new InvestmentAccount(accountNumber, owner, balance);
                break;
            default:
                System.out.println("Invalid account type!");
                return;
        }

        TellerActions.createAccount(teller, accountStore, newAccount);
    }

    private static void tellerProcessDeposit(Teller teller) {
        System.out.println("\n═══════════ PROCESS DEPOSIT ═══════════");
        Account account = selectAnyAccount();
        if (account == null) return;

        System.out.print("Enter amount to deposit: $");
        double amount = getDoubleInput();

        System.out.print("Enter description: ");
        scanner.nextLine();
        String description = scanner.nextLine();

        boolean success = transactionProcessor.deposit(teller, account, amount, description);

        if (success) {
            System.out.println("\n✓ Deposit transaction completed!");
        } else {
            System.out.println("\n✗ Deposit transaction failed!");
        }
    }

    private static void tellerProcessWithdrawal(Teller teller) {
        System.out.println("\n═══════════ PROCESS WITHDRAWAL ═══════════");
        Account account = selectAnyAccount();
        if (account == null) return;

        System.out.print("Enter amount to withdraw: $");
        double amount = getDoubleInput();

        System.out.print("Enter description: ");
        scanner.nextLine();
        String description = scanner.nextLine();

        boolean success = transactionProcessor.withdraw(teller, account, amount, description);

        if (success) {
            System.out.println("\n✓ Withdrawal transaction completed!");
        } else {
            System.out.println("\n✗ Withdrawal transaction failed!");
        }
    }

    private static void tellerProcessTransfer(Teller teller) {
        System.out.println("\n═══════════ PROCESS TRANSFER ═══════════");

        System.out.println("Select SOURCE account:");
        Account from = selectAnyAccount();
        if (from == null) return;

        System.out.println("Select DESTINATION account:");
        Account to = selectAnyAccount();
        if (to == null) return;

        System.out.print("Enter amount to transfer: $");
        double amount = getDoubleInput();

        System.out.print("Enter description: ");
        scanner.nextLine();
        String description = scanner.nextLine();

        boolean success = transactionProcessor.transfer(teller, from, to, amount, description);

        if (success) {
            System.out.println("\n✓ Transfer transaction completed!");
        } else {
            System.out.println("\n✗ Transfer transaction failed!");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //                    MANAGER MENU
    // ═══════════════════════════════════════════════════════════
    private static boolean showManagerMenu(Manager manager) {
        System.out.println("\n╔═══════════════════════════════════════════════════╗");
        System.out.println("║               MANAGER MENU                        ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");
        System.out.println("1. View All Accounts");
        System.out.println("2. Change Account State");
        System.out.println("3. View All Support Tickets");
        System.out.println("4. Advance Support Ticket");
        System.out.println("5. View Transaction History");
        System.out.println("6. View Scheduled Transactions");
        System.out.println("7. Process Scheduled Transactions Now");
        System.out.println("8. Logout");
        System.out.print("\nEnter choice: ");

        int choice = getIntInput();

        switch (choice) {
            case 1:
                ManagerActions.viewAllAccounts(manager, accountStore);
                break;
            case 2:
                managerChangeAccountState(manager);
                break;
            case 3:
                ManagerActions.listAllTickets(manager, ticketManager);
                break;
            case 4:
                managerAdvanceTicket(manager);
                break;
            case 5:
                viewTransactionHistory();
                break;
            case 6:
                viewAllScheduledTransactions();
                break;
            case 7:
                processScheduledTransactionsNow();
                break;
            case 8:
                return true; // Logout
            default:
                System.out.println("Invalid choice!");
        }

        return false;
    }

    private static void managerChangeAccountState(Manager manager) {
        Account account = selectAnyAccount();
        if (account == null) return;

        System.out.println("\n═══════════ CHANGE ACCOUNT STATE ═══════════");
        System.out.println("Current state: " + account.getState().getStateName());
        System.out.println("\n1. Active");
        System.out.println("2. Frozen");
        System.out.println("3. Suspended");
        System.out.println("4. Closed");
        System.out.print("Select new state: ");

        int stateChoice = getIntInput();
        String state = "";

        switch (stateChoice) {
            case 1: state = "active"; break;
            case 2: state = "frozen"; break;
            case 3: state = "suspended"; break;
            case 4: state = "closed"; break;
            default:
                System.out.println("Invalid state!");
                return;
        }

        ManagerActions.changeAccountState(manager, account, state);
    }

    private static void managerAdvanceTicket(Manager manager) {
        ManagerActions.listAllTickets(manager, ticketManager);

        System.out.print("\nEnter ticket number to advance (0 to cancel): ");
        int ticketNum = getIntInput();

        if (ticketNum > 0 && ticketNum <= ticketManager.getAllTickets().size()) {
            SupportTicket ticket = ticketManager.getAllTickets().get(ticketNum - 1);
            ManagerActions.advanceTicket(manager, ticket);
        }
    }

    private static void viewAllScheduledTransactions() {
        System.out.println("\n═══════════ ALL SCHEDULED TRANSACTIONS ═══════════");
        List<ScheduledTransaction> scheduled = scheduledManager.getScheduledTransactions();

        if (scheduled.isEmpty()) {
            System.out.println("No scheduled transactions.");
            return;
        }

        for (int i = 0; i < scheduled.size(); i++) {
            ScheduledTransaction st = scheduled.get(i);
            System.out.println("\n" + (i + 1) + ". ID: " + st.getScheduledId());
            System.out.println("   Type: " + st.getTransaction().getType());
            System.out.println("   Amount: $" + String.format("%.2f", st.getTransaction().getAmount()));
            System.out.println("   Frequency: " + st.getFrequency());
            System.out.println("   Next Execution: " + st.getNextExecutionTime());
            System.out.println("   Active: " + st.isActive());
        }
    }

    private static void processScheduledTransactionsNow() {
        System.out.println("\n═══════════ PROCESSING SCHEDULED TRANSACTIONS ═══════════");
        scheduledManager.processScheduledTransactions();
        System.out.println("\n✓ Processing complete!");
    }

    private static void viewTransactionHistory() {
        System.out.println("\n═══════════ TRANSACTION HISTORY ═══════════");
        System.out.println("1. All Transactions");
        System.out.println("2. Specific Account");
        System.out.print("Select: ");

        int choice = getIntInput();

        if (choice == 1) {
            transactionProcessor.printTransactionHistory();
        } else if (choice == 2) {
            Account account = selectAnyAccount();
            if (account != null) {
                transactionProcessor.printAccountHistory(account.getAccountNumber());
            }
        }
    }

    // ═══════════════════════════════════════════════════════════
    //                    ADMIN MENU
    // ═══════════════════════════════════════════════════════════
    private static boolean showAdminMenu(Admin admin) {
        System.out.println("\n╔═══════════════════════════════════════════════════╗");
        System.out.println("║                 ADMIN MENU                        ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");
        System.out.println("1. View All Accounts");
        System.out.println("2. Create New Account");
        System.out.println("3. Delete Account");
        System.out.println("4. Change Account State");
        System.out.println("5. View All Support Tickets");
        System.out.println("6. Advance Support Ticket");
        System.out.println("7. Generate Reports");
        System.out.println("8. View Transaction History");
        System.out.println("9. View Scheduled Transactions");
        System.out.println("10. Manage Scheduled Transactions");
        System.out.println("11. Create Account Group (Composite)");
        System.out.println("12. Logout");
        System.out.print("\nEnter choice: ");

        int choice = getIntInput();

        switch (choice) {
            case 1:
                AdminActions.viewAllAccounts(admin, accountStore);
                break;
            case 2:
                adminCreateAccount(admin);
                break;
            case 3:
                adminDeleteAccount(admin);
                break;
            case 4:
                adminChangeAccountState(admin);
                break;
            case 5:
                AdminActions.listAllTickets(admin, ticketManager);
                break;
            case 6:
                adminAdvanceTicket(admin);
                break;
            case 7:
                adminGenerateReports(admin);
                break;
            case 8:
                viewTransactionHistory();
                break;
            case 9:
                viewAllScheduledTransactions();
                break;
            case 10:
                adminManageScheduledTransactions();
                break;
            case 11:
                adminCreateAccountGroup(admin);
                break;
            case 12:
                return true; // Logout
            default:
                System.out.println("Invalid choice!");
        }

        return false;
    }

    private static void adminCreateAccount(Admin admin) {
        System.out.println("\n═══════════ CREATE NEW ACCOUNT ═══════════");
        System.out.println("1. Saving Account");
        System.out.println("2. Checking Account");
        System.out.println("3. Investment Account");
        System.out.println("4. Loan Account");
        System.out.print("Select account type: ");

        int type = getIntInput();

        System.out.print("Enter account number: ");
        scanner.nextLine();
        String accountNumber = scanner.nextLine();

        System.out.println("\nSelect customer:");
        System.out.println("1. " + customer1.getName() + " (" + customer1.getIdNumber() + ")");
        System.out.println("2. " + customer2.getName() + " (" + customer2.getIdNumber() + ")");
        System.out.print("Select: ");
        int custChoice = getIntInput();
        Customer owner = (custChoice == 1) ? customer1 : customer2;

        System.out.print("Enter initial balance: $");
        double balance = getDoubleInput();

        Account newAccount = null;

        switch (type) {
            case 1:
                newAccount = new SavingAccount(accountNumber, owner, balance);
                break;
            case 2:
                System.out.print("Enter overdraft limit: $");
                double overdraft = getDoubleInput();
                newAccount = new CheckingAccount(accountNumber, owner, balance, overdraft);
                break;
            case 3:
                newAccount = new InvestmentAccount(accountNumber, owner, balance);
                break;
            case 4:
                System.out.print("Enter loan amount: $");
                double loanAmount = getDoubleInput();
                System.out.print("Enter interest rate (e.g., 0.05 for 5%): ");
                double interestRate = getDoubleInput();
                System.out.print("Enter period (months): ");
                int period = getIntInput();

                System.out.println("Select source account for loan payments:");
                Account sourceAccount = selectAnyAccount();

                newAccount = new LoanAccount(loanAmount, interestRate, accountNumber, owner, period, sourceAccount);
                break;
            default:
                System.out.println("Invalid account type!");
                return;
        }

        AdminActions.createAccount(admin, accountStore, newAccount);
    }

    private static void adminDeleteAccount(Admin admin) {
        Account account = selectAnyAccount();
        if (account == null) return;

        System.out.print("Are you sure you want to delete account " + account.getAccountNumber() + "? (yes/no): ");
        scanner.nextLine();
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("yes")) {
            AdminActions.deleteAccount(admin, accountStore, account.getAccountNumber());
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private static void adminChangeAccountState(Admin admin) {
        Account account = selectAnyAccount();
        if (account == null) return;

        System.out.println("\n═══════════ CHANGE ACCOUNT STATE ═══════════");
        System.out.println("Current state: " + account.getState().getStateName());
        System.out.println("\n1. Active");
        System.out.println("2. Frozen");
        System.out.println("3. Suspended");
        System.out.println("4. Closed");
        System.out.print("Select new state: ");

        int stateChoice = getIntInput();
        String state = "";

        switch (stateChoice) {
            case 1: state = "active"; break;
            case 2: state = "frozen"; break;
            case 3: state = "suspended"; break;
            case 4: state = "closed"; break;
            default:
                System.out.println("Invalid state!");
                return;
        }

        AdminActions.changeAccountState(admin, account, state);
    }

    private static void adminAdvanceTicket(Admin admin) {
        AdminActions.listAllTickets(admin, ticketManager);

        System.out.print("\nEnter ticket number to advance (0 to cancel): ");
        int ticketNum = getIntInput();

        if (ticketNum > 0 && ticketNum <= ticketManager.getAllTickets().size()) {
            SupportTicket ticket = ticketManager.getAllTickets().get(ticketNum - 1);
            AdminActions.advanceTicket(admin, ticket);
        }
    }

    private static void adminGenerateReports(Admin admin) {
        System.out.println("\n═══════════ GENERATE REPORTS ═══════════");
        System.out.println("1. Account Summary Report");
        System.out.println("2. Audit Log Report (Detailed with Actor Info)");
        System.out.println("3. Daily Transactions Report");
        System.out.print("Select report type: ");

        int reportChoice = getIntInput();

        ReportDataStrategy strategy;

        switch (reportChoice) {
            case 1:
                strategy = new AccountSummaryStrategy(accountStore);
                break;
            case 2:
                strategy = new AuditLogStrategy();
                break;
            case 3:
                strategy = new DailyTransactionsStrategy();
                break;
            default:
                System.out.println("Invalid report type!");
                return;
        }

        AdminReport report = new AdminReport(strategy);
        report.generate(admin);
    }

    private static void adminManageScheduledTransactions() {
        System.out.println("\n═══════════ MANAGE SCHEDULED TRANSACTIONS ═══════════");

        List<ScheduledTransaction> scheduled = scheduledManager.getScheduledTransactions();

        if (scheduled.isEmpty()) {
            System.out.println("No scheduled transactions.");
            return;
        }

        for (int i = 0; i < scheduled.size(); i++) {
            ScheduledTransaction st = scheduled.get(i);
            System.out.println("\n" + (i + 1) + ". ID: " + st.getScheduledId());
            System.out.println("   Type: " + st.getTransaction().getType());
            System.out.println("   Amount: $" + String.format("%.2f", st.getTransaction().getAmount()));
            System.out.println("   Frequency: " + st.getFrequency());
            System.out.println("   Active: " + st.isActive());
        }

        System.out.print("\nEnter transaction number to toggle active/inactive (0 to cancel): ");
        int num = getIntInput();

        if (num > 0 && num <= scheduled.size()) {
            ScheduledTransaction st = scheduled.get(num - 1);
            st.setActive(!st.isActive());
            System.out.println("✓ Transaction is now " + (st.isActive() ? "ACTIVE" : "INACTIVE"));
        }
    }

    private static void adminCreateAccountGroup(Admin admin) {
        System.out.println("\n═══════════ CREATE ACCOUNT GROUP (COMPOSITE) ═══════════");
        System.out.print("Enter group account number: ");
        scanner.nextLine();
        String groupNumber = scanner.nextLine();

        System.out.print("Enter group name: ");
        String groupName = scanner.nextLine();

        System.out.println("\nSelect customer for group:");
        System.out.println("1. " + customer1.getName() + " (" + customer1.getIdNumber() + ")");
        System.out.println("2. " + customer2.getName() + " (" + customer2.getIdNumber() + ")");
        System.out.print("Select: ");
        int custChoice = getIntInput();
        Customer owner = (custChoice == 1) ? customer1 : customer2;

        AccountGroup group = new AccountGroup(groupNumber, owner, groupName);

        System.out.println("\nAdd accounts to group:");
        boolean addingAccounts = true;

        while (addingAccounts) {
            System.out.print("\nAdd another account? (yes/no): ");
            scanner.nextLine();
            String response = scanner.nextLine();

            if (!response.equalsIgnoreCase("yes")) {
                addingAccounts = false;
            } else {
                Account acc = selectAnyAccount();
                if (acc != null) {
                    try {
                        group.add(acc);
                    } catch (Exception e) {
                        System.out.println("✗ Error: " + e.getMessage());
                    }
                }
            }
        }

        AdminActions.createAccount(admin, accountStore, group);

        System.out.println("\n✓ Account group created!");
        System.out.println("Total accounts in group: " + group.getChildren().size());
        System.out.println("Total group balance: $" + String.format("%.2f", group.getBalance()));
    }

    // ═══════════════════════════════════════════════════════════
    //                    HELPER METHODS
    // ═══════════════════════════════════════════════════════════

    private static Account selectMyAccount(Customer customer) {
        System.out.println("\n═══════════ SELECT YOUR ACCOUNT ═══════════");
        int index = 1;

        for (Account acc : accountStore.getAllAccounts()) {
            if (acc.getOwner().getIdNumber().equals(customer.getIdNumber())) {
                System.out.println(index + ". " + acc.getAccountType() + " [" + acc.getAccountNumber() + "] - $" +
                        String.format("%.2f", acc.getBalance()) + " (" + acc.getState().getStateName() + ")");
                index++;
            }
        }

        if (index == 1) {
            System.out.println("No accounts found.");
            return null;
        }

        System.out.print("\nSelect account (or 0 to cancel): ");
        int choice = getIntInput();

        if (choice == 0) return null;

        index = 1;
        for (Account acc : accountStore.getAllAccounts()) {
            if (acc.getOwner().getIdNumber().equals(customer.getIdNumber())) {
                if (index == choice) {
                    return acc;
                }
                index++;
            }
        }

        System.out.println("Invalid selection!");
        return null;
    }

    private static Account selectAnyAccount() {
        System.out.println("\n═══════════ SELECT ACCOUNT ═══════════");

        var accounts = accountStore.getAllAccounts();
        if (accounts.isEmpty()) {
            System.out.println("No accounts available.");
            return null;
        }

        for (int i = 0; i < accounts.size(); i++) {
            Account acc = accounts.get(i);
            System.out.println((i + 1) + ". " + acc.getAccountType() + " [" + acc.getAccountNumber() + "] - " +
                    acc.getOwner().getName() + " - $" + String.format("%.2f", acc.getBalance()) +
                    " (" + acc.getState().getStateName() + ")");
        }

        System.out.print("\nSelect account (or 0 to cancel): ");
        int choice = getIntInput();

        if (choice == 0 || choice > accounts.size()) {
            return null;
        }

        return accounts.get(choice - 1);
    }

    private static int getIntInput() {
        while (!scanner.hasNextInt()) {
            System.out.print("Invalid input! Enter a number: ");
            scanner.next();
        }
        int value = scanner.nextInt();
        return value;
    }

    private static double getDoubleInput() {
        while (!scanner.hasNextDouble()) {
            System.out.print("Invalid input! Enter a number: ");
            scanner.next();
        }
        double value = scanner.nextDouble();
        return value;
    }
}