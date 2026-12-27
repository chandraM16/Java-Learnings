import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.stream.Stream;

// Lesson 6.1: Path and Files. Run from the repo root: java exercies/phase6/lesson1/FilesDemo.java
// Everything is written under out/phase6/demo (ignored by git), so open that folder and look.
public class FilesDemo {

    public static void main(String[] args) throws IOException {
        System.out.println("--- 1. a Path is only an address");
        Path dir = Path.of("out", "phase6", "demo");
        Path file = dir.resolve("orders.txt");               // like path.join(dir, "orders.txt")
        System.out.println(file);
        System.out.println(file.getFileName());
        System.out.println(file.getParent());
        System.out.println(Path.of("no/such/file.txt"));     // no error: nobody touched the disk

        System.out.println("--- 2. relative to the folder you ran java from");
        System.out.println("orders.txt is absolute? " + file.isAbsolute());
        System.out.println(file.toAbsolutePath());

        System.out.println("--- 3. write creates the file, but not the folder");
        Files.deleteIfExists(file);
        Files.deleteIfExists(dir);
        try {
            Files.writeString(file, "asha,250\n");
        } catch (NoSuchFileException e) {
            System.out.println("NoSuchFileException: " + e.getMessage());
        }
        Files.createDirectories(dir);                        // like mkdir -p, fine if it already exists
        Files.writeString(file, "asha,250\n");
        System.out.println("exists: " + Files.exists(file) + ", bytes: " + Files.size(file));

        System.out.println("--- 4. writing again replaces everything");
        Files.writeString(file, "ravi,90\n");
        System.out.print(Files.readString(file));

        System.out.println("--- 5. append must be asked for");
        Files.writeString(file, "asha,40\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        System.out.print(Files.readString(file));

        System.out.println("--- 6. three ways to read");
        String all = Files.readString(file);                 // one String, with the \n characters
        List<String> lines = Files.readAllLines(file);       // List, one element per line, no \n
        System.out.println(all.length() + " chars, " + lines.size() + " lines: " + lines);
        try (Stream<String> stream = Files.lines(file)) {    // lazy: file stays open, so close it
            System.out.println("asha has " + stream.filter(l -> l.startsWith("asha,")).count());
        }

        System.out.println("--- 7. safe save: write a temp file, then swap");
        Path temp = dir.resolve("orders.txt.tmp");
        Files.write(temp, List.of("asha,250", "ravi,90", "meena,10"));   // List in, one line each
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        System.out.println(Files.readAllLines(file) + ", temp still there? " + Files.exists(temp));

        System.out.println(Files.readString(Path.of("nope.txt")));

    }
}
