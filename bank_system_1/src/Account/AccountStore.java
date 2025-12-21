package Account;

import java.util.ArrayList;
import java.util.List;

public class AccountStore {

    private final List<Account> accounts = new ArrayList<>();

    public void addAccount(Account account) {
        if (account == null) {
            System.out.println("✗ Cannot add null account");
            return;
        }

        if (findByNumber(account.getAccountNumber()) != null) {
            System.out.println("✗ Account already exists: " + account.getAccountNumber());
            return;
        }

        accounts.add(account);
        System.out.println("✓ Stored account: " + account.getAccountNumber());
    }

    public Account removeAccount(String accountNumber) {
        Account acc = findByNumber(accountNumber);
        if (acc == null) return null;

        accounts.remove(acc);
        return acc;
    }

    public List<Account> getAllAccounts() {
        return new ArrayList<>(accounts);
    }

    public Account findByNumber(String accountNumber) {
        if (accountNumber == null) return null;

        for (Account a : accounts) {
            if (a.getAccountNumber().equals(accountNumber)) {
                return a;
            }
        }
        return null;
    }
}
