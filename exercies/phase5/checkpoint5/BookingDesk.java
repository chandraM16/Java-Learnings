
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Checkpoint 5, Part C: 10 bugs. The comment above each method says what it must do.
// Don't change main, causeOf, Connection or readCurrency.
public class BookingDesk {

    // Parent of every error this app throws itself. getMessage() returns the given message.
    static class BookingException extends RuntimeException {

        BookingException(String message) {
            super(message);
        }

        BookingException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    // The room does not exist.
    static class RoomNotFoundException extends BookingException {

        RoomNotFoundException(String room) {
            super("no room " + room);
        }
    }

    static class Connection implements AutoCloseable {

        Connection() {
            System.out.println("  open db");
        }

        int price(String room) {
            if (room.equals("R3")) {
                throw new IllegalStateException("db 10.0.0.7 down");
            }
            return 500;
        }

        @Override
        public void close() {
            System.out.println("  close db");
        }
    }

    static final Map<String, Integer> freeSeats = new TreeMap<>(Map.of("R1", 5, "R2", 3, "R3", 4));

    static String readCurrency(String file) throws IOException {
        if (file.equals("missing.txt")) {
            throw new IOException("file not found: " + file);
        }
        return "INR";
    }

    // Returns the currency from the file. If the file can't be read: BookingException
    // "cannot read currency", which keeps the original exception.
    static String currency(String file) {
        try {
            return readCurrency(file);
        } catch (IOException e) {
            throw new BookingException("cannot read currency", e);
        }
    }

    // "2" -> 2. Text that is not a number: BookingException "invalid seats 'abc'",
    // which keeps the original exception.
    static int parseSeats(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new BookingException("invalid seats '" + text + "'", e);
        }
    }

    // Returns the price of one seat. The connection is closed in every case.
    static int priceOf(String room) {
        int price = 0;
        try (Connection connection = new Connection()) {
            price = connection.price(room);
        } catch (IllegalStateException e) {
            throw new RuntimeException("internal error", e);
        }
        return price;
    }

    // Takes the seats. A rejected booking must not change freeSeats.
    static void reserve(String room, int seats) {
        Integer free = freeSeats.get(room);
        if (free == null) {
            throw new RoomNotFoundException(room);
        }

        if (seats > free) {
            throw new BookingException("only " + free + " seats free in " + room);
        }
        freeSeats.put(room, free - seats);
    }

    // Books and returns the total price. Prints the audit line in every case.
    // Every exception reaches the caller.
    static int book(String room, String seatsText) {
        int total = 0;
        try {
            int seats = parseSeats(seatsText);
            int price = priceOf(room);
            reserve(room, seats);
            total = seats * price;
        } finally {
            System.out.println("  audit " + room);

        }
        return total;
    }

    // The boundary handler. Unknown room: 404 + message. Other BookingExceptions: 400 + message.
    // Anything else is our own bug: the user sees only "500 internal error",
    // the developer gets the stack trace.
    static String handle(String room, String seatsText) {
        try {
            return "200 total " + book(room, seatsText);
        } catch (RoomNotFoundException e) {
            return "404 " + e.getMessage();
        } catch (BookingException e) {
            return "400 " + e.getMessage();
        } catch (RuntimeException e) {
            e.printStackTrace();
            return "500 internal error";
        }
    }

    // Adds up the seats of all lines. A bad line is printed as "skipped: <message>",
    // and the lines after it still count.
    static int importSeats(List<String> lines) {
        int sum = 0;
        for (String line : lines) {
            try {
                sum += parseSeats(line);
            } catch (BookingException e) {
                System.out.println("skipped: " + e.getMessage());
            }
        }
        return sum;
    }

    static String causeOf(Exception e) {
        return e.getCause() == null ? "none" : e.getCause().getClass().getSimpleName();
    }

    public static void main(String[] args) {
        System.out.println("currency: " + currency("currency.txt"));
        try {
            currency("missing.txt");
        } catch (BookingException e) {
            System.out.println(e.getMessage() + ", cause: " + causeOf(e));
        }
        try {
            parseSeats("abc");
        } catch (BookingException e) {
            System.out.println(e.getMessage() + ", cause: " + causeOf(e));
        }

        System.out.println(handle("R1", "2"));
        System.out.println(handle("R2", "x"));
        System.out.println(handle("R9", "1"));
        System.out.println(handle("R1", "9"));
        System.out.println(handle("R3", "1"));
        System.out.println("free: " + freeSeats);

        System.out.println("imported: " + importSeats(List.of("2", "x", "3")));
    }
}
