
import java.util.ArrayList;
import java.util.List;

// Lesson 4.6, Ex 2 (REQUIRED debug). Three bugs: one does not compile, two are silent.
// Run: java exercies/phase4/lesson6/OrderRecord.java
//
// Target output:
// Order[id=A1, customer=meera, status=PAID, items=[pen, book]]
// Order[id=A2, customer=zoya, status=NEW, items=[lamp]]
public class OrderRecord {

    record Order(String id, String customer, String status, List<String> items) {

        Order {
            // (1) customer names arrive with extra spaces: store them trimmed
            customer = customer.trim();

            // (2) later changes to the caller's list must not change this order
            items = List.copyOf(items);
        }

        Order withStatus(String newStatus) {
            return new Order(id, customer, newStatus, items);
        }
    }

    // Only edit the lines under (1), (2), (3). Everything else is off-limits.
    public static void main(String[] args) {
        List<String> cart = new ArrayList<>(List.of("pen", "book"));

        Order first = new Order("A1", "  meera ", "NEW", cart);

        cart.clear();               // the cart is reused for the next customer
        cart.add("lamp");
        Order second = new Order("A2", "zoya", "NEW", cart);

        // (3) the first order has been paid
        first = first.withStatus("PAID");

        System.out.println(first);
        System.out.println(second);
    }
}
