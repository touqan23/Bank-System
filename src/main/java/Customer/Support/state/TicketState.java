package Customer.Support.state;

import Customer.Support.SupportTicket;

public interface TicketState {
    String getName();
    void deploy(SupportTicket ticket);
}
