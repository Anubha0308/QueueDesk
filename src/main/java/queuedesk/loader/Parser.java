package queuedesk.loader;

import queuedesk.TicketManager.Ticket;
import queuedesk.expectionPackage.InvalidTicketDataException;

public interface Parser {
    Ticket parse(String[] parts, int lineNumber) throws InvalidTicketDataException;
}
