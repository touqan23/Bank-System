package Customer.Support.Observer;


public abstract class AccountObserver {
    protected AccountSubject subject;
    public abstract void update(double amount);
}
