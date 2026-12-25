import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

// Lesson 5.3 debug (REQUIRED). Run: java exercies/phase5/lesson3/OrderLookup.java
//
// Target output:
//   order 7: pen x 2
//   404: order 99 not found
//   id: 99
//   500: cannot read orders from missing.txt
//   caused by: NoSuchFileException
public class OrderLookup {

    private static final Map<Long, String> ORDERS = Map.of(7L, "pen x 2");

    // (1) Must be unchecked, and getMessage() must be "order <id> not found".
    static class OrderNotFoundException extends RuntimeException{
        private final long orderId;

        OrderNotFoundException(long orderId) {
            super("order " + orderId + " not found");
            this.orderId = orderId;
        }

        long getOrderId() {
            return orderId;
        }
    }

    static class StorageException extends RuntimeException {
        StorageException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    // (2) The original IOException is lost. Fix StorageException and this method.
    static String readOrders(String path) {
        try {
            return Files.readString(Path.of(path));
        } catch (IOException e) {
            throw new StorageException("cannot read orders from " + path, e);
        }
    }

    // (3) Too generic: the caller can't tell "not found" from any other failure.
    static String findOrder(long id) {
        String order = ORDERS.get(id);
        if (order == null) {
            throw new OrderNotFoundException(id);
        }
        return "order " + id + ": " + order;
    }

    // main is off-limits.
    public static void main(String[] args) {
        System.out.println(findOrder(7));

        try {
            System.out.println(findOrder(99));
        } catch (OrderNotFoundException e) {
            System.out.println("404: " + e.getMessage());
            System.out.println("id: " + e.getOrderId());
        }

        try {
            System.out.println(readOrders("missing.txt"));
        } catch (StorageException e) {
            System.out.println("500: " + e.getMessage());
            System.out.println("caused by: " + (e.getCause() == null ? "unknown" : e.getCause().getClass().getSimpleName()));
        }
    }
}
