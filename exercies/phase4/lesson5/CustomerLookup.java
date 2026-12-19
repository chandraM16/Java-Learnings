
import java.util.List;
import java.util.Optional;

public class CustomerLookup {

    record Customer(String id, String name, String email) {

        // email can be null in the data, so this method says so in its return type
        Optional<String> findEmail() {
            return Optional.ofNullable(email);
        }
    }

    static final List<Customer> CUSTOMERS = List.of(
            new Customer("C1", "meera", "meera@shop.in"),
            new Customer("C2", "zoya", null));

    static int guestsCreated = 0;

    static Optional<Customer> findCustomer(String id) {
        return CUSTOMERS.stream().filter(c -> c.id().equals(id)).findFirst();
    }

    static Customer createGuest() {
        guestsCreated++;
        return new Customer("G" + guestsCreated, "guest", null);
    }

    // Only edit the lines under (1), (2), (3). Everything else is off-limits.
    public static void main(String[] args) {
        for (String id : List.of("C1", "C2", "C9")) {

            // (1) email of this customer, or "no email"
            String email = findCustomer(id).flatMap(Customer::findEmail).orElse("no email");

            // (2) name of this customer, or "unknown"
            String name = findCustomer(id).map(Customer::name).orElse("unknown");

            // (3) the customer, or a new guest if there is none
            Customer customer = findCustomer(id).orElseGet(() -> createGuest());

            System.out.println(id + ": " + name + ", " + email + ", using " + customer.id());
        }
        System.out.println("guests created: " + guestsCreated);
    }
}
