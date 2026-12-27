import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

// Phase 6 from zero. Run it 3 times from the repo root: java exercies/phase6/lesson0/Basics.java
public class Basics {

    public static void main(String[] args) throws IOException {
        Path dir = Path.of("out/phase6/basics");
        Files.createDirectories(dir);

        System.out.println("--- 1. memory forgets, a file remembers");
        int inMemory = 0;
        inMemory++;
        Path counter = dir.resolve("counter.txt");
        int onDisk = 0;
        if (Files.exists(counter)) {
            onDisk = Integer.parseInt(Files.readString(counter));   // text "2" -> number 2
        }
        onDisk++;
        Files.writeString(counter, String.valueOf(onDisk));         // number 3 -> text "3"
        System.out.println("variable: " + inMemory + ", file: " + onDisk);

        System.out.println("--- 2. a file is only a row of numbers (bytes)");
        Path hi = dir.resolve("hi.txt");
        Files.writeString(hi, "Hi\n");
        System.out.println(Arrays.toString(Files.readAllBytes(hi)));

        System.out.println("--- 3. InputStream: one byte per read(), -1 at the end");
        try (InputStream in = Files.newInputStream(hi)) {           // open
            System.out.println(in.read());                          // read, the position moves forward
            System.out.println(in.read());
            System.out.println(in.read());
            System.out.println(in.read());
        }                                                           // close

        System.out.println("--- 4. same file, read as bytes and as chars");
        Path price = dir.resolve("price.txt");
        Files.writeString(price, "₹5");
        try (InputStream in = Files.newInputStream(price)) {
            System.out.println("InputStream: " + in.read() + " " + in.read() + " " + in.read() + " " + in.read());
        }
        try (Reader reader = Files.newBufferedReader(price)) {
            System.out.println("Reader:      " + (char) reader.read() + " " + (char) reader.read());
        }

        System.out.println("--- 5. BufferedReader: one line per readLine(), null at the end");
        Path orders = dir.resolve("orders.txt");
        Files.writeString(orders, "asha,250\nravi,90\n");
        try (BufferedReader reader = Files.newBufferedReader(orders)) {
            System.out.println(reader.readLine());
            System.out.println(reader.readLine());
            System.out.println(reader.readLine());
        }
    }
}
