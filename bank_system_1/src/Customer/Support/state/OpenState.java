package Customer.Support.state;

import Customer.Support.SupportTicket;

public class OpenState implements TicketState{
    @Override
    public String getName() {
        return "Open";
    }

    @Override
    public void deploy(SupportTicket ticket) {
        System.out.println("Open State is Done, ticket Moved To In progress State");
        ticket.setState(new InProgressState());
    }
}
