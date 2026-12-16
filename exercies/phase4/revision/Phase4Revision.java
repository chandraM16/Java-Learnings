import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.partitioningBy;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

// Phase 4 revision drill (4.1-4.4). PREDICT every numbered line first, write it down, THEN run.
public class Phase4Revision {

    record Txn(String id, String user, String type, long paise) {}

    enum Priority { LOW, HIGH, MEDIUM }

    public static void main(String[] args) {
        List<Txn> txns = List.of(
                new Txn("T1", "asha", "DEBIT", 5000),
                new Txn("T2", "ravi", "CREDIT", 20000),
                new Txn("T3", "asha", "DEBIT", 12000),
                new Txn("T4", "ravi", "DEBIT", 3000),
                new Txn("T5", "neel", "CREDIT", 7000));

        // ---- 4.1 lambdas / 4.2 method references ----
        Predicate<Txn> isDebit = t -> t.type().equals("DEBIT");
        System.out.println(txns.stream().filter(isDebit.negate()).map(Txn::id).toList());        // (1)

        String prefix = "TX-";
        Function<String, String> tag = prefix::concat;
        prefix = "ZZ-";
        System.out.println(tag.apply("9"));                                                      // (2)

        // ---- 4.3 streams ----
        System.out.println(txns.stream().filter(isDebit).mapToLong(Txn::paise).sum());           // (3)

        Stream<Txn> s = txns.stream().filter(t -> {
            System.out.println("see " + t.id());
            return t.paise() > 10000;
        });
        System.out.println("start");
        System.out.println(s.findFirst().map(Txn::id).orElse("none"));                           // (4) all lines, in order

        System.out.println(List.of(List.of("a", "b"), List.<String>of(), List.of("b", "c"))
                .stream().flatMap(List::stream).distinct().count());                             // (5)

        System.out.println(txns.stream()
                .sorted(Comparator.comparingLong(Txn::paise).reversed())
                .limit(2).map(Txn::id).collect(joining("|")));                                   // (6)

        System.out.println(Stream.of(Priority.MEDIUM, Priority.HIGH, Priority.LOW).sorted().toList()); // (7)

        // ---- 4.4 collectors ----
        Map<String, Long> perUser = txns.stream().collect(groupingBy(Txn::user, TreeMap::new, counting()));
        System.out.println(perUser);                                                             // (8)

        Map<Boolean, List<String>> bigOrNot = txns.stream()
                .collect(partitioningBy(t -> t.paise() > 50000, mapping(Txn::id, toList())));
        System.out.println(bigOrNot);                                                            // (9)

        try {
            Map<String, Long> byUser = txns.stream().collect(toMap(Txn::user, Txn::paise));
            System.out.println(byUser);                                                          // (10)
        } catch (IllegalStateException e) {
            System.out.println("crash: " + e.getMessage());
        }

        Map<String, Long> spent = txns.stream()
                .collect(toMap(Txn::user, Txn::paise, Long::sum, TreeMap::new));
        System.out.println(spent);                                                               // (11)

        // ---- compile or not? Uncomment ONE at a time, predict, then compile ----
        // int limit = 10000;
        // limit = 15000;
        // Predicate<Txn> big = t -> t.paise() > limit;                                          // (12)

        // Map<String, Integer> countPerUser = txns.stream().collect(groupingBy(Txn::user, counting())); // (13)
    }
}
