
import java.util.List;

// Lesson 4.8, Ex 2 (REQUIRED debug). Three bugs: one does not compile, two are silent.
// Run: java exercies/phase4/lesson8/ShippingMail.java
//
// Target output (no spaces at the start of any line):
// Hi meera,
// order A1: pack it, arrives in 7 days
// Hi zoya,
// order A2: ship it, arrives in 2 days
// Hi kabir,
// order A3: track it, arrives in 2 days
public class ShippingMail {

    enum Status {
        NEW, PACKED, SHIPPED
    }

    record Order(String id, String customer, String plan, Status status) {}

    // (1) free plan: 7 days, plus and vip: 5 days faster
    static int deliveryDays(String plan) {
        return switch (plan) {
            case "free" ->
                7;
            case "plus", "vip" -> {
                int normal = 7;
                yield normal - 5;
            }
            default ->
                throw new IllegalArgumentException("unknown plan: " + plan);
        };
    }

    // (2) NEW: "pack it", PACKED: "ship it", SHIPPED: "track it".
    //     Fix it so that a forgotten status gives a compile error here.
    static String nextStep(Status status) {
        String step = switch (status) {
            case NEW ->
                "pack it";
            case PACKED ->
                "ship it";
            case SHIPPED ->
                "track it";
        };
        return step;
    }

    // (3) the mail text, without spaces at the start of the lines
    static String mail(Order o) {
        return """
        Hi %s,
        order %s: %s, arrives in %d days
        """.formatted(o.customer(), o.id(), nextStep(o.status()), deliveryDays(o.plan()));
    }

    // Only edit the three methods above. Everything else is off-limits.
    public static void main(String[] args) {
        List<Order> orders = List.of(
                new Order("A1", "meera", "free", Status.NEW),
                new Order("A2", "zoya", "vip", Status.PACKED),
                new Order("A3", "kabir", "plus", Status.SHIPPED));

        for (Order o : orders) {
            System.out.print(mail(o));
        }
    }
}
