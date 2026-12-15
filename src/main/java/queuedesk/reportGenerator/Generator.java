package queuedesk.reportGenerator;

import queuedesk.TicketManager.Ticket;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class Generator {

    public List<Ticket> generateDailyReport(List<Ticket> tickets, LocalDate date) {
        Objects.requireNonNull(tickets, "tickets must not be null");
        Objects.requireNonNull(date, "date must not be null");
        return tickets.stream()
                .filter(ticket -> ticket.getUpdatedAt().toLocalDate().equals(date))
                .toList();
    }
}
//query from the file and select the required date