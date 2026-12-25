import com.chandan.ledger.Category;
import com.chandan.ledger.Expense;
import com.chandan.ledger.Ledger;

import java.math.BigDecimal;
import java.time.LocalDate;

// M4 Step 3: calls Ledger directly, without Cli. Don't change this file.
// Run from the workspace root, after mvn compile:
//   java -cp projects/ledger-cli/target/classes exercies/phase5/m4/LedgerCheck.java
public class LedgerCheck {

    static final Ledger ledger = new Ledger();

    public static void main(String[] args) {
        LocalDate today = LocalDate.now();
        tryAdd("negative  ", today, "-500");
        tryAdd("3 decimals", today, "99.999");
        tryAdd("future    ", today.plusDays(1), "50");
        tryAdd("valid     ", today, "50");
        System.out.println("stored: " + ledger.listSorted().size());
    }

    static void tryAdd(String label, LocalDate date, String amount) {
        try {
            Expense e = ledger.add(date, new BigDecimal(amount), Category.FOOD, "test");
            System.out.println(label + " -> added #" + e.getId());
        } catch (RuntimeException e) {   // wide on purpose: this file only shows WHICH exception came
            System.out.println(label + " -> " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
