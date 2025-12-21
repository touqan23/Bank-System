/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Transactions;

import Account.Account;
import Transactions.Execution.DepositExecutor;
import Transactions.Execution.TransactionExecutor;
import Transactions.Execution.TransferExecutor;
import Transactions.Execution.WithdrawalExecutor;
import Transactions.Logging.TransactionLogger;
import Transactions.Scheduled.ScheduleFrequency;
import Transactions.Scheduled.ScheduledTransaction;
import Transactions.Scheduled.ScheduledTransactionManager;
import Transactions.Validattion.AccountStateValidator;
import Transactions.Validattion.AmountValidator;
import Transactions.Validattion.BalanceValidator;
import Transactions.Validattion.DailyLimitValidator;
import Transactions.Validattion.TransactionValidator;
import java.util.HashMap;
import java.util.Map;
import Classes.User;
import Classes.User;


/**
 *
 * @author Touqa2003
 */
public class TransactionProcessor {
    // Singleton instance

    private static TransactionProcessor instance;

    // Validation chain
    private TransactionValidator validatorChain;

    // Executors (Strategy pattern)
    private Map<TransactionType, TransactionExecutor> executors;

    // Logger
    private TransactionLogger logger;

    // Scheduled transaction manager
    private ScheduledTransactionManager scheduledManager;

    private TransactionProcessor() {
        setupValidationChain();
        setupExecutors();
        this.logger = TransactionLogger.getInstance();
        this.scheduledManager = ScheduledTransactionManager.getInstance();
    }

    public static TransactionProcessor getInstance() {
        if (instance == null) {
            instance = new TransactionProcessor();
        }
        return instance;
    }

    private void setupValidationChain() {
        // Build chain of responsibility
        AmountValidator amountValidator = new AmountValidator();
        BalanceValidator balanceValidator = new BalanceValidator();
        AccountStateValidator stateValidator = new AccountStateValidator();
        DailyLimitValidator limitValidator = new DailyLimitValidator();

        // Link the chain
        amountValidator.setNext(balanceValidator);
        balanceValidator.setNext(stateValidator);
        stateValidator.setNext(limitValidator);

        this.validatorChain = amountValidator;
    }

    private void setupExecutors() {
        executors = new HashMap<>();
        executors.put(TransactionType.DEPOSIT, new DepositExecutor());
        executors.put(TransactionType.WITHDRAWAL, new WithdrawalExecutor());
        executors.put(TransactionType.TRANSFER, new TransferExecutor());
        executors.put(TransactionType.LOAN_PAYMENT, new TransferExecutor());
    }

    // ===== FACADE METHODS =====
    /**
     * Process a deposit transaction
     */

    public boolean deposit(User actor, Account account, double amount, String description) {
        Transaction transaction = new Transaction(
                TransactionType.DEPOSIT,
                null,
                account,
                amount,
                description
        );

        // ✅ store actor for audit
        if (actor != null) {
            transaction.setActor(
                    actor.getIdNumber(),
                    actor.getName(),
                    actor.getRole().toString()
            );
        }

        return processTransaction(transaction);
    }


    /**
     * Process a withdrawal transaction
     */

    public boolean withdraw(User actor, Account account, double amount, String description) {
        Transaction transaction = new Transaction(
                TransactionType.WITHDRAWAL,
                account,
                null,
                amount,
                description
        );

        // ✅ store actor for audit
        if (actor != null) {
            transaction.setActor(
                    actor.getIdNumber(),
                    actor.getName(),
                    actor.getRole().toString()
            );
        }

        return processTransaction(transaction);
    }


    /**
     * Process a transfer transaction
     */
   /* public boolean transfer(Account fromAccount, Account toAccount,
            double amount, String description) {
        Transaction transaction = new Transaction(
                TransactionType.TRANSFER,
                fromAccount,
                toAccount,
                amount,
                description
        );

        return processTransaction(transaction);
    }*/

    public boolean transfer(User actor, Account fromAccount, Account toAccount,
                            double amount, String description) {
        Transaction transaction = new Transaction(
                TransactionType.TRANSFER,
                fromAccount,
                toAccount,
                amount,
                description
        );

        // ✅ store actor for audit
        if (actor != null) {
            transaction.setActor(
                    actor.getIdNumber(),
                    actor.getName(),
                    actor.getRole().toString()
            );
        }

        return processTransaction(transaction);
    }


    /**
     * Schedule a recurring transaction
     */
    public void scheduleTransaction(Transaction transaction, ScheduleFrequency frequency) {
        ScheduledTransaction scheduled = new ScheduledTransaction(transaction, frequency);
        scheduledManager.addScheduledTransaction(scheduled);
    }

    /**
     * Core transaction processing method
     */
    private boolean processTransaction(Transaction transaction) {
        System.out.println("\n╔═══════════════════════════════════════════════════╗");
        System.out.println("║         PROCESSING TRANSACTION                    ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");
        System.out.println("Type: " + transaction.getType());
        System.out.println("Amount: $" + String.format("%.2f", transaction.getAmount()));
        System.out.println();

        // Step 1: Validate
        System.out.println(">>> STEP 1: Validation");
        if (!validatorChain.validate(transaction)) {
            transaction.setStatus(TransactionStatus.FAILED);
            logger.logTransaction(transaction);
            System.out.println("✗ Transaction FAILED validation");
            return false;
        }

        transaction.setStatus(TransactionStatus.APPROVED);
        System.out.println("✓ All validations passed\n");

        // Step 2: Execute
        System.out.println(">>> STEP 2: Execution");
        TransactionExecutor executor = executors.get(transaction.getType());

        if (executor == null) {
            transaction.setStatus(TransactionStatus.FAILED);
            transaction.setFailureReason("No executor found for transaction type");
            logger.logTransaction(transaction);
            return false;
        }

        if (!executor.execute(transaction)) {
            transaction.setStatus(TransactionStatus.FAILED);
            logger.logTransaction(transaction);
            System.out.println("✗ Transaction FAILED execution");
            return false;
        }

        transaction.setStatus(TransactionStatus.COMPLETED);
        System.out.println();

        // Step 3: Log
        System.out.println(">>> STEP 3: Logging");
        logger.logTransaction(transaction);

        System.out.println("✓ Transaction COMPLETED successfully\n");
        return true;
    }

    // ===== UTILITY METHODS =====
    public void printTransactionHistory() {
        logger.printHistory();
    }

    public void printAccountHistory(String accountNumber) {
        var history = logger.getAccountHistory(accountNumber);

        System.out.println("\n╔═══════════════════════════════════════════════════╗");
        System.out.println("║      TRANSACTION HISTORY FOR " + accountNumber + "       ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");

        if (history.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        for (Transaction t : history) {
            System.out.println(t);
        }
    }
}
