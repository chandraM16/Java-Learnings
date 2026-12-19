import java.util.List;

// Lesson 4.7, Ex 2 (REQUIRED debug). Three bugs: two do not compile, one is silent.
// Run: java exercies/phase4/lesson7/RefundDesk.java
//
// Target output:
// card 4242: fee 1000, refund in 5 days
// card 1111: fee 6000, refund in 5 days
// upi meera@upi: fee 0, refund in 1 days
// cash: fee 0, refund in 0 days
public class RefundDesk {

    sealed interface Payment permits Card, Upi, Cash {}

    record Card(String last4, long paise) implements Payment {}
    record Upi(String vpa, long paise) implements Payment {}
    record Cash(long paise) implements Payment {}

    // (1) one label per payment type
    static String label(Payment p) {
        return switch (p) {
            case Card(String last4, _) -> "card " + last4;
            case Upi(String vpa, _) -> "upi " + vpa;
            case Cash _ -> "cash";
        };
    }

    // (2) cards: 3% above 100000 paise, otherwise 2%. Everything else is free.
    static long feePaise(Payment p) {
        return switch (p) {
            case Card c when c.paise() > 100_000 -> c.paise() * 3 / 100;
            case Card c -> c.paise() * 2 / 100;
            case Upi _ -> 0;
            case Cash _ -> 0;
        };
    }

    // (3) card: 5 days, upi: 1 day, cash: 0 days (same day).
    //     Fix it so that a new payment type added later gives a compile error here.
    static int refundDays(Payment p) {
        return switch (p) {
            case Card _ -> 5;
            case Upi _ -> 1;
            case Cash _ -> 0;
        };
    }

    // Only edit the three methods above. Everything else is off-limits.
    public static void main(String[] args) {
        List<Payment> payments = List.of(
                new Card("4242", 50_000), new Card("1111", 200_000), new Upi("meera@upi", 30_000), new Cash(10_000));

        for (Payment p : payments) {
            System.out.println(label(p) + ": fee " + feePaise(p) + ", refund in " + refundDays(p) + " days");
        }
    }
}
