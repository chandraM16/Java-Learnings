import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// Lesson 5.1 debug (REQUIRED). Run: java exercies/phase5/lesson1/PriceImport.java
//
// Target output:
//   file problem: NoSuchFileException
//   12 -> price 12
//   abc -> bad number
//   null price: this is a bug in our code
//   quantity must be > 0
public class PriceImport {

    // (1) Does not compile. A missing file is the caller's decision, so don't handle it here.
    static String readFile(String path) throws IOException {
        return Files.readString(Path.of(path));
    }

    // (2) Compiles, but hides a bug: a null price must NOT be reported as "bad number".
    static String parsePrice(String text) {
        try {
            return "price " + Integer.parseInt(text.strip());
        } catch (NumberFormatException e) {
            return "bad number";
        }
        
    }

    // (3) Does not compile where it is called. Wrong kind of exception for a wrong argument.
    static void checkQuantity(int quantity) throws IllegalArgumentException {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be > 0");
        }
    }

    // main is off-limits. Only edit the three methods above.
    public static void main(String[] args) {
        try {
            System.out.println(readFile("missing-prices.txt"));
        } catch (IOException e) {
            System.out.println("file problem: " + e.getClass().getSimpleName());
        }

        System.out.println("12 -> " + parsePrice("12"));
        System.out.println("abc -> " + parsePrice("abc"));

        try {
            System.out.println("null -> " + parsePrice(null));
        } catch (NullPointerException e) {
            System.out.println("null price: this is a bug in our code");
        }

        try {
            checkQuantity(0);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}
