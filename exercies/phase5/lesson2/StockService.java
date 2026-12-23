import java.util.List;

// Lesson 5.2 debug (REQUIRED). Run: java exercies/phase5/lesson2/StockService.java
//
// Target output:
//   pen left: 25
//   bad request: For input string: "abc"
//   bad request: blank sku
//   total checked
//   total failed: db down
//   open connections: 0
public class StockService {

    // Pretend DB connection. Off-limits.
    static class Connection implements AutoCloseable {
        static int open = 0;

        Connection() {
            open++;
        }

        int stock(String sku) {
            if (sku.isBlank()) {
                throw new IllegalArgumentException("blank sku");
            }
            if (sku.equals("DOWN")) {
                throw new IllegalStateException("db down");
            }
            return sku.length() * 10;
        }

        @Override
        public void close() {
            open--;
        }
    }

    // (1) Compiles, but leaks a connection when stock() throws.
    static int stockOf(String sku) {
        Connection connection = new Connection();
        int stock = connection.stock(sku);
        connection.close();
        return stock;
    }

    // (2) Does not compile. Only a bad request is handled here; "db down" must reach main.
    static String reserve(String sku, String quantity) {
        try {
            int left = stockOf(sku) - Integer.parseInt(quantity);
            return sku + " left: " + left;
        } catch (IllegalArgumentException | NumberFormatException e) {
            return "bad request: " + e.getMessage();
        }
    }

    // (3) Compiles, but the "db down" exception disappears and a wrong total comes back.
    static int totalStock(List<String> skus) {
        int total = 0;
        try {
            for (String sku : skus) {
                total += stockOf(sku);
            }
        } finally {
            System.out.println("total checked");
            return total;
        }
    }

    // main is off-limits. Only edit the three methods above.
    public static void main(String[] args) {
        System.out.println(reserve("pen", "5"));
        System.out.println(reserve("pen", "abc"));
        System.out.println(reserve("", "5"));

        try {
            System.out.println("total: " + totalStock(List.of("pen", "DOWN")));
        } catch (IllegalStateException e) {
            System.out.println("total failed: " + e.getMessage());
        }

        System.out.println("open connections: " + Connection.open);
    }
}
