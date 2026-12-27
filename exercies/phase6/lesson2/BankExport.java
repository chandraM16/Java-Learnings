
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Lesson 6.2 debug (REQUIRED). Run from the repo root: java exercies/phase6/lesson2/BankExport.java
// Everything compiles. Each numbered method has at least one bug. The comment above it is the requirement.
//
// Target output:
//   rows: 4
//   total: 400
//   copied 2500 bytes, identical: true
//   legacy: café,120
public class BankExport {

    // (1) One line per row. The file must be complete and closed, even if a write fails halfway.
    static void writeRows(Path file, List<String> rows) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            for (String row : rows) {
                writer.write(row);
                writer.newLine();
            }
        }
    }

    // (2) Sum of the amounts. Files can be huge, so never load all lines at once. Leaves nothing open.
    static int total(Path file) throws IOException {
        int total = 0;
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            while ((line = reader.readLine()) != null) {
                total += Integer.parseInt(line.split(",")[1]);
            }
        }
        return total;
    }

    // (3) Exact copy, chunk by chunk. The caller opened both streams and closes them, so don't close them here.
    static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = in.read(buffer)) != -1) {
            out.write(buffer, 0, bytesRead);
        }
    }

    // (4) The old bank system sends its files in ISO-8859-1.
    static String readLegacy(Path file) throws IOException {
        return new String(Files.readAllBytes(file), StandardCharsets.ISO_8859_1);
    }

    // main is off-limits.
    public static void main(String[] args) throws IOException {
        Path dir = Path.of("out/phase6/bank");
        Files.createDirectories(dir);

        Path rows = dir.resolve("rows.csv");
        writeRows(rows, List.of("asha,250", "ravi,90", "meena,40", "john,20"));
        System.out.println("rows: " + Files.readAllLines(rows).size());
        System.out.println("total: " + total(rows));

        Path source = dir.resolve("photo.bin");
        Path target = dir.resolve("photo-copy.bin");
        Files.writeString(source, "x".repeat(2500));
        try (InputStream in = Files.newInputStream(source); OutputStream out = Files.newOutputStream(target)) {
            copy(in, out);
        }
        System.out.println("copied " + Files.size(target) + " bytes, identical: "
                + (Files.mismatch(source, target) == -1));   // -1 = no difference found

        Path legacy = dir.resolve("legacy.csv");
        Files.writeString(legacy, "café,120", StandardCharsets.ISO_8859_1);
        System.out.println("legacy: " + readLegacy(legacy));
    }
}
