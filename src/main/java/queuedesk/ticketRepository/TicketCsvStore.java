package queuedesk.ticketRepository;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import queuedesk.TicketManager.AccessLevel;
import queuedesk.TicketManager.AccessRequestTicket;
import queuedesk.TicketManager.BugTicket;
import queuedesk.TicketManager.FeatureRequestTicket;
import queuedesk.TicketManager.Priority;
import queuedesk.TicketManager.Severity;
import queuedesk.TicketManager.Status;
import queuedesk.TicketManager.Ticket;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class TicketCsvStore {
    private static final String[] HEADERS = {
            "type", "id", "title", "description", "requester", "status", "priority",
            "createdAt", "updatedAt", "assignee", "tags", "severity", "stepsToReproduce",
            "escalated", "escalationLevel", "votes", "businessJustification", "accessLevel",
            "systemName"
    };
    //.get()
    //Finalizes configuration and returns immutable CSVFormat instance
    private static final CSVFormat READ_FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader()
            .setSkipHeaderRecord(true)
            .get();
    private static final CSVFormat WRITE_FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader(HEADERS)
            .get();

    private final Path path;

    public TicketCsvStore(Path path) {
        this.path = path;
    }

    public Path getPath() {
        return path;
    }

    public List<Ticket> loadAll() throws IOException {
        if (Files.notExists(path) || Files.size(path) == 0) {
            return new ArrayList<>();
        }

        try (CSVParser parser = CSVParser.parse(path, StandardCharsets.UTF_8, READ_FORMAT)) {
            return parser.stream().map(this::fromRecord).toList();
        }
    }

    public void saveAll(List<? extends Ticket> tickets) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                path,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING);
             CSVPrinter printer = new CSVPrinter(writer, WRITE_FORMAT)) {
            tickets.stream()
                    .map(this::toRecord)
                    .forEach(record -> {
                        try {
                            printer.printRecord(record);
                        } catch (IOException e) {
                            throw new UncheckedIOException(e);
                        }
                    });
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
    }
    //ideally we should put a check to see if the ticket with the same id already exists in the csv file or not

    //what if we want to save a single ticket
    public void save(Ticket ticket) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        List<Ticket> tickets = loadAll();
        //check if the ticket with the same id already exists in the csv file or not
        for (Ticket ticket1 : tickets) {
            if (ticket1.getId() == ticket.getId()) {
                throw new IllegalArgumentException("Ticket with ID " + ticket.getId() + " already exists in the CSV file.");
            }
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                path,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND);
             CSVPrinter printer = new CSVPrinter(writer, WRITE_FORMAT)) {
                            printer.printRecord(toRecord(ticket));
                        } catch (IOException e) {
                            throw new UncheckedIOException(e);
                        }
        catch (UncheckedIOException e) {
            throw e.getCause();
        }
    }
    private List<String> toRecord(Ticket ticket) {
        List<String> row = new ArrayList<>(Arrays.asList(
                ticketType(ticket),
                Integer.toString(ticket.getId()),
                text(ticket.getTitle()),
                text(ticket.getDescription()),
                text(ticket.getRequester()),
                ticket.getStatus().name(),
                ticket.getPriority().name(),
                ticket.getCreatedAt().toString(),
                ticket.getUpdatedAt().toString(),
                text(ticket.getAssignee()),
                ticket.getTags().stream().sorted().collect(Collectors.joining("\u001F")),
                "", "", "", "", "", "", "", ""
        ));

        if (ticket instanceof BugTicket bug) {
            row.set(11, bug.getSeverity().name());
            row.set(12, bug.getStepsToReproduce());
            row.set(13, Boolean.toString(bug.isEscalated()));
            row.set(14, Integer.toString(bug.escalationLevel()));
        } else if (ticket instanceof FeatureRequestTicket feature) {
            row.set(15, Integer.toString(feature.getVotes()));
            row.set(16, feature.getBusinessJustification());
        } else if (ticket instanceof AccessRequestTicket access) {
            row.set(13, Boolean.toString(access.isEscalated()));
            row.set(14, Integer.toString(access.escalationLevel()));
            row.set(17, text(access.getAccessLevel() == null ? null : access.getAccessLevel().name()));
            row.set(18, text(access.getSystemName()));
        }
        return row;
    }

    private Ticket fromRecord(CSVRecord record) {
        try {
            int id = Integer.parseInt(record.get("id"));
            LocalDateTime createdAt = LocalDateTime.parse(record.get("createdAt"));
            LocalDateTime updatedAt = LocalDateTime.parse(record.get("updatedAt"));
            Set<String> tags = record.get("tags").isEmpty()
                    ? new HashSet<>()
                    : Arrays.stream(record.get("tags").split("\u001F", -1)).collect(Collectors.toSet());
            String title = record.get("title");
            String description = record.get("description");
            String requester = record.get("requester");
            Status status = Status.valueOf(record.get("status"));
            Priority priority = Priority.valueOf(record.get("priority"));
            String assignee = nullable(record.get("assignee"));

            Ticket ticket = switch (record.get("type")) {
                case "BUG" -> BugTicket.builder()
                        .id(id).title(title).description(description).requester(requester)
                        .status(status).priority(priority).createdAt(createdAt).updatedAt(updatedAt)
                        .assignee(assignee).tags(tags)
                        .severity(Severity.valueOf(record.get("severity")))
                        .stepsToReproduce(nullable(record.get("stepsToReproduce")))
                        .escalated(Boolean.parseBoolean(record.get("escalated")))
                        .escalationLevel(integerOrZero(record.get("escalationLevel")))
                        .build();
                case "FEATURE_REQUEST" -> FeatureRequestTicket.builder()
                        .id(id).title(title).description(description).requester(requester)
                        .status(status).priority(priority).createdAt(createdAt).updatedAt(updatedAt)
                        .assignee(assignee).tags(tags)
                        .votes(integerOrZero(record.get("votes")))
                        .businessJustification(nullable(record.get("businessJustification")))
                        .build();
                case "ACCESS_REQUEST" -> AccessRequestTicket.builder()
                        .id(id).title(title).description(description).requester(requester)
                        .status(status).priority(priority).createdAt(createdAt).updatedAt(updatedAt)
                        .assignee(assignee).tags(tags)
                        .accessLevel(enumOrNull(AccessLevel.class, record.get("accessLevel")))
                        .systemName(nullable(record.get("systemName")))
                        .escalated(Boolean.parseBoolean(record.get("escalated")))
                        .escalationLevel(integerOrZero(record.get("escalationLevel")))
                        .build();
                default -> throw new IllegalArgumentException("Unknown ticket type: " + record.get("type"));
            };
            Ticket.ensureNextIdAfter(id);
            return ticket;
        } catch (RuntimeException e) {
            throw new IllegalArgumentException(
                    "Invalid ticket data in CSV record " + record.getRecordNumber() + ": " + e.getMessage(), e);
        }
    }

    private String ticketType(Ticket ticket) {
        if (ticket instanceof BugTicket) {
            return "BUG";
        }
        if (ticket instanceof FeatureRequestTicket) {
            return "FEATURE_REQUEST";
        }
        if (ticket instanceof AccessRequestTicket) {
            return "ACCESS_REQUEST";
        }
        throw new IllegalArgumentException("Unsupported ticket type: " + ticket.getClass().getName());
    }

    private String text(String value) {
        return value == null ? "" : value;
    }

    private String nullable(String value) {
        return value.isEmpty() ? null : value;
    }

    private int integerOrZero(String value) {
        return value.isEmpty() ? 0 : Integer.parseInt(value);
    }

    private <E extends Enum<E>> E enumOrNull(Class<E> enumType, String value) {
        return value.isEmpty() ? null : Enum.valueOf(enumType, value);
    }
}
