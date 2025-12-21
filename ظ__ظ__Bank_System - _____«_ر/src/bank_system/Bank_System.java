/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package bank_system;

import Account.Account;
import Account.AccountGroup;
import Account.State.ActiveState;
import Account.State.FrozenState;
import Account.State.SuspendedState;
import Account.Type.CheckingAccount;
import Account.Type.InvestmentAccount;
import Account.Type.LoanAccount;
import Account.Type.SavingAccount;
import Account.AccountStore;

import Classes.Customer;
import Classes.Reports.AdminReport;

// ✅ NEW IMPORTS (Reports Strategies)
import Classes.Reports.strategy.DailyTransactionsStrategy;
import Classes.Reports.strategy.AccountSummaryStrategy;
import Classes.Reports.strategy.AuditLogStrategy;

import Customer.Support.SupportTicket;
import Customer.Support.TicketManager;

import Transactions.Scheduled.ScheduleFrequency;
import Transactions.Transaction;
import Transactions.TransactionProcessor;
import Transactions.TransactionType;

import Classes.Admin;
import Classes.Authz;
import Classes.AdminActions;
import Classes.User;

import Classes.CustomerActions;
import Classes.Teller;
import Classes.TellerActions;

import Classes.Role;

// ✅ NEW IMPORTS (Manager)
import Classes.Manager;
import Classes.ManagerActions;

/**
 *
 * @author Touqa2003
 */
public class Bank_System {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {

        //*-------------------------Issuing the ticket and tracking its status
        TicketManager manager = new TicketManager();

        SupportTicket ticket =
                manager.createTicket("CUST-101",
                        "Transaction amount deducted incorrectly");
        SupportTicket adminTestTicket =
                manager.createTicket("CUST-200", "Card not working");
        ticket.advanceState(); // --> deploy Open change to In Progress
        ticket.advanceState(); // --> deploy In progress change to Resolved
        ticket.advanceState(); // --> deploy Resolved change to Closed

        System.out.println("Final State: " + ticket.getStateName());

        //------------------------------------------------------
        printHeader("WELCOME TO ADVANCED BANK MANAGEMENT SYSTEM");

        // Initialize Transaction Processor (Facade Pattern)
        TransactionProcessor processor = TransactionProcessor.getInstance();

        // ============================================
        // SCENARIO 1: CREATE CUSTOMERS
        // ============================================
        printSection("SCENARIO 1: Creating Bank Customers");

        Customer john = new Customer("ID-001", "John Smith");
        Customer sarah = new Customer("ID-002", "Sarah Johnson");
        Customer mike = new Customer("ID-003", "Mike Williams");

        System.out.println("✓ Created 3 customers: John, Sarah, Mike\n");

        // ✅ create admin early (so reports can use it)
        User admin = new Admin("ADM-001", "System Admin");

        // ============================================
        // SCENARIO 2: CREATE DIFFERENT ACCOUNT TYPES
        // ============================================
        printSection("SCENARIO 2: Creating Various Account Types");

        // John's accounts
        SavingAccount johnSavings = new SavingAccount("SAV-001", john, 10000);
        CheckingAccount johnChecking = new CheckingAccount("CHK-001", john, 5000, 1000);
        InvestmentAccount johnInvestment = new InvestmentAccount("INV-001", john, 20000);

        // Sarah's accounts
        SavingAccount sarahSavings = new SavingAccount("SAV-002", sarah, 15000);
        CheckingAccount sarahChecking = new CheckingAccount("CHK-002", sarah, 8000, 500);

        // Mike's accounts
        SavingAccount mikeSavings = new SavingAccount("SAV-003", mike, 3000);

        System.out.println("✓ John: Savings ($10,000), Checking ($5,000), Investment ($20,000)");
        System.out.println("✓ Sarah: Savings ($15,000), Checking ($8,000)");
        System.out.println("✓ Mike: Savings ($3,000)\n");

        // ✅ create store early (so reports can use it)
        AccountStore store = new AccountStore();
        store.addAccount(johnSavings);
        store.addAccount(johnChecking);
        store.addAccount(johnInvestment);
        store.addAccount(sarahSavings);
        store.addAccount(sarahChecking);
        store.addAccount(mikeSavings);

        // ============================================
        // SCENARIO 3: BASIC TRANSACTIONS (Using Facade)
        // ============================================
        printSection("SCENARIO 3: Processing Basic Transactions");

        // Deposit
        System.out.println("--- John deposits $2,000 to his savings ---");
        processor.deposit(john, johnSavings, 2000, "Monthly salary deposit");
        pause();

        // Withdrawal
        System.out.println("\n--- Sarah withdraws $500 from checking ---");
        processor.withdraw(sarah, sarahChecking, 500, "ATM withdrawal");
        pause();

        // Transfer
        System.out.println("\n--- John transfers $1,000 to Sarah ---");
        processor.transfer(john, johnChecking, sarahSavings, 1000, "Gift transfer");
        pause();

        // ============================================
        // SCENARIO 4: ACCOUNT GROUPS (Composite Pattern)
        // ============================================
        printSection("SCENARIO 4: Creating Account Groups (Composite Pattern)");

        // John's family accounts group
        AccountGroup johnFamilyAccounts = new AccountGroup("GRP-001", john, "John's Family Accounts");
        johnFamilyAccounts.add(johnSavings);
        johnFamilyAccounts.add(johnChecking);

        System.out.println("Created account group: John's Family Accounts");
        System.out.println("Total balance in group: $" + String.format("%.2f", johnFamilyAccounts.getBalance()));
        System.out.println("\nDisplaying group hierarchy:");
        johnFamilyAccounts.display();
        pause();

        // Deposit to entire group (distributes equally)
        System.out.println("\n--- Depositing $2,000 to John's account group ---");
        johnFamilyAccounts.deposite(2000);
        pause();

        // ============================================
        // SCENARIO 5: INVESTMENT ACCOUNT OPERATIONS
        // ============================================
        printSection("SCENARIO 5: Investment Account Operations");

        System.out.println("John's Investment Account Operations:");
        System.out.println("Initial cash balance: $" + johnInvestment.getBalance());

        System.out.println("\n--- Investing $10,000 in stocks ---");
        johnInvestment.invest(10000);

        System.out.println("\n--- Market goes up 15% ---");
        johnInvestment.updatePortfolio(0.15);

        System.out.println("\n--- Selling $5,000 worth of investments ---");
        johnInvestment.sellInvestment(5000);

        System.out.println("\n--- Final Investment Account Status ---");
        johnInvestment.display();
        pause();

        // ============================================
        // SCENARIO 6: LOAN ACCOUNT
        // ============================================
        printSection("SCENARIO 6: Creating and Managing Loan Account");

        System.out.println("Sarah applies for a $10,000 loan at 5% interest for 12 months");
        LoanAccount sarahLoan = new LoanAccount(
                10000,          // loan amount
                0.05,           // 5% interest
                "LOAN-001",     // account number
                sarah,          // owner
                12,             // 12 months
                sarahChecking   // payment source account
        );

        System.out.println("✓ Loan approved and deposited to checking account");
        System.out.println("Monthly payment: $" + String.format("%.2f", 10000 * 1.05 / 12));

        System.out.println("\n--- Making first loan payment ---");
        sarahLoan.deposite(875); // Monthly payment
        pause();

        // ============================================
        // SCENARIO 7: ACCOUNT STATE MANAGEMENT (State Pattern)
        // ============================================
        printSection("SCENARIO 7: Account State Management (State Pattern)");

        System.out.println("Mike's account is currently: " + mikeSavings.getState().getStateName());

        System.out.println("\n--- Attempting normal withdrawal ---");
        processor.withdraw(mike, mikeSavings, 500, "Normal withdrawal");

        System.out.println("\n--- Freezing Mike's account due to suspicious activity ---");
        mikeSavings.setState(new FrozenState());
        System.out.println("Account state changed to: " + mikeSavings.getState().getStateName());

        System.out.println("\n--- Attempting withdrawal from frozen account ---");
        processor.withdraw(mike, mikeSavings, 100, "Attempted withdrawal");

        System.out.println("\n--- Unfreezing account ---");
        mikeSavings.setState(new ActiveState());
        System.out.println("Account state changed to: " + mikeSavings.getState().getStateName());
        pause();

        // ============================================
// SCENARIO Xreport: ADMIN REPORT GENERATION
// ============================================
        printSection("SCENARIO X5: Admin Report Generation");

// 1) Customer tries (should fail)
        System.out.println("--- Customer tries to generate Daily Transactions Report ---");
        AdminReport dailyReportCustomer = new AdminReport(new DailyTransactionsStrategy());
        dailyReportCustomer.generate(john);
        pause();

// 2) Admin Daily (today only)
        System.out.println("\n--- Admin generates Daily Transactions Report ---");
        AdminReport dailyReport = new AdminReport(new DailyTransactionsStrategy());
        dailyReport.generate(admin);
        pause();

// 3) Admin Account Summary
        System.out.println("\n--- Admin generates Account Summary Report ---");
        AdminReport accountSummaryReport = new AdminReport(new AccountSummaryStrategy(store));
        accountSummaryReport.generate(admin);
        pause();

// 4) Admin Audit Detailed
        System.out.println("\n--- Admin generates Audit Log Report ---");
        AdminReport auditReport = new AdminReport(new AuditLogStrategy());
        auditReport.generate(admin);
        pause();

        // ============================================
        // SCENARIO adminnnnnnnnnnnnnn: ADMIN ACCOUNT STATE MANAGEMENT (RBAC)
        // ============================================
        printSection("SCENARIO X: Admin Changes Account State (RBAC)");

        System.out.println("--- Customer tries to freeze account ---");
        AdminActions.changeAccountState(john, mikeSavings, "frozen");
        pause();

        // محاولة سحب بعد التجميد (لازم تفشل)
        System.out.println("--- Attempt withdrawal from frozen account ---");
        processor.withdraw(mike, mikeSavings, 100, "Attempt after freeze");
        pause();

        // الأدمن يرجّع الحساب Active
        System.out.println("--- Admin reactivates Mike's account ---");
        AdminActions.changeAccountState(admin, mikeSavings, "active");
        pause();

        // ============================================
        // SCENARIO X2: ADMIN MANAGES SUPPORT TICKETS (RBAC)
        // ============================================
        printSection("SCENARIO X2: Admin Manages Support TICKETS (RBAC)");

        System.out.println("--- Customer tries to list tickets ---");
        AdminActions.listAllTickets(john, manager);
        pause();

        System.out.println("\n--- Admin lists all tickets ---");
        AdminActions.listAllTickets(admin, manager);
        pause();

        System.out.println("\n--- Admin advances the created ticket twice ---");
        AdminActions.advanceTicket(admin, ticket, 2);
        pause();

        System.out.println("\n--- Customer tries to advance ticket ---");
        AdminActions.advanceTicket(john, ticket);
        pause();

        System.out.println("\n--- Admin views updated ticket ---");
        AdminActions.printTicket(admin, ticket);
        pause();

        // ============================================
        // SCENARIO X3: ADMIN MANAGES ACCOUNTS (RBAC + Store)
        // ============================================
        printSection("SCENARIO X3: Admin Manages Accounts (RBAC + Store)");

        System.out.println("--- Customer tries to view all accounts ---");
        AdminActions.viewAllAccounts(john, store);
        pause();

        System.out.println("\n--- Admin views all accounts ---");
        AdminActions.viewAllAccounts(admin, store);
        pause();

        System.out.println("\n--- Customer tries to create new account ---");
        AdminActions.createAccount(
                john,
                store,
                new SavingAccount("SAV-999", john, 1234)
        );
        pause();

        System.out.println("\n--- Admin creates new account ---");
        AdminActions.createAccount(
                admin,
                store,
                new SavingAccount("SAV-888", john, 2000)
        );
        pause();

        System.out.println("\n--- Admin views all accounts after create ---");
        AdminActions.viewAllAccounts(admin, store);
        pause();

        System.out.println("\n--- Customer tries to delete account ---");
        AdminActions.deleteAccount(john, store, "SAV-888");
        pause();

        System.out.println("\n--- Admin deletes account ---");
        AdminActions.deleteAccount(admin, store, "SAV-888");
        pause();

        System.out.println("\n--- Admin views all accounts after delete ---");
        AdminActions.viewAllAccounts(admin, store);
        pause();

        // ============================================
        // ✅ NEW: SCENARIO X4: MANAGER (RBAC) - Shared Powers with Admin
        // ============================================
        printSection("SCENARIO X4: Manager Operations (RBAC)");

        User managerUser = new Manager("MGR-001", "Branch Manager");

        System.out.println("--- Customer tries to view accounts (Manager feature) ---");
        ManagerActions.viewAllAccounts(john, store);
        pause();

        System.out.println("\n--- Manager views all accounts ---");
        ManagerActions.viewAllAccounts(managerUser, store);
        pause();

        System.out.println("\n--- Manager freezes Mike's account ---");
        ManagerActions.changeAccountState(managerUser, mikeSavings, "frozen");
        pause();

        System.out.println("\n--- Manager lists all tickets ---");
        ManagerActions.listAllTickets(managerUser, manager);
        pause();

        System.out.println("\n--- Manager advances a ticket ---");
        ManagerActions.advanceTicket(managerUser, adminTestTicket);
        pause();

        System.out.println("\n--- Manager tries to create account (should NOT be allowed) ---");
        AdminActions.createAccount(managerUser, store, new SavingAccount("SAV-777", john, 777));
        pause();

        System.out.println("\n--- Manager tries to delete account (should NOT be allowed) ---");
        AdminActions.deleteAccount(managerUser, store, "SAV-001");
        pause();

        // ============================================
        // SCENARIO X5: CUSTOMER OPERATIONS (RBAC)
        // ============================================
        printSection("SCENARIO X5: Customer Operations (RBAC)");

        System.out.println("--- Customer views own balance ---");
        CustomerActions.viewBalance(john, johnSavings);
        pause();

        System.out.println("\n--- Customer tries to view other's balance ---");
        CustomerActions.viewBalance(john, sarahSavings);
        pause();

        System.out.println("\n--- Customer deposits to own account ---");
        CustomerActions.deposit(john, johnSavings, 500);
        pause();

        System.out.println("\n--- Customer withdraws from own account ---");
        CustomerActions.withdraw(john, johnSavings, 300);
        pause();

        System.out.println("\n--- Customer transfers money ---");
        CustomerActions.transferOwnMoney(john, johnSavings, sarahSavings, 400);
        pause();

        System.out.println("\n--- Customer creates support ticket ---");
        CustomerActions.createTicket(john, manager, "Problem with my last transfer");
        pause();

        System.out.println("\n--- Customer lists his tickets ---");
        CustomerActions.listMyTickets(john, manager);
        pause();

        // ============================================
        // SCENARIO X6: TELLER OPERATIONS (RBAC)
        // ============================================
        printSection("SCENARIO X6: Teller Operations (RBAC)");

        User teller = new Teller("TEL-001", "Front Desk Teller");

        System.out.println("--- Teller views all accounts ---");
        TellerActions.viewAllAccounts(teller, store);
        pause();

        System.out.println("\n--- Teller creates new account ---");
        TellerActions.createAccount(
                teller,
                store,
                new SavingAccount("SAV-555", mike, 1500)
        );
        pause();

        System.out.println("\n--- Teller deposits to customer account ---");
        TellerActions.depositToAccount(teller, mikeSavings, 700);
        pause();

        System.out.println("\n--- Teller withdraws from customer account ---");
        TellerActions.withdrawFromAccount(teller, mikeSavings, 200);
        pause();

        System.out.println("\n--- Teller tries to change account state (should fail) ---");
        AdminActions.changeAccountState(teller, mikeSavings, "frozen");
        pause();

        // ============================================
        // SCENARIO 8: VALIDATION CHAIN (Chain of Responsibility)
        // ============================================
        printSection("SCENARIO 8: Transaction Validation (Chain of Responsibility)");

        System.out.println("--- Test 1: Attempting to withdraw more than balance ---");
        processor.withdraw(mike, mikeSavings, 50000, "Large withdrawal attempt");
        pause();

        System.out.println("\n--- Test 2: Attempting to deposit negative amount ---");
        try {
            processor.deposit(john, johnSavings, -100, "Invalid deposit");
        } catch (Exception e) {
            System.out.println("✗ Exception caught: " + e.getMessage());
        }
        pause();

        System.out.println("\n--- Test 3: Attempting to transfer from suspended account ---");
        mikeSavings.setState(new SuspendedState());
        processor.transfer(mike, mikeSavings, johnSavings, 100, "Transfer attempt");
        mikeSavings.setState(new ActiveState()); // Reactivate
        pause();

        // ============================================
        // SCENARIO 9: SCHEDULED TRANSACTIONS (Command Pattern)
        // ============================================
        printSection("SCENARIO 9: Scheduled/Recurring Transactions");

        System.out.println("Setting up scheduled transactions:");

        Transaction monthlyLoanPayment = new Transaction(
                TransactionType.LOAN_PAYMENT,
                sarahChecking,
                null,
                875,
                "Monthly loan payment"
        );
        processor.scheduleTransaction(monthlyLoanPayment, ScheduleFrequency.MONTHLY);

        Transaction weeklySavings = new Transaction(
                TransactionType.DEPOSIT,
                null,
                johnSavings,
                200,
                "Weekly automatic savings"
        );
        processor.scheduleTransaction(weeklySavings, ScheduleFrequency.WEEKLY);

        System.out.println("\n✓ Scheduled transactions set up successfully");
        pause();

        // ============================================
        // SCENARIO 10: NESTED ACCOUNT GROUPS
        // ============================================
        printSection("SCENARIO 10: Nested Account Groups (Advanced Composite)");

        AccountGroup sarahAccounts = new AccountGroup("GRP-002", sarah, "Sarah's Accounts");
        sarahAccounts.add(sarahSavings);
        sarahAccounts.add(sarahChecking);

        AccountGroup familyPortfolio = new AccountGroup("GRP-MAIN", john, "Complete Family Portfolio");
        familyPortfolio.add(johnFamilyAccounts);
        familyPortfolio.add(sarahAccounts);
        familyPortfolio.add(johnInvestment);

        System.out.println("Created nested account group structure:");
        familyPortfolio.display();

        System.out.println("\n--- Portfolio Statistics ---");
        System.out.println("Total accounts in portfolio: " + familyPortfolio.getTotalAccountCount());
        System.out.println("Total portfolio value: $" + String.format("%.2f", familyPortfolio.getBalance()));
        pause();

        // ============================================
        // SCENARIO 11: COMPREHENSIVE TRANSACTION HISTORY
        // ============================================
        printSection("SCENARIO 11: Transaction History & Audit Logging");

        System.out.println("--- Complete Transaction History ---");
        processor.printTransactionHistory();
        pause();

        System.out.println("\n--- John's Account History ---");
        processor.printAccountHistory("SAV-001");
        pause();

        System.out.println("\n--- Sarah's Account History ---");
        processor.printAccountHistory("CHK-002");
        pause();

        // ============================================
        // SCENARIO 12: ACCOUNT SEARCH IN HIERARCHY
        // ============================================
        printSection("SCENARIO 12: Finding Accounts in Group Hierarchy");

        System.out.println("Searching for account CHK-001 in family portfolio...");

        Account foundAccount = familyPortfolio.findAccount("CHK-001");

        if (foundAccount != null) {
            System.out.println("✓ Account found!");
            System.out.println("Account Type: " + foundAccount.getAccountType());
            System.out.println("Account Number: " + foundAccount.getAccountNumber());
            System.out.println("Current Balance: $" + String.format("%.2f", foundAccount.getBalance()));
        }
        pause();

        // ============================================
        // SCENARIO 13: DAILY LIMIT TESTING
        // ============================================
        printSection("SCENARIO 13: Daily Transaction Limits");

        System.out.println("Testing daily withdrawal limits...");
        System.out.println("Daily limit: $5,000");

        processor.withdraw(john, johnChecking, 3000, "Large withdrawal 1");
        processor.withdraw(john, johnChecking, 2500, "Large withdrawal 2 (should exceed limit)");
        pause();

        // ============================================
        // SCENARIO 14: MULTIPLE TRANSFERS
        // ============================================
        printSection("SCENARIO 14: Multiple Transfers Between Accounts");

        System.out.println("--- John transfers money to multiple people ---");
        processor.transfer(john, johnSavings, sarahSavings, 500, "Gift for Sarah");
        processor.transfer(john, johnSavings, mikeSavings, 300, "Gift for Mike");
        pause();

        // ============================================
        // FINAL SUMMARY
        // ============================================
        printSection("FINAL ACCOUNT SUMMARY");

        System.out.println("╔════════════════════════════════════════════════════╗");
        System.out.println("║              JOHN'S ACCOUNTS                       ║");
        System.out.println("╚════════════════════════════════════════════════════╝");
        System.out.println("Savings:    $" + String.format("%.2f", johnSavings.getBalance()));
        System.out.println("Checking:   $" + String.format("%.2f", johnChecking.getBalance()));
        System.out.println("Investment: $" + String.format("%.2f", johnInvestment.getBalance()));
        System.out.println("Total:      $" + String.format("%.2f",
                johnSavings.getBalance() + johnChecking.getBalance() + johnInvestment.getBalance()));

        System.out.println("\n╔════════════════════════════════════════════════════╗");
        System.out.println("║              SARAH'S ACCOUNTS                      ║");
        System.out.println("╚════════════════════════════════════════════════════╝");
        System.out.println("Savings:  $" + String.format("%.2f", sarahSavings.getBalance()));
        System.out.println("Checking: $" + String.format("%.2f", sarahChecking.getBalance()));
        System.out.println("Total:    $" + String.format("%.2f",
                sarahSavings.getBalance() + sarahChecking.getBalance() + sarahChecking.getBalance()));

        System.out.println("\n╔════════════════════════════════════════════════════╗");
        System.out.println("║              MIKE'S ACCOUNTS                       ║");
        System.out.println("╚════════════════════════════════════════════════════╝");
        System.out.println("Savings: $" + String.format("%.2f", mikeSavings.getBalance()));

        System.out.println("\n╔════════════════════════════════════════════════════╗");
        System.out.println("║           DESIGN PATTERNS DEMONSTRATED             ║");
        System.out.println("╚════════════════════════════════════════════════════╝");
        System.out.println("✓ Facade Pattern         - TransactionProcessor");
        System.out.println("✓ Chain of Responsibility - Transaction Validators");
        System.out.println("✓ Strategy Pattern       - Transaction Executors");
        System.out.println("✓ State Pattern          - Account States");
        System.out.println("✓ Composite Pattern      - Account Groups");
        System.out.println("✓ Singleton Pattern      - Processor & Logger");
        System.out.println("✓ Command Pattern        - Scheduled Transactions");
        System.out.println("✓ Template Method        - Account base class");

        printFooter("BANK SYSTEM DEMO COMPLETED SUCCESSFULLY");
    }

    // ============================================
    // UTILITY METHODS FOR FORMATTING
    // ============================================

    private static void printHeader(String title) {
        System.out.println("\n");
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║  " + centerText(title, 55) + "  ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private static void printSection(String title) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println(title);
        System.out.println("=".repeat(60) + "\n");
    }

    private static void printFooter(String message) {
        System.out.println("\n");
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║  " + centerText(message, 55) + "  ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private static String centerText(String text, int width) {
        if (text.length() >= width) return text;
        int padding = (width - text.length()) / 2;
        return " ".repeat(padding) + text + " ".repeat(width - text.length() - padding);
    }

    private static void pause() {
        try {
            System.out.println("\n[Press Enter to continue...]");
            System.in.read();
            while (System.in.available() > 0) {
                System.in.read();
            }
        } catch (Exception e) {
            // Ignore
        }
    }
}
