import java.util.Optional;

public class Demo {

    static String fallback() {
        System.out.println("fallback ran");
        return "default";
    }

    public static void main(String[] args) {

        Optional<String> full = Optional.of("paid");
        Optional<String> empty = Optional.empty();

// (A) kaunsa exception, aur kis line par?
        // String n = null;
        // Optional<String> o = Optional.of(n);
        // System.out.println(o.orElse("none"));

// (B) poora printed output?
        // System.out.println(empty.orElse(fallback()));
        // System.out.println(empty.orElseGet(() -> fallback()));

// (C) output?
        System.out.println(full.filter(s -> s.length() > 10).map(String::toUpperCase).orElse("none"));
    }
}
