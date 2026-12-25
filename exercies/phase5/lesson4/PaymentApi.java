
import java.util.List;

// Lesson 5.4 debug (REQUIRED). Run: java exercies/phase5/lesson4/PaymentApi.java
// Everything compiles. All three bugs are about exception design.
//
// Target output:
//   200 paid 40, balance 60
//   400 invalid amount 'abc'
//   400 amount must be > 0
//   409 not enough balance
//   500 internal error
//   200 paid 10, balance 50
public class PaymentApi {

    static class InsufficientBalanceException extends RuntimeException {

        InsufficientBalanceException() {
            super("not enough balance");
        }
    }

    // Pretend external service. Off-limits. It is down for amount 13.
    static class Gateway {

        static void charge(int amount) {
            if (amount == 13) {
                throw new IllegalStateException("gateway timeout at 10.0.0.7");
            }
        }
    }

    private static int balance = 100;

    // (1) Hides the bad input, so the user gets a misleading error.
    static int parseAmount(String text) {
        int amount = 0;
        try {
            amount = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("invalid amount '" + text + "'", e);
        }
        return amount;
    }

    // (2) A failed payment must leave the balance unchanged.
    static void pay(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be > 0");
        }
        if (balance - amount < 0) {
            throw new InsufficientBalanceException();
        }
        Gateway.charge(amount);
        balance -= amount;
    }

    // (3) Every failure becomes a 400, and internal details reach the user.
    static String handle(String text) {
        try {
            int amount = parseAmount(text);
            pay(amount);
            return "200 paid " + amount + ", balance " + balance;
        } catch (InsufficientBalanceException e) {
            return "409 " + e.getMessage();
        } catch (IllegalArgumentException e) {
            return "400 " + e.getMessage();
        } catch (RuntimeException e) {
            return "500 " + "internal error";
        }
    }

    // main is off-limits.
    public static void main(String[] args) {
        for (String request : List.of("40", "abc", "-5", "500", "13", "10")) {
            System.out.println(handle(request));
        }
    }
}
