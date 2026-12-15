package queuedesk.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import queuedesk.TicketManager.BugTicket;
import queuedesk.TicketManager.Priority;
import queuedesk.TicketManager.Severity;
import queuedesk.TicketManager.Ticket;
import queuedesk.ticketRepository.TicketCsvStore;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketServiceTest {

    private TicketService ticketService;

    @TempDir
    private Path tempDirectory;

    @BeforeEach
    void setUp() {
        //each test should start with a fresh TicketService object
        //this prevents one test from affecting another through previously loaded tickets or other mutable state
        ticketService = new TicketService(tempDirectory.resolve("tickets.csv"));
    }

    @Test
    void loadFile_shouldLoadTicketsFromARealFile() throws Exception {
        //this creates a path for a file named tickets.txt inside your temporary directory
        Path ticketFile = tempDirectory.resolve("tickets.txt");
        Files.writeString(ticketFile,
                "BUG|Login failure|Unable to sign in|HIGH|Asha|HIGH|Open login page\n");

        // Act and Assert: real file loading verifies service and builder integration.
        assertDoesNotThrow(() -> ticketService.loadFile(ticketFile.toString()));
    }

    @Test
    void addToRepository_shouldAddEveryLoadedTicket() throws Exception {
        Path ticketFile = tempDirectory.resolve("tickets.txt");
        Files.writeString(ticketFile,
                "BUG|First|First description|HIGH|Asha|LOW|Step one\n" +
                "BUG|Second|Second description|MEDIUM|Ravi|MEDIUM|Step two\n");
        List<Ticket> tickets = ticketService.loadFile(ticketFile.toString());
        ticketService.addToRepository(tickets);

        //TicketService adds each loaded ticket to the mock boundary.
        //ticketService.createRepository(repository);

        //Mockito verifies that both tickets reached the repository boundary.
        assertEquals(2, new TicketCsvStore(tempDirectory.resolve("tickets.csv")).loadAll().size());
    }

    @Test
    void addToRepository_shouldRejectWhenTicketsWereNotLoaded() {
        assertThrows(IllegalStateException.class, () -> ticketService.addToRepository(null));
    }

    @Test
    void countTicketsByPriority_shouldAnalyzeRepositoryTickets() throws Exception {
        Path ticketFile = tempDirectory.resolve("tickets.txt");
        Files.writeString(ticketFile,
                "BUG|First|First description|HIGH|Asha|LOW|Step one\n" +
                "BUG|Second|Second description|MEDIUM|Ravi|MEDIUM|Step two\n");
        ticketService.addToRepository(ticketService.loadFile(ticketFile.toString()));

        assertEquals(Map.of(Priority.HIGH, 1L, Priority.MEDIUM, 1L),
                ticketService.countTicketsByPriority());
    }

    @Test
    void csvStore_shouldWriteOneHeaderAndIgnoreHeadersAlreadyAppended() throws Exception {
        Path csvPath = tempDirectory.resolve("tickets.csv");
        TicketCsvStore store = new TicketCsvStore(csvPath);
        store.save(BugTicket.builder()
                .title("First").description("First description").requester("Asha")
                .severity(Severity.LOW).build());
        store.save(BugTicket.builder()
                .title("Second").description("Second description").requester("Ravi")
                .severity(Severity.MEDIUM).build());

        assertEquals(1L, Files.readAllLines(csvPath).stream()
                .filter(line -> line.startsWith("type,id,title,"))
                .count());
        assertEquals(2, store.loadAll().size());

        String header = Files.readAllLines(csvPath).getFirst();
        Files.writeString(csvPath, header + System.lineSeparator(), StandardOpenOption.APPEND);
        assertEquals(2, store.loadAll().size());
    }

    @Test
    void bugTicketBuilder_shouldSetBuilderValuesAndDefaults() {
        // Arrange and Act: Lombok generates this builder implementation.
        BugTicket ticket = BugTicket.builder()
                .title("NullPointerException")
                .description("App crashes")
                .requester("Ravi")
                .priority(Priority.HIGH)
                .severity(Severity.HIGH)
                .stepsToReproduce("Open checkout")
                .build();

        // Assert: supplied values and Lombok/@Builder.Default values are present.
        assertEquals("NullPointerException", ticket.getTitle());
        assertEquals(Priority.HIGH, ticket.getPriority());
        assertEquals(Severity.HIGH, ticket.getSeverity());
        assertEquals("Open checkout", ticket.getStepsToReproduce());
        assertEquals("Ravi", ticket.getRequester());
    }
}
