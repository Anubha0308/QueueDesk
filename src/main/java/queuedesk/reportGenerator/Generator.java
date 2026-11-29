package queuedesk.reportGenerator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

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
    public void generateDailyReport(){
        //we should have the history of the tickets ??
        //how to come with approach for this assignment
        //explore a  little bit of how to put objects in a file or database whatever

    }
}
//add a method in main/ticketservice
//testfileloader load karne ke baad then ek file me append karta jayega ticket id ko us file me
//ticket id exist karta hai to update karna hai
//query from the file and select the required date