package queuedesk.service;

import queuedesk.TicketManager.Ticket;
import queuedesk.expectionPackage.InvalidTicketDataException;
import queuedesk.loader.TicketFileLoader;
import queuedesk.ticketRepository.Repository;

import java.util.List;

public class TicketService {
    // This class is responsible for managing tickets, including creating, updating, and retrieving tickets from the repository

    // Method to load tickets from a file

    public List<Ticket> loadFile(String pathToTicketsFile) throws InvalidTicketDataException {
        return TicketFileLoader.load(pathToTicketsFile);
    }
    //now create a repository from the tickets obtained above
    //repository me we have private list of ticket ke objects
    //this should not be like this object to pass hona chahiye
    public void createRepository(Repository<Ticket> ticketRepository, List<Ticket> tickets) {
        if(tickets==null){
            throw new IllegalStateException("Tickets have not been loaded. Please load tickets before creating a repository.");
        }
        for (Ticket ticket : tickets) {
            ticketRepository.add(ticket);
        }
    }

    public void saveToFile(List<Ticket> tickets, String pathToSavedTicketsFile) {
        //ye generator package ko dega

    }
}
