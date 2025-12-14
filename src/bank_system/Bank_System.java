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
import Classes.Customer;
import Transactions.Scheduled.ScheduleFrequency;
import Transactions.Transaction;
import Transactions.TransactionProcessor;
import Transactions.TransactionType;

/**
 *
 * @author Touqa2003
 */
public class Bank_System {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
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

        // ============================================
        // SCENARIO 3: BASIC TRANSACTIONS (Using Facade)
        // ============================================
        printSection("SCENARIO 3: Processing Basic Transactions");

        // Deposit
        System.out.println("--- John deposits $2,000 to his savings ---");
        processor.deposit(johnSavings, 2000, "Monthly salary deposit");
        pause();

        // Withdrawal
        System.out.println("\n--- Sarah withdraws $500 from checking ---");
        processor.withdraw(sarahChecking, 500, "ATM withdrawal");
        pause();

        // Transfer
        System.out.println("\n--- John transfers $1,000 to Sarah ---");
        processor.transfer(johnChecking, sarahSavings, 1000, "Gift transfer");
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
                10000, // loan amount
                0.05, // 5% interest
                "LOAN-001", // account number
                sarah, // owner
                12, // 12 months
                sarahChecking // payment source account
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
        processor.withdraw(mikeSavings, 500, "Normal withdrawal");

        System.out.println("\n--- Freezing Mike's account due to suspicious activity ---");
        mikeSavings.setState(new FrozenState());
        System.out.println("Account state changed to: " + mikeSavings.getState().getStateName());

        System.out.println("\n--- Attempting withdrawal from frozen account ---");
        processor.withdraw(mikeSavings, 100, "Attempted withdrawal");

        System.out.println("\n--- Unfreezing account ---");
        mikeSavings.setState(new ActiveState());
        System.out.println("Account state changed to: " + mikeSavings.getState().getStateName());
        pause();

        // ============================================
        // SCENARIO 8: VALIDATION CHAIN (Chain of Responsibility)
        // ============================================
        printSection("SCENARIO 8: Transaction Validation (Chain of Responsibility)");

        System.out.println("--- Test 1: Attempting to withdraw more than balance ---");
        processor.withdraw(mikeSavings, 50000, "Large withdrawal attempt");
        pause();

        System.out.println("\n--- Test 2: Attempting to deposit negative amount ---");
        try {
            processor.deposit(johnSavings, -100, "Invalid deposit");
        } catch (Exception e) {
            System.out.println("✗ Exception caught: " + e.getMessage());
        }
        pause();

        System.out.println("\n--- Test 3: Attempting to transfer from suspended account ---");
        mikeSavings.setState(new SuspendedState());
        processor.transfer(mikeSavings, johnSavings, 100, "Transfer attempt");
        mikeSavings.setState(new ActiveState()); // Reactivate
        pause();

        // ============================================
        // SCENARIO 9: SCHEDULED TRANSACTIONS (Command Pattern)
        // ============================================
        printSection("SCENARIO 9: Scheduled/Recurring Transactions");

        System.out.println("Setting up scheduled transactions:");

        // Schedule monthly loan payment
        Transaction monthlyLoanPayment = new Transaction(
                TransactionType.LOAN_PAYMENT,
                sarahChecking,
                null,
                875,
                "Monthly loan payment"
        );
        processor.scheduleTransaction(monthlyLoanPayment, ScheduleFrequency.MONTHLY);

        // Schedule weekly savings deposit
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

        // Create Sarah's accounts group
        AccountGroup sarahAccounts = new AccountGroup("GRP-002", sarah, "Sarah's Accounts");
        sarahAccounts.add(sarahSavings);
        sarahAccounts.add(sarahChecking);

        // Create main family portfolio (nested groups)
        AccountGroup familyPortfolio = new AccountGroup("GRP-MAIN", john, "Complete Family Portfolio");
        familyPortfolio.add(johnFamilyAccounts);  // Nested group!
        familyPortfolio.add(sarahAccounts);        // Nested group!
        familyPortfolio.add(johnInvestment);       // Individual account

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

        processor.withdraw(johnChecking, 3000, "Large withdrawal 1");
        processor.withdraw(johnChecking, 2500, "Large withdrawal 2 (should exceed limit)");
        pause();

        // ============================================
        // SCENARIO 14: MULTIPLE TRANSFERS
        // ============================================
        printSection("SCENARIO 14: Multiple Transfers Between Accounts");

        System.out.println("--- John transfers money to multiple people ---");
        processor.transfer(johnSavings, sarahSavings, 500, "Gift for Sarah");
        processor.transfer(johnSavings, mikeSavings, 300, "Gift for Mike");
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
                sarahSavings.getBalance() + sarahChecking.getBalance()));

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
        if (text.length() >= width) {
            return text;
        }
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
