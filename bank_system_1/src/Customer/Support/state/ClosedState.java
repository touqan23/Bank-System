package Customer.Support.state;

import Customer.Support.SupportTicket;

public class ClosedState implements TicketState{
    @Override
    public String getName() {
        return "Closed";
    }

    @Override
    public void deploy(SupportTicket ticket) {
        System.out.println("Ticket is already CLOSED.");
    }
}
