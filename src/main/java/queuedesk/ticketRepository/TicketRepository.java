package queuedesk.ticketRepository;
import queuedesk.TicketManager.Ticket;
import queuedesk.expectionPackage.TicketNotFoundException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

//idhar par file bana kar kar dena hai
public class TicketRepository<T extends Ticket> implements Repository<T> {
    private final List<T> list;
    private final TicketCsvStore csvStore;
    //persistence - idhar par hi csv ka logic karna hai
    public TicketRepository(){
        this.list = new ArrayList<>();
        this.csvStore = null;
    }

    public TicketRepository(Path csvPath, Class<T> ticketType) {
        this.csvStore = new TicketCsvStore(csvPath);
        try {
            this.list = csvStore.loadAll().stream()
                    .map(ticketType::cast)
                    .collect(Collectors.toCollection(ArrayList::new));
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to load tickets from CSV: " + csvPath, e);
        }
    }

    public void add(T item){
        item.markUpdated();
        //this method should add single item to the csv file and not the whole list
        //so we also need to check if the item already exists in the list , if it does not exist then we can add it to the list

        list.removeIf(ticket -> ticket.getId() == item.getId());
        list.add(item);
        if (csvStore != null) {
            try {
                csvStore.saveAll(list);
            } catch (IOException e) {
                throw new UncheckedIOException("Unable to save tickets to CSV: " + csvStore.getPath(), e);
            }
        }
    }

    @Override
    public List<T> getAll(){
        //this creates a copy of list
        return new ArrayList<T>(list);
    }

    //now wherever we are calling this method we need to catch this exception in catch block there
    public T FindById(int id) throws TicketNotFoundException {
        for(T item:list) {
            if (item.getId() == id) {
                return item;
            }
        }
        throw new TicketNotFoundException("Ticket with ID " + id + " not found.");
    }
    public Map<String, List<T>> groupByAssignee(){
//        Map<String, List<T>> map = new HashMap<>();
//        for(T item: list){
//            String assignee = item.getAssignee();
//            if(!map.containsKey(assignee)){
//                map.put(assignee, new ArrayList<>());
//            }
//            map.get(assignee).add(item);
//        }
        Map<String, List<T>> map;
        map = list.stream()
                .collect(Collectors.groupingBy(Ticket:: getAssignee, Collectors.toList()));
        return map;
    }

    public static PriorityQueue<Ticket> naturalQueue = new PriorityQueue<>();//this internally uses compareTo implementation of Ticket
    public static PriorityQueue<Ticket> ticketPriorityQueue = new PriorityQueue<>(TicketComparator.ticketComparatorFirst);

    public static <T extends Ticket> T oldest(List<T> tickets){
        int size=tickets.size();
        if(size==0){
            return null;
        }
        T oldestTicket=tickets.getFirst();//get(0) is replaced with getFirst()
        for(T ticket: tickets){
            if(ticket.getCreatedAt().isBefore(oldestTicket.getCreatedAt())){
                oldestTicket=ticket;
            }
        }
        return oldestTicket;
    }
}
