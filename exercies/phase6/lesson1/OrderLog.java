
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.stream.Stream;

// Lesson 6.1 debug (REQUIRED). Run from the repo root: java exercies/phase6/lesson1/OrderLog.java
// Everything compiles. Each numbered method has at least one bug: read the comment above it, not only the output.
//
// Target output:
//   file: out/phase6/orderlog/orders.txt
//   before: []
//   asha: 2
//   all: [asha,250, ravi,90, asha,40]
//   cannot read out/phase6/orderlog, has cause: true
public class OrderLog {

    static class StorageException extends RuntimeException {

        StorageException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    // (1) The file orders.txt inside the given folder.
    static Path logFile(String dir) {
        Path path = Path.of(dir);
        path = path.resolve("orders.txt");
        return path;
    }

    // (2) Adds one order at the end of the file. Also works on day one, when neither folder nor file exists.
    static void append(Path file, String order) {
        try {
            if (!Files.exists(file)) {
                Files.createDirectories(file.getParent());
            }
            Files.writeString(file, order + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new StorageException("cannot write " + file, e);
        }
    }

    // (3) Runs on every request, so it must not leave the file open.
    static long countFor(Path file, String customer) {
        try (Stream<String> lines = Files.lines(file)) {
            return lines.filter(line -> line.startsWith(customer + ",")).count();
        } catch (IOException e) {
            throw new StorageException("cannot read " + file, e);
        }
    }

    // (4) No file yet is normal: empty list. Any other problem must reach the caller as a StorageException.
    static List<String> readAll(Path file) {
        try {
            return Files.readAllLines(file);
        } catch (NoSuchFileException e) {
            return List.of();
        } catch (IOException e) {
            throw new StorageException("cannot read " + file, e);
        }
    }

    // main is off-limits.
    public static void main(String[] args) throws IOException {
        Path file = logFile("out/phase6/orderlog");
        System.out.println("file: " + file);

        Files.deleteIfExists(Path.of("out/phase6/orderlog/orders.txt"));   // fresh start on every run
        Files.deleteIfExists(Path.of("out/phase6/orderlog"));
        System.out.println("before: " + readAll(file));

        append(file, "asha,250");
        append(file, "ravi,90");
        append(file, "asha,40");
        System.out.println("asha: " + countFor(file, "asha"));
        System.out.println("all: " + readAll(file));

        try {
            readAll(file.getParent());   // a folder, not a file: a real I/O problem
            System.out.println("no error reached the caller");
        } catch (StorageException e) {
            System.out.println(e.getMessage() + ", has cause: " + (e.getCause() != null));
        }
    }
}
