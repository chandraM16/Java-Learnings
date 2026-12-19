import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.NoSuchElementException;

// Lesson 4.8: switch expressions, text blocks, other modern features.
// Run: java exercies/phase4/lesson8/ModernDemo.java
public class ModernDemo {

    enum Status { NEW, PACKED, SHIPPED }

    // Arrow switch STATEMENT: does something, returns nothing. A missing case is silently skipped.
    static void log(Status s) {
        switch (s) {
            case NEW -> System.out.println("log: new order");
            case PACKED -> System.out.println("log: packed");
            case SHIPPED -> System.out.println("log: shipped");
        }
    }

    // Switch EXPRESSION: produces a value, so every case must be covered.
    static int daysLeft(Status s) {
        return switch (s) {
            case NEW -> 5;
            case PACKED -> {
                int transit = 2;
                yield transit + 1;          // a { } block hands back its value with yield
            }
            case SHIPPED -> 2;
        };
    }

    static int planDiscount(String plan) {
        return switch (plan) {
            case "plus", "vip" -> 20;
            case "free" -> 0;
            default -> throw new IllegalArgumentException("unknown plan: " + plan);   // an arm may throw
        };
    }

    public static void main(String[] args) {
        System.out.println("--- 1. switch statement vs expression");
        log(Status.NEW);
        log(Status.SHIPPED);                // prints nothing, no error
        System.out.println(daysLeft(Status.PACKED));
        System.out.println(planDiscount("vip"));

        System.out.println("--- 2. text blocks");
        String json = """
                {
                  "id": "%s",
                  "paise": %d
                }
                """.formatted("A1", 49900);
        System.out.print(json);

        String sql = """
                SELECT id, customer \
                FROM orders \
                WHERE status = ?""";
        System.out.println(sql);

        System.out.println("--- 3. first, last, reversed");
        List<String> ids = List.of("A1", "A2", "A3");
        System.out.println(ids.getFirst() + " " + ids.getLast() + " " + ids.reversed());
        System.out.println(ids);
        LinkedHashMap<String, Integer> stock = new LinkedHashMap<>();
        stock.put("pen", 5);
        stock.put("book", 2);
        System.out.println(stock.lastEntry());
        try {
            new ArrayList<String>().getFirst();
        } catch (NoSuchElementException e) {
            System.out.println("empty list: NoSuchElementException");
        }
    }
}
