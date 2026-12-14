package queuedesk.reportGenerator;

import queuedesk.TicketManager.Ticket;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class Generator {
    public void saveTicketIdInFile(String path) throws IOException {
        //if the file does not exist then first create a file
        Path filePath = Paths.get(path);

        try {
            if (Files.notExists(filePath)) {
                Files.createFile(filePath);
            }
            else{
                //add/append to a JSON file
                //cannot directly append to a json file - so that is this JSON wala is not correct here
            }
        }
        catch (IOException e) {
            throw new IOException("Cannot create a saveTicket file");
        }

    }
    public List<Ticket> generateDailyReport(List<Ticket> tickets, LocalDate date) {
        Objects.requireNonNull(tickets, "tickets must not be null");
        Objects.requireNonNull(date, "date must not be null");
        return tickets.stream()
                .filter(ticket -> ticket.getUpdatedAt().toLocalDate().equals(date))
                .toList();
    }
}
//add a method in main/ticketservice
//testfileloader load karne ke baad then ek file me append karta jayega ticket id ko us file me
//ticket id exist karta hai to update karna hai
//query from the file and select the required date