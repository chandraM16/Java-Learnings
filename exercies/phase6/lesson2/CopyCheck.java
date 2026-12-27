import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

// Tests BankExport.copy with files of different sizes.
// Run from the repo root: java exercies/phase6/lesson2/CopyCheck.java
public class CopyCheck {

    public static void main(String[] args) throws IOException {
        for (int size : new int[] {0, 100, 1024, 2500, 3000, 10_000}) {
            byte[] original = new byte[size];
            for (int i = 0; i < size; i++) {
                original[i] = (byte) (i % 100);
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();   // an OutputStream that writes to memory
            BankExport.copy(new ByteArrayInputStream(original), out);
            boolean same = Arrays.equals(original, out.toByteArray());
            System.out.println((same ? "ok    " : "WRONG ") + size + " bytes in, " + out.size() + " bytes out");
        }
    }
}
