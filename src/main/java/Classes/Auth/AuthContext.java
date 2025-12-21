package Classes.Auth;

import Account.Account;
import Customer.Support.SupportTicket;

public class AuthContext {
    public final Account account;
    public final SupportTicket ticket;

    public AuthContext(Account account, SupportTicket ticket) {
        this.account = account;
        this.ticket = ticket;
    }

    public static AuthContext forAccount(Account a) {
        return new AuthContext(a, null);
    }

    public static AuthContext forTicket(SupportTicket t) {
        return new AuthContext(null, t);
    }
}
