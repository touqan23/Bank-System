package Customer.Support.Observer;

public class Email extends AccountObserver {

        public Email(AccountSubject accountSubject) {
            this.subject = accountSubject;
            subject.subscribe(this);
        }

        @Override
        public void update(double amount) {
            System.out.println("["+subject.getAccountName()+"]"+" Email: "+ "Your Balance is: "+ amount);
        }
    }
