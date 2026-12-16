
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.partitioningBy;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

public class Demo {

    public static void main(String[] args) {

        List<String> words = List.of("apple", "avocado", "banana", "blueberry", "cherry", "kiwi");

        Map<Character, List<String>> m1 = words.stream().collect(groupingBy(w -> w.charAt(0), TreeMap::new, toList()));
        System.out.println(m1);                                                          // (1)

        Map<Integer, Long> m2 = words.stream().collect(groupingBy(String::length, TreeMap::new, counting()));
        System.out.println(m2);                                                          // (2)

        System.out.println(words.stream().collect(partitioningBy(w -> w.length() > 20)));  // (3)
        System.out.println(words.stream().collect(groupingBy(w -> w.length() > 20)));      // (4)

        Map<Character, Integer> m5 = words.stream().collect(toMap(w -> w.charAt(0), w -> 1, Integer::sum));
        System.out.println(m5.get('b'));                                                 // (5)

        System.out.println(words.stream().limit(3).collect(joining("|", "<", ">")));     // (6)

        // words.stream().collect(toMap(w -> w.charAt(0), w -> w));                         // (7)

        // Map<Integer, Long> m8 = words.stream().collect(groupingBy(String::length, counting()));  // (8)

        // System.out.println(m8);
    }
}
