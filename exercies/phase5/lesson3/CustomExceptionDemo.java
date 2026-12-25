import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// Lesson 5.3: custom exceptions and cause chains. Run: java exercies/phase5/lesson3/CustomExceptionDemo.java
public class CustomExceptionDemo {

    // A custom exception is a normal class. The parent decides: RuntimeException = unchecked.
    static class OutOfStockException extends RuntimeException {
        private final String sku;
        private final int available;

        OutOfStockException(String sku, int requested, int available) {
            super("only " + available + " of " + sku + " left, requested " + requested);   // becomes getMessage()
            this.sku = sku;
            this.available = available;
        }

        String getSku() {
            return sku;
        }

        int getAvailable() {
            return available;
        }
    }

    // Two parameters: our message + the original exception (the cause)
    static class ConfigException extends RuntimeException {
        ConfigException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static void reserve(String sku, int requested) {
        int available = 3;
        if (requested > available) {
            throw new OutOfStockException(sku, requested, available);
        }
        System.out.println("reserved " + requested + " " + sku);
    }

    // Low-level IOException goes in, an exception that speaks the caller's language comes out
    static String loadConfig(String path) {
        try {
            return Files.readString(Path.of(path));
        } catch (IOException e) {
            throw new ConfigException("cannot load config " + path, e);
        }
    }

    public static void main(String[] args) {
        System.out.println("--- 1. custom exception carries data");
        reserve("pen", 2);
        try {
            reserve("pen", 5);
        } catch (OutOfStockException e) {
            System.out.println(e.getMessage());
            System.out.println("suggest: " + e.getAvailable() + " x " + e.getSku());
        }

        System.out.println("--- 2. wrapping keeps the cause");
        try {
            loadConfig("app.yml");
        } catch (ConfigException e) {
            System.out.println("message: " + e.getMessage());
            System.out.println("cause:   " + e.getCause());
        }

        System.out.println("--- 3. nobody catches it: read the 'Caused by' line");
        loadConfig("app.yml");
    }
}
