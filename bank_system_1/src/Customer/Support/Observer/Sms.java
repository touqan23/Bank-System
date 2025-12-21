package Customer.Support.Observer;

public class Sms extends AccountObserver {
    public Sms(AccountSubject accountSubject) {
        this.subject = accountSubject;
        subject.subscribe(this);
    }

    @Override
    public void update(double amount) {
        System.out.println("["+subject.getAccountName()+"]"+" Sms: "+ "Your Balance is: "+ amount);
    }
}
