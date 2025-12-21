package Classes.Reports.strategy;

import Transactions.Logging.TransactionLogger;
import Transactions.Transaction;

import java.util.List;

public class AuditLogStrategy implements ReportDataStrategy {

    private final TransactionLogger logger;
    private List<Transaction> all;

    public AuditLogStrategy() {
        this.logger = TransactionLogger.getInstance();
    }

    @Override
    public void collect() {
        this.all = logger.getTransactionHistory();
    }

    @Override
    public void print() {
        System.out.println(">>> AUDIT LOG REPORT (DETAILED)");

        if (all == null || all.isEmpty()) {
            System.out.println("No transactions recorded.");
            return;
        }

        for (Transaction t : all) {
            System.out.println("----------------------------------------");

            // ✅ actor (مين نفّذ العملية)
            String actorPart =
                    (t.getActorRole() != null ? t.getActorRole() : "UNKNOWN") + " | " +
                            (t.getActorName() != null ? t.getActorName() : "UNKNOWN") + " | " +
                            (t.getActorId() != null ? t.getActorId() : "N/A");

            System.out.println("Actor: " + actorPart);

            System.out.println("ID: " + t.getTransactionId());
            System.out.println("Time: " + t.getTimestamp());
            System.out.println("Type: " + t.getType());
            System.out.println("Amount: $" + String.format("%.2f", t.getAmount()));
            System.out.println("Status: " + t.getStatus());

            // ✅ description (سبب/وصف العملية)
            if (t.getDescription() != null && !t.getDescription().isBlank()) {
                System.out.println("Description: " + t.getDescription());
            }

            if (t.getSourceAccount() != null) {
                System.out.println("From: " + t.getSourceAccount().getAccountNumber());
            }
            if (t.getDestinationAccount() != null) {
                System.out.println("To: " + t.getDestinationAccount().getAccountNumber());
            }
            if (t.getFailureReason() != null && !t.getFailureReason().isBlank()) {
                System.out.println("Failure Reason: " + t.getFailureReason());
            }
        }

        System.out.println("----------------------------------------");
    }
}
