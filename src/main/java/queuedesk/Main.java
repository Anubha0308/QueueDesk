package queuedesk;

import queuedesk.TicketManager.Ticket;
import queuedesk.expectionPackage.InvalidTicketDataException;
import queuedesk.reportGenerator.Generator;
import queuedesk.service.TicketService;
import queuedesk.ticketRepository.TicketRepository;
import queuedesk.ticketjson.jsonhandler.TicketJsonStore;

import java.util.List;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.

public class Main {

    private static class simulatorResult{
        int served;
        int VIP;
        int priorityRecheck;
        simulatorResult(int served,int VIP,int priorityRecheck){
            this.served=served;
            this.VIP=VIP;
            this.priorityRecheck=priorityRecheck;
        }
        void printResult(){
            System.out.printf("Total number of customers served %s are , total VIP are %s, total priority-recheck are %s.\n", this.served, this.VIP, this.priorityRecheck);
        }
    }
    public static simulatorResult queueNumberSimulator(int initialTicketNumber,int numberOfCustomers){

        int served=0, priorityRecheck=0, VIP=0;
        for(int i=1;i<=numberOfCustomers;i++){
            System.out.printf("Now serving ticket %s\n",i);
            served+=1;
            if((initialTicketNumber+i)%5==0) VIP+=1;
            if((initialTicketNumber+i)%10==0) priorityRecheck+=1;
        }
        return new simulatorResult(served,VIP,priorityRecheck);
    }

    public static void main(String[] args) {

        Scanner sc=new Scanner(System.in);
        int initialTicketNumber;
        int numberOfCustomers;
        System.out.println("Enter the initial ticket Number and the number of customers:\n");
        initialTicketNumber=sc.nextInt();
        numberOfCustomers=sc.nextInt();
        simulatorResult result = queueNumberSimulator(initialTicketNumber,numberOfCustomers);
        result.printResult();

        //once we have to create mapper
        //separation of concerns

        TicketService ticketService = new TicketService();//created an object of TicketService class
        List<Ticket> tickets = null;
        String pathToTicketsFile = "src/main/java/queuedesk/tickets.txt";
        try {
            tickets = ticketService.loadFile(pathToTicketsFile);
        } catch (InvalidTicketDataException e) {
            System.out.println("Error loading tickets file: " + e.getMessage());
        }
        //now we will use tickets List obtained from loadFile to create a repository and add tickets to it
        if(tickets == null || tickets.isEmpty()) {
            System.out.println("No tickets loaded.");
            return;
        }
        try{
            ticketService.createRepository(tickets);
        } catch (IllegalStateException e) {
            System.out.println("Error creating repository: " + e.getMessage());
        }

        //call the saveToFile and report Generator from here
//        Generator reportGenerator = new Generator();
//        String pathToSavedTicketsFile = "src/main/java/queuedesk/savedTickets.json";
//        ticketService.saveToFile(tickets, pathToSavedTicketsFile, reportGenerator);
        //i think for this we would also need the updatedTime of when the ticket was update
        ticketService.createJsonHandler();
        String pathToSavedTicketsFile = "src/main/java/queuedesk/savedTickets.json";
        ticketService.saveTicketsToJsonFile(tickets, pathToSavedTicketsFile);
        return;
    }
}