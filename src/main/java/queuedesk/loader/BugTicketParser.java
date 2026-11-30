package queuedesk.loader;

import queuedesk.TicketManager.BugTicket;
import queuedesk.TicketManager.Priority;
import queuedesk.TicketManager.Severity;
import queuedesk.TicketManager.Ticket;
import queuedesk.expectionPackage.InvalidTicketDataException;

import java.util.Locale;

public class BugTicketParser implements Parser {
    @Override
    public Ticket parse(String[] parts, int lineNumber) throws InvalidTicketDataException {
        try {
            return BugTicket.builder()
                    .title(parts[1])
                    .description(parts[2])
                    .priority(Priority.valueOf(parts[3].toUpperCase(Locale.ROOT)))
                    .requester(parts[4])
                    .severity(Severity.valueOf(parts[5].toUpperCase(Locale.ROOT)))
                    .stepsToReproduce(parts[6].isEmpty() ? null : parts[6])
                    .build();
        } catch (IllegalArgumentException e) {
            throw new InvalidTicketDataException(
                    "Invalid BUG ticket data on line " + lineNumber + ": " + e.getMessage());
        }
    }
}
