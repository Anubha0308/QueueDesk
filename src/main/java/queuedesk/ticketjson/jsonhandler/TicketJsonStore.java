package queuedesk.ticketjson.jsonhandler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import queuedesk.TicketManager.Ticket;
import queuedesk.configuration.JacksonConfig;
import queuedesk.expectionPackage.InvalidTicketDataException;

import java.io.IOException;
import java.nio.file.Path;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class TicketJsonStore {
    //this has the save and the load methods for the tickets
    //we save and load from a JSON file
    private void save (List <Ticket> tickets, Path filePath) throws InvalidTicketDataException {
        File file = filePath.toFile();
        try {
            JacksonConfig.MAPPER.writeValue(file, tickets);
        }
        catch (IOException e){
            throw new InvalidTicketDataException("Error processing ticket data to JSON");
        }
    }

    List<Ticket> load(Path filePath) throws InvalidTicketDataException {
        File file = filePath.toFile();
        try {
            List<Ticket> tickets = new ArrayList<>();
            tickets = JacksonConfig.MAPPER.readValue(file, new TypeReference<List<Ticket>>(){});
            return tickets;
        }
        catch (IOException e) {
            throw new InvalidTicketDataException("Error processing ticket data from JSON");
        }
    }

    public void saveTicketsToJsonFile(List<Ticket> tickets, String pathToSavedTicketsFile) {
        Path filePath = Path.of(pathToSavedTicketsFile);
        try {
            save(tickets, filePath);
        } catch (InvalidTicketDataException e) {
            System.err.println("Error saving tickets to JSON file: " + e.getMessage());
        }
    }
}
