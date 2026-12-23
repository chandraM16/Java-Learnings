import java.time.DateTimeException;
import java.time.LocalDate;

// Lesson 5.2: finally, multi-catch, try-with-resources. Run: java exercies/phase5/lesson2/TryDemo.java
public class TryDemo {

    // A pretend DB connection. AutoCloseable = "I have a close() method, try can call it for you".
    static class Connection implements AutoCloseable {
        private final String name;

        Connection(String name) {
            this.name = name;
            System.out.println("  open " + name);
        }

        void query(String sql) {
            if (sql.isBlank()) {
                throw new IllegalArgumentException("empty query");
            }
            System.out.println("  run " + sql);
        }

        @Override
        public void close() {
            System.out.println("  close " + name);
        }
    }

    static void withFinally(String text) {
        try {
            System.out.println("  parsed " + Integer.parseInt(text));
        } catch (NumberFormatException e) {
            System.out.println("  caught " + e.getMessage());
        } finally {
            System.out.println("  finally");
        }
    }

    // Two unrelated exceptions, same handling
    static void parseLine(String amount, String date) {
        try {
            System.out.println("  ok " + Integer.parseInt(amount) + " on " + LocalDate.parse(date));
        } catch (NumberFormatException | DateTimeException e) {
            System.out.println("  bad line: " + e.getClass().getSimpleName());
        }
    }

    // close() is a normal line: an exception above it skips it
    static void leaky(String sql) {
        Connection c = new Connection("leaky");
        c.query(sql);
        c.close();
    }

    // Java calls close() for us, whatever happens in the block
    static void safe(String sql) {
        try (Connection c = new Connection("safe")) {
            c.query(sql);
        }
    }

    public static void main(String[] args) {
        System.out.println("--- 1. finally runs in both cases");
        withFinally("42");
        withFinally("abc");

        System.out.println("--- 2. multi-catch");
        parseLine("250", "2026-12-23");
        parseLine("abc", "2026-12-23");
        parseLine("250", "2026-13-01");

        System.out.println("--- 3. manual close: leaks on an exception");
        try {
            leaky("");
        } catch (IllegalArgumentException e) {
            System.out.println("  caught " + e.getMessage());
        }

        System.out.println("--- 4. try-with-resources: always closed");
        safe("select 1");
        try {
            safe("");
        } catch (IllegalArgumentException e) {
            System.out.println("  caught " + e.getMessage());
        }
    }
}
