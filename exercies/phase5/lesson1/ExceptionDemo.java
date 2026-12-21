import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// Lesson 5.1: Exception hierarchy, checked vs unchecked. Run: java exercies/phase5/lesson1/ExceptionDemo.java
public class ExceptionDemo {

    // CHECKED: reading a file can fail even if our code is perfect, so javac makes us say it.
    static String readFile(String path) throws IOException {
        return Files.readString(Path.of(path));
    }

    // UNCHECKED: the caller passed a wrong value. No 'throws' needed.
    static void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be > 0, got " + quantity);
        }
        System.out.println("quantity set to " + quantity);
    }

    // Walk up the parents of an exception's class
    static void printParents(Throwable t) {
        String line = "";
        for (Class<?> c = t.getClass(); c != Object.class; c = c.getSuperclass()) {
            line += (line.isEmpty() ? "" : " -> ") + c.getSimpleName();
        }
        System.out.println(line);
    }

    public static void main(String[] args) {
        System.out.println("--- 1. the family tree");
        printParents(new NumberFormatException());
        printParents(new IOException());
        printParents(new OutOfMemoryError());

        System.out.println("--- 2. checked: we must catch it or declare it");
        try {
            System.out.println(readFile("missing.txt"));
        } catch (IOException e) {
            System.out.println("caught " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }

        System.out.println("--- 3. unchecked: javac stays silent");
        try {
            setQuantity(2);
            setQuantity(0);
            System.out.println("this line never runs");
        } catch (IllegalArgumentException e) {
            System.out.println("caught: " + e.getMessage());
        }
    }
}
