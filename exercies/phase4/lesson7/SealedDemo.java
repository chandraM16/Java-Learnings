import java.util.List;

// Lesson 4.7: Sealed types and pattern matching. Run: java exercies/phase4/lesson7/SealedDemo.java
public class SealedDemo {

    // Only these three types may implement Payment. The compiler knows the full list.
    sealed interface Payment permits Card, Upi, Cash {}

    record Card(String last4, long paise) implements Payment {}
    record Upi(String vpa, long paise) implements Payment {}
    record Cash(long paise) implements Payment {}

    // Type patterns: check the type and get a variable in one step
    static String label(Payment p) {
        return switch (p) {
            case Card c -> "card ending " + c.last4();
            case Upi u -> "upi " + u.vpa();
            case Cash c -> "cash";
        };                                  // no default: all three types are covered
    }

    // Record patterns: take the fields out directly. 'when' adds a condition. '_' = not needed.
    static long feePaise(Payment p) {
        return switch (p) {
            case Card(_, long paise) when paise > 100_000 -> paise * 3 / 100;
            case Card(_, long paise) -> paise * 2 / 100;
            case Upi _ -> 0;
            case Cash _ -> 0;
        };
    }

    static String inspect(Object o) {
        if (o instanceof String s && s.length() > 3) {     // s exists only where the check passed
            return "long string " + s.toUpperCase();
        }
        if (o instanceof Card(String last4, _)) {          // a record pattern works in instanceof too
            return "card " + last4;
        }
        return "something else";
    }

    static String safeLabel(Payment p) {
        return switch (p) {
            case null -> "no payment";
            case Card _, Upi _ -> "online";
            case Cash _ -> "offline";
        };
    }

    public static void main(String[] args) {
        List<Payment> payments = List.of(
                new Card("4242", 50_000), new Card("1111", 200_000), new Upi("meera@upi", 30_000), new Cash(10_000));

        System.out.println("--- 1. switch on type");
        for (Payment p : payments) {
            System.out.println(label(p) + ", fee " + feePaise(p));
        }

        System.out.println("--- 2. instanceof patterns");
        System.out.println(inspect("hello"));
        System.out.println(inspect("hi"));
        System.out.println(inspect(new Card("4242", 1)));

        System.out.println("--- 3. null");
        System.out.println(safeLabel(null));
        try {
            label(null);
        } catch (NullPointerException e) {
            System.out.println("label(null): NullPointerException");
        }
    }
}
