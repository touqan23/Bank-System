package Customer.Support.Observer;

public class Notification extends AccountObserver {

    public Notification(AccountSubject accountSubject) {
        this.subject = accountSubject;
        subject.subscribe(this);
    }

    @Override

    public void update(double amount) {
        System.out.println("["+subject.getAccountName()+"]"+" Notification: "+ "Your Balance is: "+ amount);
    }
}
