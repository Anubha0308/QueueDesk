package queuedesk.loader;

import queuedesk.TicketManager.AccessLevel;
import queuedesk.TicketManager.AccessRequestTicket;
import queuedesk.TicketManager.Priority;
import queuedesk.TicketManager.Ticket;
import queuedesk.expectionPackage.InvalidTicketDataException;

import java.util.Locale;

public class AccessRequestTicketParser implements Parser {
    @Override
    public Ticket parse(String[] parts, int lineNumber) throws InvalidTicketDataException {
        try {
            return AccessRequestTicket.builder()
                    .title(parts[1])
                    .description(parts[2])
                    .priority(Priority.valueOf(parts[3].toUpperCase(Locale.ROOT)))
                    .requester(parts[4])
                    .accessLevel(AccessLevel.valueOf(parts[5].toUpperCase(Locale.ROOT)))
                    .systemName(parts[6].isEmpty() ? null : parts[6])
                    .build();
        } catch (IllegalArgumentException e) {
            throw new InvalidTicketDataException(
                    "Invalid ACCESS_REQUEST ticket data on line " + lineNumber + ": " + e.getMessage());
        }
    }
}
