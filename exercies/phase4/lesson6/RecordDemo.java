
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

// Lesson 4.6: Records. Run: java exercies/phase4/lesson6/RecordDemo.java
public class RecordDemo {

    // The old way: a small immutable data class, written by hand
    static final class MoneyClass {

        private final String currency;
        private final long paise;

        MoneyClass(String currency, long paise) {
            this.currency = currency;
            this.paise = paise;
        }

        String currency() {
            return currency;
        }

        long paise() {
            return paise;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof MoneyClass m && paise == m.paise && currency.equals(m.currency);
        }

        @Override
        public int hashCode() {
            return Objects.hash(currency, paise);
        }

        @Override
        public String toString() {
            return "MoneyClass[currency=" + currency + ", paise=" + paise + "]";
        }
    }

    // The same thing as a record
    record Money(String currency, long paise) {}

    // A record with validation, normalization, an extra method, a factory and a "wither"
    record Product(String name, long pricePaise) {

        Product {                                   // compact constructor: no ( ), no this.x = x
            if (pricePaise < 0) {
                throw new IllegalArgumentException("price must not be negative: " + pricePaise);
            }
            name = name.trim();                     // changes the parameter; Java assigns the field after this block
        }

        static Product free(String name) {
            return new Product(name, 0);
        }

        boolean isFree() {
            return pricePaise == 0;
        }

        Product withPrice(long newPrice) {
            return new Product(name, newPrice);
        }
    }

    record LeakyCart(String id, List<String> items) {}

    record SafeCart(String id, List<String> items) {

        SafeCart {
            items = List.copyOf(items);
        }
    }

    public static void main(String[] args) {
        System.out.println("--- 1. what you get for free");
        Money a = new Money("INR", 500);
        Money b = new Money("INR", 500);
        System.out.println(a);
        System.out.println(a.paise());
        System.out.println(a.equals(b) + " " + (a == b));
        System.out.println(new HashSet<>(List.of(a, b)).size());
        // System.out.println(new MoneyClass("INR", 500));

        System.out.println("--- 2. compact constructor");
        System.out.println(new Product("  pen ", 1000));
        try {
            Product p = new Product("pen", -1);
        } catch (IllegalArgumentException e) {
            System.out.println("rejected: " + e.getMessage());
        }
        
        System.out.println("--- 3. methods, and 'changing' a record");

        Product pen = new Product("pen", 1000);
        Product cheaper = pen.withPrice(800);
        System.out.println(pen);
        System.out.println(cheaper);

        System.out.println(Product.free("sticker").isFree());

        System.out.println("--- 4. immutability is shallow");

        List<String> items = new ArrayList<>(List.of("pen"));
        LeakyCart leaky = new LeakyCart("C1", items);

        SafeCart safe = new SafeCart("C1", items);
        items.add("book");
        
        System.out.println(leaky);
        System.out.println(safe);
    }
}
