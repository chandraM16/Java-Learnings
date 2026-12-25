# Checkpoint 5: Exceptions (Lessons 5.1–5.4 + Project 1 M4)

Date issued: 2026-12-25

---

## Rules

- **Part A aur B:** sirf padh ke jawab do, **run mat karo**.
- **Part C:** code theek karo, chalao, output target se milao.
- **Part D:** jawab + wajah, ek-ek line.
- **Part E:** apne shabdon mein, 2–3 sentence. Notes se copy nahi.
- Jahan `because: ___` hai, wahan wajah ke alag points hain. **Khaali mat chhodo.**
- Part-by-part bhej sakte ho. "idk" ya "sure nahi" likhna theek hai.

## Scoring (40 points)

| Part | Kya | Points |
|---|---|---|
| A | Predict output | 10 |
| B | javac, JVM, sahi ya silent bug? | 8 |
| C | Debug `BookingDesk` (10 bugs) | 10 |
| D | Design ke faisle | 8 |
| E | Apne shabdon mein samjhao | 4 |

**Pass:** kam se kam **32/40**, **aur** Part C mein kam se kam **7/10**, **aur** Part E poora.

---

## Part A: Predict (10 points, 1 each)

Har item ka **poora** printed output likho, saari lines sahi order mein.

```java
static class AppException extends RuntimeException {
    AppException(String message) { super(message); }
    AppException(String message, Throwable cause) { super(message, cause); }
}

static class LimitException extends RuntimeException {
    final int limit;
    LimitException(String message, int limit) { this.limit = limit; }
}

static class Res implements AutoCloseable {
    final String name;
    Res(String name) { this.name = name; System.out.println("open " + name); }
    public void close() { System.out.println("close " + name); }
}

static class BadRes implements AutoCloseable {
    public void close() { throw new AppException("close failed"); }
}
```

**A1.**

```java
static int f() {
    try { return 1; } finally { System.out.println("fin"); }
}
System.out.println(f());
```

→ 

**A2.**

```java
try (Res x = new Res("a"); Res y = new Res("b")) {
    System.out.println("work");
}
```

→ 

**A3.**

```java
try {
    try {
        Integer.parseInt("x");
    } catch (NumberFormatException e) {
        throw new AppException("bad id", e);
    }
} catch (AppException e) {
    System.out.println(e.getMessage());
    System.out.println(e.getCause().getClass().getSimpleName());
}
```

→ 

**A4.** A3 jaisa hi, par andar `throw new AppException("bad id");` hai aur bahar sirf yeh print hota hai:

```java
System.out.println(e.getCause());
```

→ 

**A5.**

```java
LimitException e = new LimitException("too many", 5);
System.out.println(e.getMessage() + " " + e.limit);
```

→ 

**A6.**

```java
try (Res r = new Res("db")) {
    throw new AppException("boom");
} catch (AppException e) {
    System.out.println("caught");
} finally {
    System.out.println("done");
}
```

→ 

**A7.**

```java
static int size(String text) {
    try {
        return Integer.parseInt(text.trim());
    } catch (NumberFormatException e) {
        return -1;
    } finally {
        System.out.println("size done");
    }
}
// main:
try {
    System.out.println(size(null));
} catch (RuntimeException e) {
    System.out.println(e.getClass().getSimpleName());
}
```

→ 

**A8.**

```java
static int stock = 10;

static void sell(int n) {
    stock -= n;
    if (stock < 0) throw new AppException("not enough stock");
}
// main:
try {
    sell(4);
    sell(8);
} catch (AppException e) {
    System.out.println(e.getMessage());
}
System.out.println(stock);
```

→ 

**A9.**

```java
try (BadRes r = new BadRes()) {
    throw new AppException("body failed");
} catch (AppException e) {
    System.out.println(e.getMessage());
    System.out.println(e.getSuppressed().length);
}
```

→ 

**A10.**

```java
try {
    for (String t : List.of("1", "x", "3")) {
        System.out.println("ok " + Integer.parseInt(t));
    }
} catch (NumberFormatException e) {
    System.out.println("bad");
}
System.out.println("end");
```

→ 

---

## Part B: Kya hoga? (8 points: jawab 0.5 + wajah 0.5)

**Run mat karo.** Har item ke liye ek chuno:

- **javac**: compile hi nahi hoga
- **JVM**: compile hoga, chalte waqt exception se ruk jaayega
- **sahi**: chalega, sahi jawab dega
- **silent**: chalega, par galat jawab dega

`NotFoundException` yahan `AppException` ka child hai.

**B1.**

```java
int n = Integer.parseInt("12x");
```

→ ___, because: ___

**B2.**

```java
static String read() {
    return Files.readString(Path.of("a.txt"));
}
```

→ ___, because: ___

**B3.** `start()` call hota hai.

```java
static void load() throws IOException { System.out.println("hi"); }
static void start() { load(); }
```

→ ___, because: ___

**B4.** `check(-1)` call hota hai, koi `catch` nahi.

```java
static void check(int n) {
    if (n < 0) throw new AppException("negative");
}
```

→ ___, because: ___

**B5.**

```java
try {
    throw new NotFoundException("x");
} catch (AppException e) {
    System.out.println("app");
} catch (NotFoundException e) {
    System.out.println("not found");
}
```

→ ___, because: ___

**B6.**

```java
try {
    System.out.println("hi");
} catch (IOException e) {
    System.out.println("io");
}
```

→ ___, because: ___

**B7.** Chalega toh kya print hoga, woh bhi likho.

```java
List<?> x = new ArrayList<String>();
List<?> y = new ArrayList<Integer>();
System.out.println(x.getClass() == y.getClass());
```

→ ___, because: ___

**B8.** Do numbers ka average nikalna hai.

```java
static double average(int a, int b) { return (a + b) / 2; }
// main:
System.out.println(average(1, 2));
```

→ ___, because: ___

---

## Part C: Debug `BookingDesk` (10 points, 1 per bug)

File: `exercies/phase5/checkpoint5/BookingDesk.java`

Isme **10 bugs** hain. Kuch compile nahi hone dete, baaki chupchaap galat output dete hain. Har method ke upar ka comment batata hai ki use **kya karna chahiye**. `main`, `causeOf`, `Connection` aur `readCurrency` mat badalna.

```bash
java exercies/phase5/checkpoint5/BookingDesk.java 2>/dev/null
```

`2>/dev/null` stack trace ko chhupata hai, taaki sirf output dikhe. **Compile errors bhi chhup jaate hain**, isliye pehle iske bina chalao.

Target output:

```
currency: INR
cannot read currency, cause: IOException
invalid seats 'abc', cause: NumberFormatException
  open db
  close db
  audit R1
200 total 1000
  audit R2
400 invalid seats 'x'
  open db
  close db
  audit R9
404 no room R9
  open db
  close db
  audit R1
400 only 3 seats free in R1
  open db
  close db
  audit R3
500 internal error
free: {R1=3, R2=3, R3=4}
skipped: invalid seats 'x'
imported: 5
```

Dhyan do:

- javac errors ek saath nahi dikhata. Ek theek karo, dobara chalao.
- Sahi output kaafi nahi hai. Ek comment mein aisi requirement hai jo is output mein nahi dikhti.

Yahan apna output paste karo, aur har bug ke liye ek line: `line N: kya galat tha`.

→ 

---

## Part D: Design ke faisle (8 points: jawab 1 + wajah 1)

**D1.** `LedgerCheck` mein valid expense ko M4 Step 3 se pehle `#3` mila tha, baad mein `#1`.  
→ pehle `#3` kyun: ___  
→ ab `#1` kyun: ___

**D2.** Naya rule: description 100 characters se lambi nahi ho sakti. Check kahan likhoge, `Cli` ya `Ledger`?  
→ ___, because: ___

**D3.** Tum nayi `BudgetExceededException` banate ho aur `Ledger.add` use throw karta hai. `Cli.run()` mein kuch nahi badla.  
→ `extends LedgerException` ho toh user ko kya dikhega: ___  
→ `extends RuntimeException` ho toh user ko kya dikhega, aur kyun: ___

**D4.** Ek teammate har layer mein yeh likhta hai: `catch (SQLException e) { log(e); throw new StorageException("cannot load orders", e); }`, aur boundary handler bhi log karta hai. Theek hai ya nahi?  
→ ___, because: ___

---

## Part E: Apne shabdon mein (4 points, 2 each)

**E1.** Checked aur unchecked exception mein farak kya hai? Phir batao: `LedgerException` ko humne unchecked kyun banaya? *(Hint: checked hota toh `parseDate`, `addExpense` aur `handle` ki signature mein kya likhna padta?)*

Answer: 

**E2.** M4 Step 4 mein tumne pehle `try` ko `while` loop ke bahar rakha tha. `delete 99` ke baad kya hota tha, aur `try` ko andar laane se kya badla?

Answer: 
