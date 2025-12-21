package Classes.Reports.strategy;

import Transactions.Logging.TransactionLogger;
import Transactions.Transaction;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DailyTransactionsStrategy implements ReportDataStrategy {

    private final TransactionLogger logger;
    private List<Transaction> todayTx;

    public DailyTransactionsStrategy() {
        this.logger = TransactionLogger.getInstance();   // ✅ عندك اسمها getInstance()
        this.todayTx = new ArrayList<>();
    }

    @Override
    public void collect() {
        LocalDate today = LocalDate.now();

        List<Transaction> all = logger.getTransactionHistory();
        List<Transaction> filtered = new ArrayList<>();

        for (Transaction t : all) {
            if (t.getTimestamp() != null &&
                    t.getTimestamp().toLocalDate().equals(today)) {
                filtered.add(t);
            }
        }

        this.todayTx = filtered;
    }

    @Override
    public void print() {
        System.out.println(">>> DAILY TRANSACTIONS REPORT (TODAY: " + LocalDate.now() + ")");

        if (todayTx == null || todayTx.isEmpty()) {
            System.out.println("No transactions for today.");
            return;
        }

        for (Transaction t : todayTx) {
            System.out.println(t); // يعتمد على toString تبع Transaction (عندك شغال)
        }
    }
}
