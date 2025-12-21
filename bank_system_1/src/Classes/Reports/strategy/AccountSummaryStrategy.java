package Classes.Reports.strategy;

import Account.Account;
import Account.AccountStore;

public class AccountSummaryStrategy implements ReportDataStrategy {

    private final AccountStore store;

    public AccountSummaryStrategy(AccountStore store) {
        this.store = store;
    }

    @Override
    public void collect() {}

    @Override
    public void print() {
        System.out.println(">>> ACCOUNT SUMMARY REPORT");

        for (Account acc : store.getAllAccounts()) {
            System.out.println(
                    acc.getAccountNumber() + " | "
                            + acc.getOwner().getName() + " | "
                            + acc.getAccountType() + " | "
                            + acc.getBalance() + " | "
                            + acc.getState().getStateName()
            );
        }
    }
}
