package Customer.Support.state;

import Customer.Support.SupportTicket;

public class InProgressState implements TicketState {
    @Override
    public String getName() {
        return "In Progress";
    }

    @Override
    public void deploy(SupportTicket ticket) {
        System.out.println("In Progress State is Done,Ticket has been RESOLVED.");
        ticket.setState(new ResolvedState());
    }
}
