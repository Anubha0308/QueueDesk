package queuedesk.reportGenerator;

import java.nio.file.Path;
import java.nio.file.Paths;

public class Generator {
    //this gives end of the day summary
    //pehle to we need to store the ticket id in a file
    public void saveTicketIdInFile(String path){
        //if the file does not exist then first create a file
        Path filePath = Paths.get(path);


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