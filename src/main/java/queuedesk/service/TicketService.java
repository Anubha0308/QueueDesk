package queuedesk.service;

import queuedesk.TicketManager.Ticket;
import queuedesk.analytics.TicketAnalytics;
import queuedesk.expectionPackage.InvalidTicketDataException;
import queuedesk.loader.TicketFileLoader;
import queuedesk.ticketRepository.Repository;
import queuedesk.ticketRepository.TicketRepository;
import queuedesk.ticketjson.jsonhandler.TicketJsonStore;

import java.util.List;

public class TicketService {
    //This class is responsible for managing tickets, including creating, updating, and retrieving tickets from the repository
    //we can make a repository object here and use same object again and again for repository related methods
    Repository<Ticket> ticketRepository = null;//this is instance field
    TicketJsonStore ticketJsonStore = null;

    public List<Ticket> loadFile(String pathToTicketsFile) throws InvalidTicketDataException {
        return TicketFileLoader.load(pathToTicketsFile);
    }

    public void createRepository(List<Ticket> tickets) {
        if (tickets == null) {
            throw new IllegalStateException("Tickets have not been loaded. Please load tickets before creating a repository.");
        }
        if (ticketRepository == null) {
            ticketRepository = new TicketRepository<>();
        } else {
            throw new IllegalStateException("Repository has already been created.");
        }
        for (Ticket ticket : tickets) {
            ticketRepository.add(ticket);
        }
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
