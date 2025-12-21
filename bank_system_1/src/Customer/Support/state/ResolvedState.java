package Customer.Support.state;

import Customer.Support.SupportTicket;

public class ResolvedState implements TicketState {
    @Override
    public String getName() {
        return "Resolved";
    }

    @Override
    public void deploy(SupportTicket ticket) {
        System.out.println("Resolved State is Done, Ticket has been CLOSED.");
        ticket.setState(new ClosedState());
    }
}
