import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class OptionalDemo {

    record Order(String id, long amountPaise) {}

    static final List<Order> ORDERS = List.of(new Order("A1", 49900), new Order("A2", 150000));

    // The return type tells the caller: "there may be no result"
    static Optional<Order> findOrder(String id) {
        return ORDERS.stream().filter(o -> o.id().equals(id)).findFirst();
    }

    static String slowDefault() {
        System.out.println("  slowDefault() ran");
        return "none";
    }

    public static void main(String[] args) {
        // 1. A box that is either full or empty
        System.out.println(findOrder("A1"));                                  // Optional[Order[...]]
        System.out.println(findOrder("Z9"));                                  // Optional.empty

        // 2. Three ways to create one
        System.out.println(Optional.of("pen"));                               // Optional[pen]
        System.out.println(Optional.ofNullable(null));                        // Optional.empty
        System.out.println(Optional.empty());                                 // Optional.empty

        // 3. map: change the value if there is one, skip if empty
        System.out.println(findOrder("A1").map(Order::amountPaise).orElse(0L));   // 49900
        System.out.println(findOrder("Z9").map(Order::amountPaise).orElse(0L));   // 0

        // 4. orElse always evaluates its argument, orElseGet only when empty
        System.out.println("orElse:");
        findOrder("A1").map(Order::id).orElse(slowDefault());
        System.out.println("orElseGet:");
        findOrder("A1").map(Order::id).orElseGet(() -> slowDefault());

        // 5. orElseThrow: "missing is an error here"
        try {
            findOrder("Z9").orElseThrow(() -> new IllegalArgumentException("no order with id Z9"));
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        // 6. get() on an empty Optional
        try {
            findOrder("Z9").get();
        } catch (NoSuchElementException e) {
            System.out.println("get(): " + e.getMessage());                   // No value present
        }

        // 7. ifPresent / ifPresentOrElse: do something, no value needed back
        findOrder("A2").ifPresent(o -> System.out.println("found " + o.id()));
        findOrder("Z9").ifPresentOrElse(
                o -> System.out.println("found " + o.id()),
                () -> System.out.println("not found"));
    }
}
