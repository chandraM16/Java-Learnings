
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toMap;

// Checkpoint 4, Part C: 10 bugs. The comment above each piece of code says what it MUST do.
// Run: java exercies/phase4/checkpoint4/OrderDesk.java
// Do not change main. The target output is in assessments/checkpoint-4.md.
public class OrderDesk {

    sealed interface Payment permits Card, Upi, Cash {
    }

    record Card(String last4, long paise) implements Payment {}

    record Upi(String vpa, long paise) implements Payment {}

    record Cash(long paise) implements Payment {}

    // Customer names are stored without spaces around them.
    // Later changes to the caller's list must not change the order.
    record Order(String id, String customer, List<String> items, Payment payment) {

        Order {
            customer = customer.trim(); // runtime error because customer is not get get assigned to a new value
            items = List.copyOf(items); // runtime error because items is not get get assigned to a new value
        }
    }

    static int ticketsCreated = 0;

    static String newTicket() {
        ticketsCreated++;
        return "T" + ticketsCreated;
    }

    // The amount of any payment. A payment type added later must give a compile error here.
    static long amount(Payment p) {
        return switch (p) {
            case Card(_, long paise) ->
                paise;
            case Upi(_, long paise) ->
                paise;
            case Cash(long paise) ->
                paise; // runtime error because Cash payment type is not handled, adn we were using default case so it end up giving 0 for other payment types
        };
    }

    // Cards above 100000 paise: 3%. Other cards: 2%. Everything else: 0.
    static long fee(Payment p) {
        return switch (p) {
            case Card c when c.paise() > 100_000 ->
                c.paise() * 3 / 100; // error because = case is placed at wrong position
            case Card c ->
                c.paise() * 2 / 100;
            case Upi _, Cash _ ->
                0;
        };
    }

    // Total amount per customer, customers in alphabetical order.
    static Map<String, Long> totalByCustomer(List<Order> orders) {
        return new TreeMap<>(orders.stream()
                .collect(toMap(Order::customer, o -> amount(o.payment()), Long::sum))); // error because merger function is not provided
    }

    // How many orders each customer has, customers in alphabetical order.
    static Map<String, Long> ordersPerCustomer(List<Order> orders) {
        return orders.stream().collect(groupingBy(Order::customer, TreeMap::new, counting())); // error because counting() returns a Long  and we are using Integer
    }

    // Every item name once, in alphabetical order.
    static List<String> uniqueItems(List<Order> orders) {
        return orders.stream().flatMap(o -> o.items().stream()).distinct().sorted().toList(); // error because map() returns a List<List<String>> and we are using List<String>
    }

    // Ids of the n biggest orders, biggest first.
    static List<String> topOrders(List<Order> orders, int n) {
        return orders.stream()
                .sorted(Comparator.comparingLong((Order order) -> amount(order.payment())).reversed()) // error because we are not using the order parameter
                .limit(n)
                .map(Order::id)
                .toList();
    }

    static Optional<Order> findOrder(List<Order> orders, String id) {
        return orders.stream().filter(o -> o.id().equals(id)).findFirst();
    }

    // The customer of this order, or "unknown" if there is no such order.
    static String customerOf(List<Order> orders, String id) {
        return findOrder(orders, id).map(Order::customer).orElse("unknown");
    }

    // The order id if the order exists. Otherwise a new support ticket.
    static String orderOrTicket(List<Order> orders, String id) {
        return findOrder(orders, id).map(Order::id).orElseGet(() -> newTicket());
    }

    public static void main(String[] args) {
        List<String> cart = new ArrayList<>(List.of("pen", "book"));
        Order first = new Order("A1", " meera ", cart, new Card("4242", 50_000));
        cart.clear();

        List<Order> orders = List.of(
                first,
                new Order("A2", "zoya", List.of("lamp"), new Card("1111", 200_000)),
                new Order("A3", "meera", List.of("pen", "mug"), new Upi("meera@upi", 30_000)),
                new Order("A4", "kabir", List.of("book"), new Cash(90_000)));

        System.out.println(first);
        for (Order o : orders) {
            System.out.println(o.id() + ": amount " + amount(o.payment()) + ", fee " + fee(o.payment()));
        }
        System.out.println("totals: " + totalByCustomer(orders));
        System.out.println("orders: " + ordersPerCustomer(orders));
        System.out.println("items: " + uniqueItems(orders));
        System.out.println("top 2: " + topOrders(orders, 2));
        System.out.println("customers: " + customerOf(orders, "A4") + ", " + customerOf(orders, "Z9"));
        System.out.println("lookups: " + orderOrTicket(orders, "A1") + ", " + orderOrTicket(orders, "A2")
                + ", " + orderOrTicket(orders, "Z9"));
        System.out.println("tickets created: " + ticketsCreated);
    }
}
