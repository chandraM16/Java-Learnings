# Checkpoint 4: Modern Java (Lessons 4.1–4.8)

Date issued: 2026-12-19

---

## Rules

- **Part A aur B:** sirf padh ke jawab do, **run mat karo**.
- **Part C:** code theek karo, chalao, output target se milao.
- **Part D:** ek-ek line. Choice + chhoti wajah.
- **Part E:** apne shabdon mein, 2–3 sentence. Notes se copy nahi.
- Part-by-part bhej sakte ho. Jo part nahi doge, uske points 0 hain.
- "idk" likhna theek hai. Andaza lagaya ho to "sure nahi" likh do.

## Scoring (40 points)

| Part | Kya | Points |
|---|---|---|
| A | Predict output | 12 |
| B | javac kaunsi lines reject karega | 8 |
| C | Debug `OrderDesk` (10 bugs) | 10 |
| D | Sahi tool chuno | 6 |
| E | Apne shabdon mein samjhao | 4 |

**Pass:** kam se kam **32/40**, **aur** Part C mein kam se kam **7/10**, **aur** Part E poora.

---

## Part A: Predict (12 points, 1 each)

Har item ka **poora** printed output likho, saari lines, brackets ke saath. Exception aaye to uska naam likho.

```java
record Sale(String id, String city, long paise) {}
record Cart(List<String> items) {}
record Box(List<String> items) { Box { items = List.copyOf(items); } }

sealed interface Msg permits Text, Photo {}
record Text(String body) implements Msg {}
record Photo(int kb) implements Msg {}

static String show(Msg m) {
    return switch (m) {
        case Photo(int kb) when kb > 500 -> "big photo";
        case Photo(int kb) -> "photo " + kb;
        case Text t -> "text " + t.body();
    };
}

static String make() { System.out.println("make ran"); return "made"; }

List<Sale> sales = List.of(
        new Sale("S1", "pune", 500),
        new Sale("S2", "delhi", 1500),
        new Sale("S3", "pune", 2500),
        new Sale("S4", "goa", 1500));
```

```java
// A1 -> [S2, S3, S4]
System.out.println(sales.stream().filter(s -> s.paise() > 1000).map(Sale::id).toList());

// A2 -> built
sales.stream().peek(s -> System.out.println("see " + s.id()));
System.out.println("built");

// A3 -> check S1
      // check S2
      // true
System.out.println(sales.stream().anyMatch(s -> {
    System.out.println("check " + s.id());
    return s.paise() > 1000;
}));

// A4 -> {delhi=1, goa=1, pune=2}
Map<String, Long> perCity = sales.stream().collect(groupingBy(Sale::city, TreeMap::new, counting()));
System.out.println(perCity);

// A5 -> {false=4, true=0}
System.out.println(sales.stream().collect(partitioningBy(s -> s.paise() > 9000, counting())));

// A6 -> error (no merge function)
Map<String, String> byCity = sales.stream().collect(toMap(Sale::city, Sale::id));
System.out.println(byCity);

// A7 -> make run
      // x
System.out.println(Optional.of("x").orElse(make()));

// A8 -> -1
System.out.println(Optional.<String>empty().map(String::length).orElse(-1));

// A9 -> true false
Sale p = new Sale("S9", "goa", 10);
Sale q = new Sale("S9", "goa", 10);
System.out.println(p.equals(q) + " " + (p == q));

// A10 -> [a, b] [a]
List<String> list = new ArrayList<>(List.of("a"));
Cart cart = new Cart(list);
Box box = new Box(list);
list.add("b");
System.out.println(cart.items() + " " + box.items());

// A11 -> photo 500
System.out.println(show(new Photo(500)));

// A12 -> [x
        //  7
        //]
String t = """
        x
          %d
        """.formatted(7);
System.out.print("[" + t + "]");
```

---

## Part B: javac kaunsi lines reject karega? (8 points, 1 each)

**Run mat karo.** Har item ke liye **reject** ya **ok**. Reject ho to kuch shabdon mein wajah bhi (wajah ke bina 0.5). `sales`, `Sale` aur `Msg` Part A wale hi hain.

```java
enum Status { NEW, PAID, SENT }
```

```java
// B1
int min = 100; -> ok
min = 200; -> ok
Predicate<Sale> b1 = s -> s.paise() > min; -> reject

// B2
Supplier<List<String>> b2 = ArrayList::new; -> ok

// B3
Map<String, Integer> b3 = sales.stream().collect(groupingBy(Sale::city, counting())); -> reject

// B4
sales.getFirst().paise = 900; -> reject

// B5
String b5 = Optional.of("a").map(v -> Optional.of(v + "b")).orElse("c"); -> reject

// B6
Msg m = new Text("hi"); -> ok
int b6 = switch (m) { 
    case Text v -> 1;
}; -> Rejct

// B7
Status st = Status.SENT; -> ok
switch (st) {
    case NEW -> System.out.println("new");
    case PAID -> System.out.println("paid");
} -> ok

// B8
Comparator<Sale> b8 = Comparator.comparingLong(Sale::paise).reversed(); -> ok
```

---

## Part C: Debug `OrderDesk` (10 points, 1 per bug)

File: `exercies/phase4/checkpoint4/OrderDesk.java`

Isme **10 bugs** hain: kuch compile nahi hone dete, kuch run time par exception dete hain, kuch chupchaap galat jawab dete hain. Har method ke upar ka comment batata hai ki use **kya karna chahiye**. `main` mat badalna.

```bash
java exercies/phase4/checkpoint4/OrderDesk.java
```

Target output:

```
Order[id=A1, customer=meera, items=[pen, book], payment=Card[last4=4242, paise=50000]]
A1: amount 50000, fee 1000
A2: amount 200000, fee 6000
A3: amount 30000, fee 0
A4: amount 90000, fee 0
totals: {kabir=90000, meera=80000, zoya=200000}
orders: {kabir=1, meera=2, zoya=1}
items: [book, lamp, mug, pen]
top 2: [A2, A4]
customers: kabir, unknown
lookups: A1, A2, T1
tickets created: 1
```

Bhejo: output, aur har bug ke liye ek line: `line N: kya galat tha`.

Dhyan do:

- Sahi output kaafi nahi hai. Ek comment mein output ke alawa bhi ek requirement likhi hai.
- Kuch bugs doosre bug ke peeche chhupe hain, isliye har fix ke baad dobara chalao.
- `comparingLong(o -> ...)` ke baad `.reversed()` lagao to javac `o` ka type bhool jaata hai. Type khud likho: `comparingLong((Order o) -> ...).reversed()`. Ye pehle padhaya nahi tha, isliye yahan bata diya.

---

## Part D: Sahi tool chuno (6 points, 1 each)

Choices: `enum`, `record`, sealed interface + records, normal class, `Optional<T>`, khaali `List`. Har ek **ek hi baar** use hoga. Saath mein ek line ki wajah.

| #                                                                        | Scenario                                                                                                                              |
| ------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------- |
| D1 `enum` Kisi ke paas extra data nahi hai toh enum hai sahi hai         | Ticket ki priority: LOW, MEDIUM, HIGH. Kisi ke paas extra data nahi.                                                                  |
| D2 record, error readonly hota, genrate hone k baad chnage nahi hota hai | API ka error response: `code` aur `message`. Banne ke baad kabhi nahi badalta.                                                        |
| D3 sealed interface + records                                            | Notification: email ka `address`, SMS ka `phone`, push ka `deviceToken`. Naya type aaye to compiler bataye ki kahan handle karna hai. |
| D4 Optional ,NPE exception void hoga, agr user nahi mila toh             | `findUserByEmail(email)`: shayad user mile hi na.                                                                                     |
| D5 empty List                                                            | `ordersOf(customer)`: is customer ka ek bhi order nahi hai. Kya return karoge?                                                        |
| D6 normal class                                                          | User account: email aur password badal sakte hain, pehchaan `id` se hai.                                                              |

---

## Part E: Apne shabdon mein (4 points, 2 each)

**E1.** A2 mein `see ...` print hota hai ya nahi, aur kyun? Phir batao: A3 mein stream ne saare sales check kiye ya nahi, aur iska fayda kya hai?  
Answer :  **See ... print nhai hoga, kyu ki terminal operation nahi likh hai, toh stream execute nhai hogi** 

**E2.** `orElse(x())` aur `orElseGet(() -> x())` mein farak kya hai? Ek aisa example do (apne kaam ka, code zaroori nahi) jahan galat wala use karne se asli nuksaan ho.  
Answer : `orElse(x())` ek normal call hai, jo har baar call hoga, lekin `orElseGet(() -> x())`  tabhi call hota hai jb need ho. let ssume,  agr cache db main findUserByEmail se  user na mile toh apn ko DB check karna hai, `orElseGet(() -> x())`  use kiya toh user na milene pr hi woh DB check karega, lekin `orElse(x())` hamesha check karega 
