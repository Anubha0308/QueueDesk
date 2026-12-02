package queuedesk.service;

import queuedesk.TicketManager.Ticket;
import queuedesk.expectionPackage.InvalidTicketDataException;
import queuedesk.loader.TicketFileLoader;
import queuedesk.ticketRepository.Repository;
import queuedesk.ticketRepository.TicketRepository;

import java.util.List;

public class TicketService {
    //This class is responsible for managing tickets, including creating, updating, and retrieving tickets from the repository
    //we can make a repository object here and use same object again and again for repository related methods
    Repository<Ticket> ticketRepository = null;//this is instance field

    public List<Ticket> loadFile(String pathToTicketsFile) throws InvalidTicketDataException {
        return TicketFileLoader.load(pathToTicketsFile);
    }

    public void createRepository(List<Ticket> tickets) {
        if(tickets==null){
            throw new IllegalStateException("Tickets have not been loaded. Please load tickets before creating a repository.");
        }
        if(ticketRepository==null){
            ticketRepository = new TicketRepository<>();
        }
        else {
            throw new IllegalStateException("Repository has already been created.");
        }
        for (Ticket ticket : tickets) {
            ticketRepository.add(ticket);
        }
    }

    public void saveToFile(List<Ticket> tickets, String pathToSavedTicketsFile) {
        //ye generator package ko dega

    }
}
