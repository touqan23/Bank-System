package Customer.Support;

import java.util.ArrayList;
import java.util.List;

public class TicketManager {

    private final List<SupportTicket> tickets = new ArrayList<>();

    // إنشاء تذكرة
    public SupportTicket createTicket(String customerId, String description) {
        SupportTicket ticket = new SupportTicket(customerId, description);
        tickets.add(ticket);
        System.out.println("New ticket created: " + ticket);
        return ticket;
    }

    // عرض جميع التذاكر
    public List<SupportTicket> getAllTickets() {
        return tickets;
    }

}
