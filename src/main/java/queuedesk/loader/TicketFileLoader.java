package queuedesk.loader;
import queuedesk.TicketManager.Ticket;
import queuedesk.expectionPackage.InvalidTicketDataException;

import java.io.FileReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TicketFileLoader {

    public static List<Ticket> load(String path) throws InvalidTicketDataException {
        Map<String, Parser> parsers = Map.of(
                "BUG", new BugTicketParser(),
                "ACCESS_REQUEST", new AccessRequestTicketParser(),
                "FEATURE_REQUEST", new FeatureRequestTicketParser()
        );
        List<Ticket> tickets = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", -1);
                if (parts.length != 7) {
                    throw new InvalidTicketDataException(
                            "Invalid ticket data on line " + lineNumber + ": " + line);
                }
                for (int i = 0; i < parts.length; i++) {
                    parts[i] = parts[i].trim();
                }

                String type = parts[0];
                Parser parser = parsers.get(type);
                if (parser == null) {
                    throw new InvalidTicketDataException(
                            "Invalid ticket type on line " + lineNumber + ": " + type);
                }
                tickets.add(parser.parse(parts, lineNumber));
                lineNumber++;
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to read ticket file: " + path, e);
        }
        return tickets;
    }
}
//this load returns an object of tickets
