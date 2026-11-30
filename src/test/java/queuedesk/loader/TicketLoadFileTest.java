package queuedesk.loader;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import queuedesk.TicketManager.AccessRequestTicket;
import queuedesk.TicketManager.BugTicket;
import queuedesk.TicketManager.FeatureRequestTicket;
import queuedesk.TicketManager.Ticket;
import queuedesk.expectionPackage.InvalidTicketDataException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketLoadFileTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void loadsEachSupportedTicketType() throws IOException, InvalidTicketDataException {
        Path file = temporaryDirectory.resolve("tickets.txt");
        Files.writeString(file, String.join(System.lineSeparator(),
                "BUG|Crash|App crashes|HIGH|Alex|MEDIUM|Reproduce by opening",
                "ACCESS_REQUEST|Admin access|Need access|LOW|Sam|ADMIN|Billing",
                "FEATURE_REQUEST|Export|Add export|CRITICAL|Lee|12|Customer request"));

        List<Ticket> tickets = TicketFileLoader.load(file.toString());

        assertEquals(3, tickets.size());
        BugTicket bug = assertInstanceOf(BugTicket.class, tickets.get(0));
        assertEquals("Crash", bug.getTitle());
        assertEquals("HIGH", bug.getPriority().name());
        assertEquals("MEDIUM", bug.getSeverity().name());

        AccessRequestTicket access = assertInstanceOf(AccessRequestTicket.class, tickets.get(1));
        assertEquals("ADMIN", access.getAccessLevel().name());
        assertEquals("Billing", access.getSystemName());

        FeatureRequestTicket feature = assertInstanceOf(FeatureRequestTicket.class, tickets.get(2));
        assertEquals(12, feature.getVotes());
        assertEquals("Customer request", feature.getBusinessJustification());
    }

    @Test
    void reportsInvalidParserDataWithItsLineNumber() throws IOException {
        Path file = temporaryDirectory.resolve("tickets.txt");
        Files.writeString(file, "FEATURE_REQUEST|Export|Add export|LOW|Lee|not-a-number|Customer request");

        InvalidTicketDataException exception = assertThrows(
                InvalidTicketDataException.class,
                () -> TicketFileLoader.load(file.toString()));

        assertTrue(exception.getMessage().contains("Invalid FEATURE_REQUEST ticket data on line 1"));
    }
}
