
import java.util.List;
import java.util.Optional;

public class Demo {

    static String fallback() {
        System.out.println("fallback ran");
        return "default";
    }

    public static void main(String[] args) {

        Optional<String> full = Optional.of("paid");
        Optional<String> empty = Optional.empty();

        System.out.println(full.map(String::toUpperCase));                    // (1)
        System.out.println(empty.map(String::toUpperCase));                   // (2)
        System.out.println(empty.map(String::length).orElse(0));              // (3)
        System.out.println(full.filter(s -> s.length() > 10).isPresent());    // (4)
        System.out.println(full.orElse(fallback()));                          // (5) poora printed output
        System.out.println(full.orElseGet(() -> fallback()));                 // (6) poora printed output
        System.out.println(List.of(5, 2, 9).stream().max(Integer::compare));  // (7)
        empty.get();                                                          // (8)
        String n = null;
        Optional.of(n);                                                       // (9)
    }
}
