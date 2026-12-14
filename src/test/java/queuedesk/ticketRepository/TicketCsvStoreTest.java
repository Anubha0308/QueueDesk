package queuedesk.ticketRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import queuedesk.TicketManager.AccessLevel;
import queuedesk.TicketManager.AccessRequestTicket;
import queuedesk.TicketManager.BugTicket;
import queuedesk.TicketManager.FeatureRequestTicket;
import queuedesk.TicketManager.Priority;
import queuedesk.TicketManager.Severity;
import queuedesk.TicketManager.Ticket;
import queuedesk.service.TicketService;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class TicketCsvStoreTest {
    @TempDir
    Path tempDirectory;

    @Test
    void persistsTicketSubclassesAndGeneratesReportForUpdatedDate() throws Exception {
        Path csvPath = tempDirectory.resolve("tickets.csv");
        BugTicket bug = BugTicket.builder()
                .title("Login, timeout")
                .description("Login fails")
                .requester("Asha")
                .priority(Priority.HIGH)
                .severity(Severity.MEDIUM)
                .stepsToReproduce("Open login")
                .build();
        bug.addTag("authentication");

        FeatureRequestTicket feature = FeatureRequestTicket.builder()
                .title("Export")
                .requester("Ravi")
                .votes(12)
                .businessJustification("Faster reporting")
                .build();
        AccessRequestTicket access = AccessRequestTicket.builder()
                .title("Admin access")
                .requester("Mina")
                .accessLevel(AccessLevel.ADMIN)
                .systemName("QueueDesk")
                .build();

        TicketService service = new TicketService(csvPath);
        service.createRepository(List.of(bug, feature, access));
        LocalDate handledDate = bug.getUpdatedAt().toLocalDate();

        TicketService reloadedService = new TicketService(csvPath);
        reloadedService.createRepository(List.of());
        assertEquals(3, reloadedService.generateDailyReport(handledDate).size());
        assertEquals(0, reloadedService.generateDailyReport(handledDate.minusDays(1)).size());

        List<Ticket> reloadedTickets = new TicketCsvStore(csvPath).loadAll();
        BugTicket reloadedBug = assertInstanceOf(BugTicket.class, reloadedTickets.get(0));
        assertEquals("Login, timeout", reloadedBug.getTitle());
        assertEquals(Severity.MEDIUM, reloadedBug.getSeverity());
        assertEquals("Open login", reloadedBug.getStepsToReproduce());
        assertEquals("authentication", reloadedBug.getTags().iterator().next());

        FeatureRequestTicket reloadedFeature =
                assertInstanceOf(FeatureRequestTicket.class, reloadedTickets.get(1));
        assertEquals(12, reloadedFeature.getVotes());
        assertEquals("Faster reporting", reloadedFeature.getBusinessJustification());

        AccessRequestTicket reloadedAccess =
                assertInstanceOf(AccessRequestTicket.class, reloadedTickets.get(2));
        assertEquals(AccessLevel.ADMIN, reloadedAccess.getAccessLevel());
        assertEquals("QueueDesk", reloadedAccess.getSystemName());
    }
}
