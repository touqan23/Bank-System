package Customer.Support.Observer;


public interface AccountSubject {
    String getAccountName();
    void subscribe(AccountObserver account);
    void updateAll();
}
