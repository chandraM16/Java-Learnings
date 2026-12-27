import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

// Lesson 6.2: bytes, chars, buffering. Run from the repo root: java exercies/phase6/lesson2/StreamsDemo.java
// Files are written under out/phase6/streams (ignored by git).
public class StreamsDemo {

    public static void main(String[] args) throws IOException {
        Path dir = Path.of("out/phase6/streams");
        Files.createDirectories(dir);

        System.out.println("--- 1. a charset turns chars into bytes");
        System.out.println("A  -> " + Arrays.toString("A".getBytes(StandardCharsets.UTF_8)));
        System.out.println("é  -> " + Arrays.toString("é".getBytes(StandardCharsets.UTF_8)));
        System.out.println("₹  -> " + Arrays.toString("₹".getBytes(StandardCharsets.UTF_8)));

        System.out.println("--- 2. reading with the wrong charset");
        byte[] utf8 = "café".getBytes(StandardCharsets.UTF_8);
        System.out.println(new String(utf8, StandardCharsets.UTF_8));
        System.out.println(new String(utf8, StandardCharsets.ISO_8859_1));     // no exception, just wrong text

        Path legacy = dir.resolve("legacy.txt");
        Files.writeString(legacy, "café", StandardCharsets.ISO_8859_1);
        try {
            Files.readString(legacy);                                         // expects UTF-8
        } catch (MalformedInputException e) {
            System.out.println("MalformedInputException: " + e.getMessage());
        }
        System.out.println(Files.readString(legacy, StandardCharsets.ISO_8859_1));

        System.out.println("--- 3. a buffer collects first, writes later");
        Path note = dir.resolve("note.txt");
        try (BufferedWriter writer = Files.newBufferedWriter(note)) {
            writer.write("hello");
            System.out.println("after write: " + Files.size(note) + " bytes on disk");
            writer.flush();
            System.out.println("after flush: " + Files.size(note) + " bytes on disk");
            writer.write(" world");
        }                                                                     // close() flushes the rest
        System.out.println("after close: " + Files.size(note) + " bytes on disk");

        System.out.println("--- 4. why buffers exist: 200,000 single-byte writes");
        Path big = dir.resolve("big.bin");
        long start = System.nanoTime();
        try (OutputStream out = Files.newOutputStream(big)) {
            for (int i = 0; i < 200_000; i++) out.write('x');                 // every write asks the OS
        }
        System.out.println("without buffer: " + (System.nanoTime() - start) / 1_000_000 + " ms");
        start = System.nanoTime();
        try (OutputStream out = new BufferedOutputStream(Files.newOutputStream(big))) {
            for (int i = 0; i < 200_000; i++) out.write('x');                 // asks the OS once per 8 KB
        }
        System.out.println("with buffer:    " + (System.nanoTime() - start) / 1_000_000 + " ms");

        System.out.println("--- 5. read text line by line");
        Files.writeString(note, "asha,250\n\nravi,90\n");
        try (BufferedReader reader = Files.newBufferedReader(note)) {
            String line;
            while ((line = reader.readLine()) != null) {                      // null = end, "" = empty line
                System.out.println("[" + line + "]");
            }
        }

        System.out.println("--- 6. read bytes in chunks");
        try (InputStream in = Files.newInputStream(note)) {
            byte[] buffer = new byte[8];
            int n;
            while ((n = in.read(buffer)) != -1) {                             // n = how many bytes arrived, -1 = end
                System.out.println("got " + n + " bytes");
            }
        }
    }
}
