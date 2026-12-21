# Phase 4 — Modern Java — Notes

Revision notes for this phase. Every concept: **theory first**, **then a code snippet**, then an **example / gotcha** with real output (`// →`) or the exact error message. All outputs verified on JDK 25. See `notes.md` for the index of all phases.

Data used in the examples below (unless a section says otherwise):
```java
record Order(String id, String customer, long amountPaise, String status, List<String> items) {}

List<Order> orders = List.of(
        new Order("A1", "meera",  49900, "PAID",      List.of("pen", "book")),
        new Order("A2", "zoya",  150000, "CANCELLED", List.of("laptop")),
        new Order("A3", "meera", 275000, "PAID",      List.of("book", "bag")),
        new Order("A4", "arjun",   9900, "PAID",      List.of("pen")));
```

---

## 4.1 Lambdas & functional interfaces

### Functional interface
- **Functional interface** = an interface with **exactly one abstract method** (default/static methods don't count). `@FunctionalInterface` is optional; it just makes javac enforce the rule.
- A **lambda** is a short way to write an object that implements that one method.
- The **target type** (what the lambda is assigned to / passed as) decides *which* interface it implements. A lambda has no type of its own — unlike a JS arrow function, which is just a `Function` object.
- Phase 3 already used them: `Comparator<T>` is a functional interface (`compare`), so `(a, b) -> ...` was a lambda all along.

```java
@FunctionalInterface
interface DiscountRule {
    long apply(long amountPaise);          // the ONE abstract method
}

DiscountRule tenOff = amt -> amt * 90 / 100;   // lambda = an object implementing apply()
tenOff.apply(50000)                            // → 45000

List<String> words = new ArrayList<>(List.of("banana", "fig", "apple"));
words.sort((a, b) -> Integer.compare(a.length(), b.length()));   // a Comparator lambda
words                                                            // → [fig, apple, banana]
```
```java
@FunctionalInterface
interface TwoAbs { long apply(long a); long other(long b); }
// ❌ error: Unexpected @FunctionalInterface annotation
//      TwoAbs is not a functional interface

var f = (String s) -> s.length();
// ❌ error: cannot infer type for local variable f
//      (lambda expression needs an explicit target-type)      ← a lambda has no type of its own

Function<String, Integer> f = s -> s.length();   // ✅ the target type tells javac what it is
```

### Syntax
```java
(a, b) -> Integer.compare(a.length(), b.length())   // expression body, value is returned
s -> s.length()                                     // one param: parentheses optional
() -> "hello"                                       // no params
s -> { System.out.println(s); }                     // block body: use `return` yourself if a value is needed
(String s) -> s.length()                            // explicit parameter type (rarely needed)
```

### The four workhorses (`java.util.function`)
| Interface | Shape | Method | Use |
|---|---|---|---|
| `Function<T,R>` | T → R | `apply` | transform |
| `Predicate<T>` | T → boolean | `test` | yes/no check |
| `Supplier<T>` | () → T | `get` | produce / lazy value |
| `Consumer<T>` | T → void | `accept` | side effect |

```java
Function<String, Integer> len = s -> s.length();
Predicate<Order> isPaid = o -> o.status().equals("PAID");
Supplier<String> greeting = () -> "hello";
Consumer<String> log = s -> System.out.println("LOG " + s);

len.apply("pen")              // → 3
isPaid.test(orders.get(1))    // → false   (A2 is CANCELLED)
greeting.get()                // → hello
log.accept("order placed");   // → LOG order placed
```

- Also: `BiFunction<T,U,R>`, `UnaryOperator<T>` (= `Function<T,T>`), `BinaryOperator<T>`, `BiConsumer`, `BiPredicate`. Primitive versions (`IntPredicate`, `ToIntFunction`, …) avoid boxing.

```java
BiFunction<Long, Long, Long> add = (a, b) -> a + b;
UnaryOperator<String> upper = s -> s.toUpperCase();
BinaryOperator<Long> bigger = (a, b) -> Math.max(a, b);
IntPredicate isEven = n -> n % 2 == 0;            // int, no Integer boxing

add.apply(2L, 3L)        // → 5
upper.apply("paid")      // → PAID
bigger.apply(4L, 9L)     // → 9
isEven.test(7)           // → false
```

- `Predicate` can be combined with `and`, `or`, `negate`.

```java
Predicate<Order> isBig = o -> o.amountPaise() >= 100000;
orders.stream().filter(isPaid.and(isBig)).map(Order::id).toList()   // → [A3]
orders.stream().filter(isPaid.negate()).map(Order::id).toList()     // → [A2]
orders.stream().filter(isPaid.or(isBig)).map(Order::id).toList()    // → [A1, A2, A3, A4]
```

- Common library entry points: `list.removeIf(Predicate)`, `list.forEach(Consumer)`, `list.sort(Comparator)`, `map.computeIfAbsent(key, Function)`.

```java
List<String> tags = new ArrayList<>(List.of("ok", "", "urgent", " "));
tags.removeIf(t -> t.isBlank());            // Predicate
tags                                        // → [ok, urgent]
tags.forEach(t -> System.out.print("[" + t + "]"));   // Consumer → [ok][urgent]

Map<String, List<String>> byCustomer = new TreeMap<>();
for (Order o : orders) {
    byCustomer.computeIfAbsent(o.customer(), k -> new ArrayList<>()).add(o.id());   // Function
}
byCustomer                                  // → {arjun=[A4], meera=[A1, A3], zoya=[A2]}
```

### Capturing variables
- A lambda may **read** a local variable of the enclosing method only if it is **effectively final** (never reassigned after initialisation). Reassigning it — inside the lambda *or* anywhere else in the method — is a **compile error**.
- javac flags the **lambda's use** of the variable (the caret sits under the variable inside the lambda), not the reassignment line.
- Why: the lambda may run later / on another thread, and it gets a **copy** of the value, not the variable. Letting both sides mutate would silently diverge. (JS closures capture the *variable*, so `count++` inside a callback works there; in Java it doesn't.)
- Fields (`this.count`, static fields) are not captured locals — those can be mutated. Usually a smell; prefer a reduction (`sum`, `reduce`, collectors — 4.3/4.4).

```java
long total = 0;
orders.forEach(o -> total += o.amountPaise());
// ❌ error: local variables referenced from a lambda expression must be final or effectively final

int base = 10;
Function<Integer, Integer> g = x -> x + base;   // ❌ flagged HERE (caret under base)...
base = 20;                                      //    ...because of this later reassignment
```
```java
// ✅ fix 1 — no lambda for the mutation, then copy for any lambda that needs it
long total = 0;
for (Order o : orders) total += o.amountPaise();
long finalTotal = total;                         // effectively final (no `final` keyword needed)
Supplier<String> footer = () -> "TOTAL " + finalTotal;
footer.get()                                     // → TOTAL 484800

// ✅ fix 2 — let the stream do the adding (4.3)
long total2 = orders.stream().mapToLong(Order::amountPaise).sum();   // → 484800

// works, but a smell — mutating a static field from a lambda
static int counter = 0;
orders.forEach(o -> counter += 1);               // counter → 4
```

### Gotchas
- Wrong method name on the interface → `cannot find symbol`.
- Wrong arity / shape for the target type → `incompatible parameter types in lambda expression`.
- javac reports errors in waves: fixing the first batch can reveal more.

```java
Predicate<String> p = s -> s.isEmpty();
p.apply("x");             // ❌ error: cannot find symbol   symbol: method apply(String)   → p.test("x")

Supplier<String> s = x -> "a";
// ❌ error: incompatible types: incompatible parameter types in lambda expression
Supplier<String> s = () -> "a";   // ✅ Supplier takes no parameters
```

---

## 4.2 Method references

- A method reference is a shorter lambda for when the lambda **only calls one existing method**. `Class::method` / `obj::method` — no parentheses, no arguments.

| Kind | Form | Same as lambda |
|---|---|---|
| Static | `Integer::parseInt` | `s -> Integer.parseInt(s)` |
| Bound instance (specific object) | `prefix::concat`, `System.out::println` | `s -> prefix.concat(s)` |
| Unbound instance (any object of the type) | `String::length`, `String::compareTo` | `s -> s.length()`, `(a, b) -> a.compareTo(b)` |
| Constructor | `ArrayList::new`, `Item::new` | `() -> new ArrayList<>()`, `(n, p) -> new Item(n, p)` |

```java
record Item(String name, long pricePaise) {}

Function<String, Integer> parse = Integer::parseInt;      // static
String prefix = "INV-";
Function<String, String> withPrefix = prefix::concat;     // bound — always this `prefix` object
Function<String, Integer> length = String::length;        // unbound — the argument is the receiver
Comparator<String> natural = String::compareTo;           // unbound, 2 params: (a, b) -> a.compareTo(b)
Supplier<List<String>> fresh = ArrayList::new;            // constructor, no args
BiFunction<String, Long, Item> makeItem = Item::new;      // constructor, 2 args

parse.apply("42")                    // → 42
withPrefix.apply("7")                // → INV-7
length.apply("laptop")               // → 6
natural.compare("apple", "banana")   // → -1
fresh.get()                          // → []
makeItem.apply("pen", 1000L)         // → Item[name=pen, pricePaise=1000]

orders.stream().map(Order::id).forEach(System.out::print);   // → A1A2A3A4
```

- **Unbound rule:** the **first parameter becomes the receiver** (the object the method is called on), the rest become arguments. That's why `String::compareTo` fits `BiFunction<String,String,Integer>` / `Comparator<String>`.
- Which overload / constructor gets picked is decided by the **target type**, same as lambdas.
- `Comparator.comparing(Order::amountPaise)` — `comparing` takes a key-extractor `Function`; chain `.reversed()`, `.thenComparing(...)`. `comparingLong` avoids boxing.

```java
List<String> names = new ArrayList<>(List.of("zoya", "arjun", "meera"));
names.sort(String::compareTo);          // → [arjun, meera, zoya]

orders.stream().sorted(Comparator.comparing(Order::amountPaise)).map(Order::id).toList()
// → [A4, A1, A2, A3]   smallest first
orders.stream().sorted(Comparator.comparingLong(Order::amountPaise).reversed()).map(Order::id).toList()
// → [A3, A2, A1, A4]   biggest first
```

### Bound receiver is evaluated ONCE, when the reference is created (≠ lambda)
- The object before `::` is captured **at creation**. Reassigning the variable afterwards compiles (no effectively-final rule for the receiver) and the reference keeps using the **old** object.
- A `null` receiver throws **at creation** (`Objects.requireNonNull` inside), while a lambda only throws when it actually runs.

```java
String p = "X-";
Function<String, String> a = p::concat;   // receiver "X-" captured now
p = "Y-";                                 // compiles! no effectively-final rule for the receiver
a.apply("2");                             // → X-2   still the old object

String none = null;
Supplier<String> g = () -> none.concat("x");  // fine: nothing evaluated until g.get()
Function<String, String> f = none::concat;    // → NullPointerException right HERE, at creation
```
- Same trap with collections — a silent bug:

```java
List<String> list = new ArrayList<>();
Consumer<String> adder = list::add;       // bound to THIS list object
list = new ArrayList<>();                 // variable now points to a new list
adder.accept("a");                        // goes into the OLD list
list                                      // → []   the new one stays empty
```

### When to use which
- Use a method reference when it's *just* forwarding to a method: `System.out::println`, `Order::id`.
- Keep the lambda when there's any extra logic (`o -> o.amountPaise() / 100`), or when the reference would be less readable than the lambda.
- Wrong class → `invalid method reference ... cannot find symbol`.

```java
Function<String, Integer> p = String::parseInt;
// ❌ error: invalid method reference
//      cannot find symbol                       ← parseInt lives on Integer
Function<String, Integer> p = Integer::parseInt;  // ✅

.map(Order::id)                        // ✅ pure forwarding → method ref
.map(o -> o.amountPaise() / 100)       // ✅ extra logic → lambda
```

---

## 4.3 Streams: pipelines, laziness, `map`/`filter`/`reduce`/`flatMap`

### Shape of a pipeline
- **Source** → zero or more **intermediate ops** → one **terminal op**.
- A **stream** is not a data structure. It holds no data of its own, and it **never modifies the source**.
- **Intermediate ops** (`filter`, `map`, `flatMap`, `sorted`, `distinct`, `limit`, `peek`) only build the pipeline.
- **Terminal ops** (`toList`, `count`, `sum`, `reduce`, `forEach`, `findFirst`, `anyMatch`, `collect`) trigger execution.

```java
long total = orders.stream()                      // source (collection, array, Stream.of, IntStream.range…)
        .filter(o -> o.status().equals("PAID"))   // intermediate — lazy, returns a new Stream
        .mapToLong(Order::amountPaise)            // intermediate
        .sum();                                   // terminal — runs the whole pipeline
// total → 334800   (49900 + 275000 + 9900)
orders.size()                                     // → 4   source untouched
```

### Laziness
- No terminal op → **nothing runs at all** (a `peek`/`map` with side effects silently does nothing).
- Elements flow **one at a time through the whole pipeline** (A1 filter → A1 map → …), not stage by stage like JS array methods.
- **Short-circuiting** terminals (`findFirst`, `anyMatch`, `limit`) stop as soon as the answer is known — later elements are never touched.
- JS comparison: `arr.filter().map()` is eager and builds a full intermediate array per step. Java streams behave like a lazy iterator.

```java
Stream.of("a", "b").peek(s -> System.out.println("never printed " + s));
// → (nothing — no terminal op)
```
```java
Stream.of("a", "b")
        .filter(s -> { System.out.println("filter " + s); return true; })
        .map(s -> { System.out.println("map " + s); return s.toUpperCase(); })
        .toList();
// → filter a
// → map a        ← "a" goes all the way through first
// → filter b
// → map b
// result → [A, B]
```
```java
Stream.of("apple", "kiwi", "banana", "fig")
        .peek(s -> System.out.println("check " + s))
        .filter(s -> s.length() > 5)
        .findFirst();
// → check apple
// → check kiwi
// → check banana
// result → Optional[banana]     "fig" is never checked
```

### Single-use
- A stream can be consumed once. A second terminal op → `IllegalStateException` (run time). Need it twice → call `.stream()` twice (or collect to a list first).

```java
Stream<Order> once = orders.stream();
once.count();
once.count();
// → java.lang.IllegalStateException: stream has already been operated upon or closed

orders.stream().count();     // ✅ a fresh stream each time
orders.stream().count();
```

### Core ops
| Op | Shape | Example |
|---|---|---|
| `filter(Predicate)` | keep some | `.filter(o -> o.amountPaise() > 0)` |
| `map(Function)` | 1 → 1 | `.map(Order::id)` |
| `flatMap(Function<T, Stream<R>>)` | 1 → 0..n, flattened | `.flatMap(o -> o.items().stream())` |
| `reduce(identity, BinaryOperator)` | many → 1 | `.reduce(0, Integer::sum)` |
| `mapToLong`/`mapToInt` + `sum`/`average`/`max` | primitive stream, no boxing | `.mapToLong(Order::amountPaise).sum()` |

- `map(Order::items)` gives a `Stream<List<String>>` (lists as elements). Wanted the items → `flatMap`.

```java
orders.stream().map(Order::items).toList()
// → [[pen, book], [laptop], [book, bag], [pen]]      ❌ a list of lists
orders.stream().flatMap(o -> o.items().stream()).toList()
// → [pen, book, laptop, book, bag, pen]               ✅ flattened
```

- `reduce` identity must be neutral for the op (`0` for sum, `1` for product). A wrong identity is a silent bug.

```java
Stream.of(1, 2, 3).reduce(0, Integer::sum)            // → 6    ✅
Stream.of(1, 2, 3).reduce(1, Integer::sum)            // → 7    ❌ silently off by one
Stream.of(2, 3, 4).reduce(1, (x, y) -> x * y)         // → 24   ✅
Stream.of(2, 3, 4).reduce(0, (x, y) -> x * y)         // → 0    ❌
```

- `.toList()` (Java 16+) returns an **unmodifiable** list.
- A `Stream<Long>` has no `sum()` — map to a primitive stream first.

```java
List<String> ids = orders.stream().map(Order::id).toList();
ids.add("A9");           // → UnsupportedOperationException

List<Long> amounts = ...;
amounts.stream().sum();  // ❌ error: cannot find symbol   symbol: method sum()
amounts.stream().mapToLong(Long::longValue).sum();   // ✅
```

### Rule: no side effects in the pipeline
- Don't `add` to an outside list from `peek`/`map`/`forEach`. Build the result *with* the stream (`.map(...).toList()`, `sum`, collectors in 4.4).
- Side effects + laziness = code that silently doesn't run, and breaks under `parallel()`.

```java
List<String> paidIds = new ArrayList<>();
orders.stream().filter(isPaid).peek(o -> paidIds.add(o.id()));   // ❌ no terminal op
paidIds                                                          // → []   silently empty

List<String> paidIds = orders.stream().filter(isPaid).map(Order::id).toList();   // ✅
paidIds                                                                          // → [A1, A3, A4]
```

---

## Stream cheat sheet — most-used operations (with use cases)

All examples run against the `orders` data at the top of this file (outputs verified on JDK 25, 2026-11-02):
```
A1 meera  49900 PAID      [pen, book]
A2 zoya  150000 CANCELLED [laptop]
A3 meera 275000 PAID      [book, bag]
A4 arjun   9900 PAID      [pen]
```

### Sources — where a stream comes from
| Call | Use case |
|---|---|
| `list.stream()` / `set.stream()` | The 95% case: process a collection. |
| `map.entrySet().stream()` | Process a map's key/value pairs (e.g. rank customers by count). |
| `Stream.of(a, b, c)` | Few fixed values, quick tests. |
| `Arrays.stream(arr)` | Arrays (`int[]` gives an `IntStream`). `Arrays.stream(new int[]{3, 4}).sum()` → `7` |
| `IntStream.range(0, n)` / `rangeClosed(1, n)` | Index-based loops without `for (int i…)`. `rangeClosed(1, 3).boxed().toList()` → `[1, 2, 3]` |

### Intermediate — lazy, return a new stream
| Op | What it does | Typical backend use case | Example → result |
|---|---|---|---|
| `filter(Predicate)` | keep only matching elements | only PAID orders, only active users, drop blank lines | `.filter(o -> o.status().equals("PAID")).count()` → `3` |
| `map(Function)` | transform each element 1 → 1 | entity → DTO, order → id, trim/normalise strings | `.map(Order::id)` → `A1, A2, …` |
| `mapToInt` / `mapToLong` / `mapToDouble` | map to a primitive stream (no boxing) | anything you'll `sum`/`average`/`max` next | `.mapToLong(Order::amountPaise).sum()` → `484800` |
| `flatMap(Function<T, Stream<R>>)` | 1 → many, flattened | all line items across orders, all roles across users, all words across lines | `.flatMap(o -> o.items().stream()).distinct()` → `[pen, book, laptop, bag]` |
| `distinct()` | remove duplicates (uses `equals`/`hashCode`) | unique customers, unique tags | `.map(Order::customer).distinct()` → `[meera, zoya, arjun]` |
| `sorted()` | natural order (`Comparable`) | alphabetical names | `.map(Order::customer).distinct().sorted()` → `[arjun, meera, zoya]` |
| `sorted(Comparator)` | custom order | biggest orders first, newest first | `.sorted(Comparator.comparingLong(Order::amountPaise).reversed())` |
| `limit(n)` | first n only (short-circuits) | top-N report, preview of results | `…reversed()).limit(2).map(Order::id)` → `[A3, A2]` |
| `skip(n)` | drop first n | offset-style pagination, skip a CSV header | `.skip(2).map(Order::id)` → `[A3, A4]` |
| `takeWhile(Predicate)` | take while true, stop at first false | read a sorted log until a cutoff time | `Stream.of(5, 8, 12, 3, 20).takeWhile(n -> n < 10)` → `[5, 8]` |
| `dropWhile(Predicate)` | drop while true, keep the rest | skip leading comment lines | same data `.dropWhile(n -> n < 10)` → `[12, 3, 20]` |
| `boxed()` | `IntStream` → `Stream<Integer>` | when you need `toList()` / collectors on a primitive stream | see `rangeClosed` above |
| `peek(Consumer)` | look at elements as they pass | **debugging only** — never for real side effects (may not run) | `.peek(o -> System.out.println(o))` |

### Terminal — run the pipeline, produce a result
| Op | Returns | Typical use case | Example → result |
|---|---|---|---|
| `toList()` | unmodifiable `List` | the default way to get a list back | `.map(Order::id).toList()` |
| `count()` | `long` | how many match | `.filter(isPaid).count()` → `3` |
| `sum()` / `average()` / `max()` / `min()` (primitive streams) | number / `OptionalDouble` / `OptionalLong` | totals, averages, peaks | `.average()` → `OptionalDouble[121200.0]` (empty stream has no average → Optional) |
| `max(Comparator)` / `min(Comparator)` | `Optional<T>` | the biggest *object*, not just the number | `.max(Comparator.comparingLong(Order::amountPaise)).map(Order::id)` → `Optional[A3]` |
| `findFirst()` | `Optional<T>` | first match, e.g. first failed payment (short-circuits) | `.filter(o -> o.amountPaise() > 100000).findFirst().map(Order::id).orElse("none")` → `A2` |
| `anyMatch(Predicate)` | `boolean` | "is there any cancelled order?" — validation | `.anyMatch(o -> o.status().equals("CANCELLED"))` → `true` |
| `allMatch(Predicate)` | `boolean` | "are all amounts positive?" — invariants | `.allMatch(o -> o.amountPaise() > 0)` → `true` |
| `noneMatch(Predicate)` | `boolean` | "no blank customer names?" | `.noneMatch(o -> o.customer().isBlank())` → `true` |
| `reduce(identity, BinaryOperator)` | `T` | custom fold when there's no ready-made op | `.map(Order::amountPaise).reduce(0L, Long::sum)` → `484800` |
| `forEach(Consumer)` | `void` | final side effect: print, send, log | `.forEach(System.out::println)` |
| `toArray(String[]::new)` | array | APIs that still need arrays | `.map(Order::id).toArray(String[]::new)` |
| `collect(Collector)` | anything | grouping, maps, joining — **4.4** | `.collect(Collectors.joining(", ", "[", "]"))` → `[A1, A2, A3, A4]`; `groupingBy(Order::customer, counting())` → `{meera=2, zoya=1, arjun=1}` |

### Picking the right one — quick rules
- Want **some** elements → `filter`. Want **changed** elements → `map`. Want **inner** elements of a collection field → `flatMap`.
- Going to add numbers → `mapToLong`/`mapToInt` first, then `sum`/`average`. `Stream<Long>` has no `sum()`.
- Want a yes/no → `anyMatch`/`allMatch`/`noneMatch`, not `filter(...).count() > 0` (the match ops stop early).
- Want the biggest *object* → `max(Comparator)`; want just the biggest *number* → `mapToLong(...).max()`.
- Anything that may find nothing (`findFirst`, `max`, `min`, `average`) returns an **`Optional`** — handled properly in 4.5.
- Want a `Map` back → `collect(Collectors.groupingBy/toMap/…)` — 4.4.
- `distinct()` only works as expected if the element type has proper `equals`/`hashCode` (Phase 2.3). Records get them automatically.

---

## 4.4 Collectors: `groupingBy`, `partitioningBy`, `toMap`, downstream collectors

> ⚠️ **4.4 exercises are still pending.** The examples below use the same mechanisms as the `OrderSummary` debug exercise — do Ex1 and Ex2 first, then read this section.

- `stream.collect(Collector)` — a **collector** is a recipe for building a result container (map, list, string) from the elements. `Collectors` holds the ready-made ones.
- Replaces the Phase 3 hand-written `computeIfAbsent` / `merge` loops. (Project 1 still requires writing those by hand once — know both.)
- `import static java.util.stream.Collectors.*;` lets you write `groupingBy(...)` without the `Collectors.` prefix (used below).

```java
// Phase 3 way
Map<String, List<String>> byHand = new TreeMap<>();
for (Order o : orders) {
    byHand.computeIfAbsent(o.customer(), k -> new ArrayList<>()).add(o.id());
}

// Phase 4 way — same result
Map<String, List<String>> byStream = orders.stream()
        .collect(groupingBy(Order::customer, TreeMap::new, mapping(Order::id, toList())));
// both → {arjun=[A4], meera=[A1, A3], zoya=[A2]}
```

### `groupingBy` — many groups, `Map<K, …>`
- 1-arg form = `List` of the whole elements per key. 2nd arg = **downstream collector**: what to do *inside* each group.
- Default map is a **`HashMap` → no key order**. Need sorted output → pass `TreeMap::new` as the middle argument (3-arg form).
- Groups only exist for keys that actually appeared — no empty groups.

```java
groupingBy(Order::customer)                                   // Map<String, List<Order>>
groupingBy(Order::customer, counting())                       // Map<String, Long>   ← Long, not Integer!
groupingBy(Order::status, summingLong(Order::amountPaise))    // Map<String, Long>
groupingBy(Order::customer, mapping(Order::id, toList()))     // Map<String, List<String>>
groupingBy(Order::customer, TreeMap::new, counting())         // sorted keys
```
```java
orders.stream().collect(groupingBy(Order::customer)).keySet()
// → [meera, zoya, arjun]          HashMap — no promised order

orders.stream().collect(groupingBy(Order::customer, TreeMap::new, counting()))
// → {arjun=1, meera=2, zoya=1}

orders.stream().collect(groupingBy(Order::status, TreeMap::new, summingLong(Order::amountPaise)))
// → {CANCELLED=150000, PAID=334800}
```

### Downstream collectors (used inside `groupingBy` / `partitioningBy`)
| Collector | Per group gives | Note |
|---|---|---|
| `counting()` | `Long` | assigning to `Map<K, Integer>` → compile error |
| `summingLong(f)` / `summingInt(f)` | sum | |
| `averagingLong(f)` | `Double` | |
| `mapping(f, toList())` | the mapped values | "ids per customer" instead of whole orders |
| `toSet()` | unique values | |
| `maxBy(Comparator)` / `minBy` | `Optional<T>` | a group is never empty here, but the type is still `Optional` |

```java
groupingBy(Order::customer, TreeMap::new, averagingLong(Order::amountPaise))
// → {arjun=9900.0, meera=162450.0, zoya=150000.0}

groupingBy(Order::customer, TreeMap::new, mapping(Order::status, toSet()))
// → {arjun=[PAID], meera=[PAID], zoya=[CANCELLED]}

groupingBy(Order::customer, TreeMap::new, maxBy(Comparator.comparingLong(Order::amountPaise)))
        .get("meera").map(Order::id)
// → Optional[A3]     meera's biggest order
```
```java
Map<String, Integer> m = xs.stream().collect(groupingBy(s -> s, counting()));
// ❌ error: incompatible types: inference variable D has incompatible equality constraints Integer,Long
Map<String, Long> m = ...;     // ✅ counting() always gives Long
```

### `partitioningBy` — exactly two groups
- **Always has both `false` and `true` keys**, even if one list is empty. `groupingBy(o -> bool)` only has the keys that occurred.

```java
partitioningBy(o -> o.amountPaise() >= 100000)               // Map<Boolean, List<Order>>
partitioningBy(pred, mapping(Order::id, toList()))           // with downstream
```
```java
orders.stream().collect(partitioningBy(o -> o.amountPaise() >= 100000, mapping(Order::id, toList())))
// → {false=[A1, A4], true=[A2, A3]}

orders.stream().collect(partitioningBy(o -> o.amountPaise() > 1_000_000, mapping(Order::id, toList())))
// → {false=[A1, A2, A3, A4], true=[]}       ← empty true group still present
orders.stream().collect(groupingBy(o -> o.amountPaise() > 1_000_000, mapping(Order::id, toList())))
// → {false=[A1, A2, A3, A4]}                ← no true key at all
```

### `toMap` — one key, one value
- Keys must be unique. Duplicate key without a merge function → **run time** `IllegalStateException`. Not caught by javac. Classic production bug: works in testing with unique data, crashes on real data.
- 3rd argument = **merge function** for duplicate keys. 4th = map type.
- A `null` value → `NullPointerException` (unlike `HashMap.put`).
- `toMap` vs `groupingBy`: unique key → `toMap`; many elements per key → `groupingBy` (or `toMap` with a merge fn when you're combining numbers).

```java
toMap(Order::id, Order::amountPaise)                         // keys must be unique!
toMap(Order::customer, Order::amountPaise, Long::sum)        // 3rd arg = merge function for duplicate keys
toMap(k, v, Long::sum, TreeMap::new)                         // + map type
```
```java
orders.stream().collect(toMap(Order::customer, Order::amountPaise));
// → java.lang.IllegalStateException: Duplicate key meera (attempted merging values 49900 and 275000)

orders.stream().collect(toMap(Order::customer, Order::amountPaise, Long::sum, TreeMap::new))
// → {arjun=9900, meera=324900, zoya=150000}     meera = 49900 + 275000

Stream.of("a").collect(toMap(s -> s, s -> (String) null));
// → NullPointerException
```

### Other
- `joining(", ")`, `joining("|", "<", ">")`.
- `toList()` on the stream (16+) is shorter than `collect(Collectors.toList())`; the stream method's list is unmodifiable.
- Generic inference errors (`inference variable D has incompatible equality constraints Integer,Long`) look scary — read the end: it lists the two types that disagree (`Integer` vs `Long`).
- Passing `collect(groupingBy(..., TreeMap::new, ...))` straight into `System.out.println(...)` → `inference variable R has incompatible bounds` (javac can't pick between `println(String)` and `println(Object)` while inferring). Fix: assign to a typed variable first — `Map<String, Long> m = ...collect(...); System.out.println(m);`

```java
orders.stream().map(Order::id).collect(joining(", "))               // → A1, A2, A3, A4
Stream.of("apple", "avocado", "banana").collect(joining("|", "<", ">"))   // → <apple|avocado|banana>
```

---

## 4.5 `Optional`: correct and incorrect usage

### What it is
- `Optional<T>` = a box that holds **either one value or nothing**. As a return type it tells the caller "there may be no result", and the compiler won't let them use the value without opening the box.
- TS comparison: `Order | undefined` with strict null checks. Java has no such check on plain references: a method returning `Order` may return `null` and javac stays silent.

```java
static Optional<Order> findOrder(String id) {
    return orders.stream().filter(o -> o.id().equals(id)).findFirst();
}
findOrder("A1").map(Order::customer)   // → Optional[meera]
findOrder("Z9")                        // → Optional.empty
```

### Creating one
```java
Optional.of("pen")            // → Optional[pen]       value must not be null
Optional.ofNullable(null)     // → Optional.empty      value may be null
Optional.empty()              // → Optional.empty
Optional.of(nullVariable)     // ❌ NullPointerException, right here
```

### Opening the box
| Call | When empty | Use it when |
|---|---|---|
| `orElse(value)` | returns `value` | the default is a ready constant (`"unknown"`, `0L`) |
| `orElseGet(Supplier)` | runs the lambda | the default costs something or has a side effect (DB call, `new`, counter) |
| `orElseThrow(Supplier)` | throws your exception | missing is an error here (later: 404) |
| `ifPresent(Consumer)` / `ifPresentOrElse` | skips / runs the second lambda | you only want to *do* something |
| `get()` | `NoSuchElementException: No value present` | avoid: same crash risk as `null` |

### `orElse` evaluates its argument ALWAYS
- It is an ordinary method call, so Java computes the argument before calling it, even when the box is full. `orElseGet` receives a lambda, which runs only if needed.

```java
findCustomer("C1").orElse(createGuest())             // ❌ C1 exists, a guest is created anyway
findCustomer("C1").orElseGet(() -> createGuest())    // ✅ createGuest() never runs
```

### `map`, `filter`, `flatMap` on an `Optional`
- They work like the stream versions, on 0 or 1 element. Empty stays empty, so no `if` is needed.
- `map` when the function returns a plain value; **`flatMap` when the function itself returns an `Optional`** (otherwise you get a box inside a box).

```java
findOrder("Z9").map(Order::amountPaise).orElse(0L)               // → 0

findCustomer(id).map(Customer::findEmail)                        // Optional<Optional<String>>
findCustomer(id).map(Customer::findEmail).orElse("no email")
// ❌ error: incompatible types: String cannot be converted to Optional<String>
findCustomer(id).flatMap(Customer::findEmail).orElse("no email") // ✅ String
```

### Where (not) to use it
- ✅ **Return type** of a method that may find nothing.
- ❌ Fields and method parameters: adds a wrapper, and the `Optional` itself could still be `null`. Use a nullable field with an `Optional`-returning method, or an overload.
- ❌ `Optional<List<T>>`: return an empty list instead.
- ❌ Returning `null` from a method whose type is `Optional`.
- ❌ `if (o.isPresent()) { o.get() }`: this is a null check with extra steps. Use `map`/`orElse`/`ifPresent`.

---

## 4.6 Records

### What it is
- A record = a class whose only job is to **carry data that does not change**. You list the fields (called *components*) once; javac writes the rest: `private final` fields, a constructor, accessors, `equals`, `hashCode`, `toString`.
- TS comparison: `type Money = Readonly<{ currency: string; paise: number }>`, but a real class at run time, and compared **by value**: JS `===` on two equal objects is `false`, record `equals` is `true`.

```java
record Money(String currency, long paise) {}

Money a = new Money("INR", 500);
Money b = new Money("INR", 500);
a                  // → Money[currency=INR, paise=500]
a.paise()          // → 500       accessor has the field's name
a.getPaise()       // ❌ cannot find symbol
a.equals(b)        // → true      compares all components
a == b             // → false     still two objects
a.paise = 900;     // ❌ cannot assign a value to final variable paise
```
- `equals` uses each component's own `equals`: a `BigDecimal` component makes `2.0` and `2.00` different; arrays compare by reference.

### Compact constructor: validate and normalize
- No parameter list. It runs **before** the fields are assigned; after the block Java does `this.x = x` for every component. So you change the *parameter*, never `this.x`.

```java
record Product(String name, long pricePaise) {
    Product {
        if (pricePaise < 0) throw new IllegalArgumentException("price must not be negative: " + pricePaise);
        name = name.trim();          // ✅ parameter
        // this.name = name.trim();  // ❌ cannot assign a value to final variable name
    }
}
new Product("  pen ", 1000)   // → Product[name=pen, pricePaise=1000]
new Product("pen", -1)        // → IllegalArgumentException
```

### Methods, and "changing" a record
- Records can have instance methods, `static` methods and implement interfaces. They cannot have extra instance fields, cannot extend a class, and are `final`.
- No setters. A `withX` method returns a **new** record, like `BigDecimal.add`. JS: `{ ...pen, pricePaise: 800 }`.

```java
Product withPrice(long newPrice) { return new Product(name, newPrice); }

pen.withPrice(800);         // ❌ result thrown away, pen still costs 1000
pen = pen.withPrice(800);   // ✅
```

### Immutability is shallow
- `final` locks the reference, not the object behind it. A `List` component can still be changed from outside, unless you copy it.

```java
record LeakyCart(String id, List<String> items) {}
record SafeCart(String id, List<String> items) { SafeCart { items = List.copyOf(items); } }

items.add("book");     // the caller's list, after both carts were created
leaky                  // → LeakyCart[id=C1, items=[pen, book]]   ❌
safe                   // → SafeCart[id=C1, items=[pen]]          ✅
```

### When (not) to use it
- ✅ Request/response DTOs, report rows (`CategoryStat`), map keys, returning several values from a method.
- ❌ Objects that change over time, or whose identity is an `id` (two expenses with equal data are still two expenses).
- ❌ JPA entities (Phase 14): JPA needs a no-arg constructor and mutable fields.

---

## 4.7 Sealed types & pattern matching

### Sealed interface: a closed list of implementers
- `sealed ... permits A, B, C` means **only these types may implement it**. A normal interface can be implemented by anyone, so the compiler never knows the full list.
- Every permitted type must be `final`, `sealed` or `non-sealed`. Records are already `final`, so sealed + records fit together.
- TS comparison: a discriminated union, `type Payment = Card | Upi | Cash`. In Java the class itself is the tag; no `kind: "card"` field needed.

```java
sealed interface Payment permits Card, Upi, Cash {}
record Card(String last4, long paise) implements Payment {}
record Upi(String vpa, long paise) implements Payment {}
record Cash(long paise) implements Payment {}

record Cheque(long paise) implements Payment {}
// ❌ class is not allowed to extend sealed class: Payment (as it is not listed in its 'permits' clause)
```

### Switch on the type, without `default`
- `case Card c` = "is it a `Card`? then call it `c`". Check and cast in one step.
- Because the list is closed, the compiler can check that every type is handled. **Leave `default` out**, so a new type breaks the build at every switch that must handle it.

```java
static int refundDays(Payment p) {
    return switch (p) {
        case Card _ -> 5;
        case Upi _ -> 1;
        case Cash _ -> 0;
    };
}
// Cash case missing → error: the switch expression does not cover all possible input values
// default -> 1      → ❌ compiles, Cash silently gets 1 day
```

### Record patterns, `when`, `_`
- Record pattern: takes the components out directly, like JS destructuring (`const { last4 } = card`), but by **position**, not by name.
- `when` adds a condition (a *guard*). `_` marks a part you don't need (Java 22+).
- Cases are tried top to bottom: the **specific case goes first**.

```java
return switch (p) {
    case Card(_, long paise) when paise > 100_000 -> paise * 3 / 100;   // ✅ specific first
    case Card(_, long paise) -> paise * 2 / 100;
    case Upi _ -> 0;
    case Cash _ -> 0;
};
// the two Card lines swapped → error: this case label is dominated by a preceding case label
```
- A guarded case never counts as full coverage: you still need the plain `case Card`.

### `instanceof` patterns
```java
if (o instanceof String s && s.length() > 3) { s.toUpperCase(); }   // ✅ s exists after the check passed
if (o instanceof String s || s.length() > 3) { }                    // ❌ with || the check may have failed, s doesn't exist
if (o instanceof Card(String last4, _)) { }                         // record pattern works here too
```

### `null`
- `switch` on `null` throws `NullPointerException`, unless there is a `case null`. `null instanceof X` is simply `false`.

### Sealed vs enum vs normal interface
| Use | When |
|---|---|
| enum | fixed set of **constants**, all with the same shape (`NEW`, `PAID`) |
| sealed + records | fixed set of **types**, each with different data (card has `last4`, UPI has `vpa`) |
| normal interface + overriding | others should be able to add new types (plugins, test fakes) |

- Sealed + switch: easy to add a new *operation* (one new method). Interface + overriding: easy to add a new *type* (one new class).

---

## 4.8 Switch expressions, text blocks, other modern features

### Switch statement vs switch expression
- Both can use arrows. A **statement** *does* something; a missing enum/int/String case is silently skipped. An **expression** *produces a value*, so every case must be covered.
- Prefer the expression when all you want is a value. Basics (arrows, multiple labels, `case null`): see `phaseNote1.md` "switch".

```java
String step = "?";
switch (status) {                       // ❌ statement: SHIPPED forgotten, compiles, step stays "?"
    case NEW -> step = "pack it";
    case PACKED -> step = "ship it";
}

String step = switch (status) {         // ✅ expression: a forgotten case is a compile error
    case NEW -> "pack it";
    case PACKED -> "ship it";
    case SHIPPED -> "track it";
};
```

### `yield`: the value of a `{ }` block
- `yield` gives the value to the switch; `return` would leave the whole method, so it is not allowed inside a switch expression. An arm may also `throw`.

```java
case "plus", "vip" -> { int normal = 7; yield normal - 5; }    // ✅
case "plus", "vip" -> { int normal = 7; return normal - 5; }   // ❌ attempt to return out of a switch expression
default -> throw new IllegalArgumentException("unknown plan: " + plan);
```

### Text blocks
- `"""`, then a **new line**, then the text. JS template literals without `${}`: use `.formatted(...)`.
- The common indentation is removed. The line **furthest to the left wins, and the closing `"""` counts too**.
- Closing `"""` on its own line → the text ends with `\n`. On the last text line → it doesn't.
- `\` at the end of a line = don't break the line here.

```java
String json = """
        {
          "id": "%s"
        }
        """.formatted("A1");     // → {⏎  "id": "A1"⏎}⏎     quotes need no escaping

String mail = """
        Hi %s,
    """;                         // ❌ closing """ 4 further left → every line starts with 4 spaces

String sql = """
        SELECT id \
        FROM orders""";          // → SELECT id FROM orders
```
- ❌ Never put user input into SQL with `.formatted`: SQL injection. Use `?` parameters (Phase 14).

### First, last, reversed (Java 21)
```java
List<String> ids = List.of("A1", "A2", "A3");
ids.getFirst()   // → A1       was ids.get(0)
ids.getLast()    // → A3       was ids.get(ids.size() - 1)
ids.reversed()   // → [A3, A2, A1]    a reversed VIEW; ids itself is unchanged (JS reverse() changes the array)
new ArrayList<String>().getFirst()   // → NoSuchElementException
```
- Also on `LinkedHashMap` (`firstEntry()`, `lastEntry()`, `reversed()`) and `LinkedHashSet`. Not on `HashMap`/`HashSet`: they have no order.

### Good to recognise
- `Gatherers` (Java 24): custom middle steps for streams, e.g. batches: `Stream.of(1,2,3,4,5).gather(Gatherers.windowFixed(2)).toList()` → `[[1, 2], [3, 4], [5]]`.
- `import module java.base;` (Java 25): imports all common JDK packages in one line. Fine for small scripts.

---

## Project 1 (Ledger CLI) — M1 learnings (2026-11-10 → 11)

### Layers: who does what
- `Main` only wires objects; `Cli` = controller (reads input, parses, prints); `Ledger` = service (owns data, never prints); `Expense`/`Category` = model.
- **Dependency injection by hand**: `Cli` receives its `Ledger` via the constructor instead of `new`-ing it. Spring automates exactly this later.

```java
Ledger ledger = new Ledger();
Cli cli = new Cli(ledger);   // Cli doesn't decide which Ledger it gets
cli.run();
```

### Money = `BigDecimal`, never `double`
- `double` is binary floating point → can't store 0.1 exactly. `BigDecimal` stores exact decimal digits + a *scale* (digits after the point).
- Immutable: every operation returns a NEW value.

```java
0.1 + 0.2                                             // → 0.30000000000000004
new BigDecimal("0.1").add(new BigDecimal("0.2"))      // → 0.3
new BigDecimal("249.5").setScale(2)                   // → 249.50
new BigDecimal("99.999").stripTrailingZeros().scale() // → 3  (too many decimals)
new BigDecimal("-40").signum()                        // → -1
total.add(x);            // ❌ result thrown away, total unchanged
total = total.add(x);    // ✅
new BigDecimal("2.0").equals(new BigDecimal("2.00"))  // → false (scale differs)
new BigDecimal("2.0").compareTo(new BigDecimal("2.00")) // → 0
```

### `catch` matches the type AND all its subclasses
```
RuntimeException
├── IllegalArgumentException
│   └── NumberFormatException      ← caught by catch (IllegalArgumentException e)
└── DateTimeException
    └── DateTimeParseException     ← NOT caught by it (different branch)
```
- Catch only what you have a real answer for (bad user input). `catch (RuntimeException e)` also swallows your own bugs (NPE, index errors) and hides them.

### Exception translation
- Low-level helper catches the technical exception and rethrows one with a user-facing message; ONE catch at the top prints it.

```java
private LocalDate parseDate(String text) {
    LocalDate date;                       // declared outside try → visible after it
    try {
        date = LocalDate.parse(text);
    } catch (DateTimeParseException e) {
        throw new IllegalArgumentException("invalid date '" + text + "' (expected yyyy-mm-dd)");
    }
    return date;
}
// caller:
try { LocalDate d = parseDate(parts[0]); /* ... */ }
catch (IllegalArgumentException e) { IO.println("Error: " + e.getMessage()); }
// add 2026-13-01 ... → Error: invalid date '2026-13-01' (expected yyyy-mm-dd)
```

### Identity vs display order
- `equals`/`hashCode`/`compareTo` all on `id` → consistent; two ₹40 chai expenses on different days stay two expenses.
- Display orders (by date, by amount…) are separate `Comparator` constants — there can be many; natural order is only one and must agree with `equals`.

```java
Set<Expense> set = new HashSet<>(List.of(chaiMon, chaiTue)); // equals on date+amount+cat+desc?
set.size()   // → 1  ❌ one real expense silently disappears
// equals on id → 2 ✅
private static final Comparator<Expense> BY_DATE_THEN_ID =
        Comparator.comparing(Expense::getDate).thenComparingLong(Expense::getId);
```

### `Map.remove` answers "was it there?" in one O(1) lookup
```java
return expenseMap.remove(id) != null;     // ✅ one lookup
if (map.containsKey(id)) { map.remove(id); return true; } // ❌ two lookups, same result
```

### Reading `diff` output
- `12,13c12,13` → lines 12–13 of yours must **c**hange to match lines 12–13 of expected. `<` = yours, `>` = expected. Empty diff = exact match.

---

## Project 1 (Ledger CLI) — M2 learnings (2026-11-11 → 12)

### `TreeMap` = sorted keys, `HashMap` = hash order (never rely on it)
- `TreeMap` is a self-balancing BST (red-black tree): smaller key left, bigger right, O(log n) `get`/`put`. "Smaller" = the key's `compareTo` (or a `Comparator` you pass). Iterating = in-order traversal → sorted.
- `HashMap` order is decided by hash buckets — not random, but unpredictable and can change. Same data gave `09, 11, 10` on one run and `10, 11, 09` on another.

```java
Map<YearMonth, BigDecimal> totals = new TreeMap<>();
totals.merge(YearMonth.from(date), amount, BigDecimal::add);   // first time: put; next: old.add(amount)
// keys → 2026-09, 2026-10, 2026-11  (chronological, because YearMonth is Comparable)
```

### Grouping and counting with plain `Map` methods
```java
groups.computeIfAbsent(e.getCategory(), k -> new ArrayList<>()).add(e);  // JS: (groups[c] ??= []).push(e)
spent.put(c, spent.getOrDefault(c, BigDecimal.ZERO).add(amount));        // same result as merge(...)
```

### Enum `compareTo` = declaration order, NOT alphabetical
```java
enum Category { FOOD, RENT, TRAVEL, SHOPPING, BILLS, OTHER }   // ordinal 0..5
Category.RENT.compareTo(Category.BILLS)        // → negative (1 < 4) → RENT sorts first
.thenComparing(CategoryStat::getCategory)      // ❌ RENT before BILLS
.thenComparing(s -> s.getCategory().name())    // ✅ String compareTo → BILLS before RENT
```
| Type | `compareTo` means |
|---|---|
| `String` | alphabetical |
| `LocalDate` / `YearMonth` | time |
| `BigDecimal` | numeric value (ignores scale) |
| enum | declaration position (`ordinal()`) |

### `Map.copyOf` vs `final`
- `final` locks the variable (can't point it at another map). The map's contents are still mutable.
- `Map.copyOf(...)` returns an immutable map → any `put` throws. Safe to return the same reference to callers — no defensive copy needed. A mutable internal map (e.g. `HashMap expenseMap`) must be copied before handing out.

```java
private static final Map<Category, BigDecimal> BUDGETS = Map.copyOf(buildBudgets());
budgets.put(Category.OTHER, new BigDecimal("100"));
// → UnsupportedOperationException at ImmutableCollections$AbstractImmutableMap.put
```
- `Map.copyOf` iteration order is unspecified → for output order, loop over `Category.values()` and look up each key.

### Enums can have methods (they are classes)
```java
public enum Category {
    FOOD, RENT, TRAVEL, SHOPPING, BILLS, OTHER;     // ';' required when members follow
    public static String allNames() {
        StringJoiner j = new StringJoiner(", ");
        for (Category c : values()) j.add(c.name());
        return j.toString();                         // → "FOOD, RENT, TRAVEL, SHOPPING, BILLS, OTHER"
    }
}
```

### Build gotcha: two compilers writing `target/classes`
- `java.lang.Error: Unresolved compilation problems` = Eclipse compiler output (Cursor/VS Code Java extension), not javac. It writes `.class` files for broken code; `mvn compile` then thinks they're up to date.
- Fix: `mvn -q clean compile`. Run Java from one tool only.
- `there is no POM in this directory` → wrong folder; `pwd`, then `cd projects/ledger-cli`.

---

## Project 1 (Ledger CLI) — M3 learnings (2026-12-20)

### Refactor = same behaviour, different code
- The empty `diff` proves the output did not change. It does **not** prove the code is clean: an old loop whose result nobody uses still passes the diff. Read the method once more and delete what is no longer used; Git keeps the old version.

### Loop + `merge` → `toMap` with a merge function
```java
// M2: new TreeMap<>() + for loop + totals.merge(YearMonth.from(date), amount, BigDecimal::add)
return expenseMap.values().stream()
        .collect(Collectors.toMap(
                e -> YearMonth.from(e.getDate()),   // key
                Expense::getAmount,                 // value
                BigDecimal::add,                    // same key again → add
                TreeMap::new));                     // which map to build
```
- Forget `BigDecimal::add` → `IllegalStateException: Duplicate key` at run time. Forget `TreeMap::new` → silent bug: months in the wrong order.

### Loop + `computeIfAbsent` → `groupingBy`, then one object per group
```java
return expenseMap.values().stream()
        .collect(Collectors.groupingBy(Expense::getCategory))      // Map<Category, List<Expense>>
        .entrySet().stream()
        .map(entry -> toStat(entry.getKey(), entry.getValue()))
        .sorted(BY_COUNT_DESC_THEN_NAME)
        .toList();

BigDecimal total = expenses.stream().map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
```
- `reduce(start, combine)`: the start value comes first (JS `reduce` takes it last).

### `null` check → `Optional` in the signature
```java
// Ledger
public Optional<BigDecimal> budgetFor(Category category) {
    return Optional.ofNullable(MONTHLY_BUDGETS.get(category));   // OTHER has no budget → Optional.empty
}
// Cli
ledger.budgetFor(category).ifPresent(budget -> printBudgetLine(category, spent, budget));
```

### Record or class? Ask what makes two objects equal
- **Value** (`CategoryStat`, `Money`): equal when all fields are equal → record; its generated `equals` is exactly right.
- **Entity** (`Expense`): has an identity. Edit the description and it is still expense #1 → `equals` on `id` only → class.
- "It never changes" does not decide it: a class with only `private final` fields is read-only too.
```java
var a = new Expense(1, date, new BigDecimal("40"), Category.FOOD, "Chai");
var b = new Expense(1, date, new BigDecimal("40"), Category.FOOD, "Chai + biscuit");
a.equals(b)   // class with equals on id        → true  ✅ same expense
              // record with generated equals   → false ❌ treated as two expenses
```

---

## Mistakes I keep making (check these first)

```java
predicate.apply(x)                       // ❌ Predicate's method is test → predicate.test(x)
Supplier<String> s = x -> "a";           // ❌ Supplier takes no params → () -> "a"
xs.forEach(x -> total += x);             // ❌ captured local mutated → for loop, or mapToLong(...).sum()
// "javac flags base = 20"               // ❌ it flags the LAMBDA's use of base (caret inside the lambda)
String::parseInt                         // ❌ wrong class → Integer::parseInt
Comparator.comparing(...)  // biggest first  // ❌ forgot .reversed()
list = new ArrayList<>();  // after list::add // ❌ bound ref still adds to the OLD list
stream.peek(o -> out.add(o))             // ❌ no terminal op → nothing runs → .map(...).toList()
map(Order::items)  // wanted the items   // ❌ list of lists → flatMap(o -> o.items().stream())
"check apple" vs "Checking apple"        // when predicting: copy literals EXACTLY, keep the brackets
catch (RuntimeException e)               // ❌ too broad, hides bugs → catch the exact exception
"...: '" + amount + "'"                  // ❌ shows the parsed value → show the user's raw text (amountStr)
retyping a given string / format        // ❌ OTHERS vs OTHER, 1 vs 2 spaces → run + diff, don't eyeball
.thenComparing(Stat::getCategory) // "A→Z" // ❌ enum compares by declaration order → s -> s.getCategory().name()
mvn -q compile → "Unresolved compilation"  // ❌ stale ECJ classes → mvn -q clean compile
```
