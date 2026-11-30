package queuedesk.loader;

import queuedesk.TicketManager.FeatureRequestTicket;
import queuedesk.TicketManager.Priority;
import queuedesk.TicketManager.Ticket;
import queuedesk.expectionPackage.InvalidTicketDataException;

import java.util.Locale;

public class FeatureRequestTicketParser implements Parser {
    @Override
    public Ticket parse(String[] parts, int lineNumber) throws InvalidTicketDataException {
        try {
            return FeatureRequestTicket.builder()
                    .title(parts[1])
                    .description(parts[2])
                    .priority(Priority.valueOf(parts[3].toUpperCase(Locale.ROOT)))
                    .requester(parts[4])
                    .votes(Integer.parseInt(parts[5]))
                    .businessJustification(parts[6].isEmpty() ? null : parts[6])
                    .build();
        } catch (IllegalArgumentException e) {
            throw new InvalidTicketDataException(
                    "Invalid FEATURE_REQUEST ticket data on line " + lineNumber + ": " + e.getMessage());
        }
    }
}
