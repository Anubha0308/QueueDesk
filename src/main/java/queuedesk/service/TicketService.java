package queuedesk.service;

import queuedesk.TicketManager.Ticket;
import queuedesk.analytics.TicketAnalytics;
import queuedesk.expectionPackage.InvalidTicketDataException;
import queuedesk.loader.TicketFileLoader;
import queuedesk.reportGenerator.Generator;
import queuedesk.ticketRepository.Repository;
import queuedesk.ticketRepository.TicketRepository;
import queuedesk.ticketjson.jsonhandler.TicketJsonStore;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class TicketService {
    //This class is responsible for managing tickets, including creating, updating, and retrieving tickets from the repository
    //we can make a repository object here and use same object again and again for repository related methods
    private static final Path DEFAULT_CSV_PATH =
            Path.of("src/main/java/queuedesk/ticketRepository/ticket_db/ticket_db.csv");
    private final Path csvPath;
    private final Generator reportGenerator = new Generator();
    private Repository<Ticket> ticketRepository;
    private TicketJsonStore ticketJsonStore;

    public TicketService() {
        this(DEFAULT_CSV_PATH);
    }

    public TicketService(Path csvPath) {
        this.csvPath = csvPath;
    }

    public List<Ticket> loadFile(String pathToTicketsFile) throws InvalidTicketDataException {
        return TicketFileLoader.load(pathToTicketsFile);
    }

    public void createRepository(List<Ticket> tickets) {
        if (tickets == null) {
            throw new IllegalStateException("Tickets have not been loaded. Please load tickets before creating a repository.");
        }
        if (ticketRepository == null) {
            ticketRepository = new TicketRepository<>(csvPath, Ticket.class);
        } else {
            throw new IllegalStateException("Repository has already been created.");
        }
        for (Ticket ticket : tickets) {
            ticketRepository.add(ticket);
        }
    }

    public void updateTicket(Ticket ticket) {
        if (ticketRepository == null) {
            throw new IllegalStateException("Repository has not been created.");
        }
        ticketRepository.add(ticket);
    }

    public List<Ticket> generateDailyReport(LocalDate date) {
        if (ticketRepository == null) {
            throw new IllegalStateException("Repository has not been created.");
        }
        return reportGenerator.generateDailyReport(ticketRepository.getAll(), date);
    }

    public void createJsonHandler(){
        if(ticketJsonStore == null){
            ticketJsonStore = new TicketJsonStore();
        }
        else{
            throw new IllegalStateException("TicketJsonStore has already been created.");
        }
    }
    public void saveTicketsToJsonFile(List<Ticket> tickets, String pathToSavedTicketsFile) {
        if (ticketJsonStore == null) {
            throw new IllegalStateException("TicketJsonStore has not been created, create it before saving tickets to JSON.");
        }
        ticketJsonStore.saveTicketsToJsonFile(tickets, pathToSavedTicketsFile);
    }
}
//integrate a database
//mvc //view service model