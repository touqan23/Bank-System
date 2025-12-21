package Customer.Support;

import Customer.Support.state.OpenState;
import Customer.Support.state.TicketState;

import java.util.UUID;

public class SupportTicket {
    private final String ticketId;
    private final String customerId;
    private final String description;
    private TicketState state;

    public SupportTicket(String customerId, String description) {
        this.ticketId = UUID.randomUUID().toString();
        this.customerId = customerId;
        this.description = description;
        this.state = new OpenState(); // الحالة الافتراضية
    }

    // تغيير الحالة
    public void setState(  TicketState state) {
        this.state = state;
    }

    // العمليات المتاحة
    public void advanceState() {
        state.deploy(this);
    }

    // Getters
    public String getTicketId() { return ticketId; }
    public String getCustomerId() { return customerId; }
    public String getDescription() { return description; }

    public String getStateName(){
        return state.getName();
    }

    @Override
    public String toString() {
        return "Ticket{" +
                "id='" + ticketId + '\'' +
                ", customer='" + customerId + '\'' +
                ", state=" + getStateName() +
                '}';
    }


}
