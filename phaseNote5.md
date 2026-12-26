# Phase 5 — Exceptions

## 5.1 Exception hierarchy, checked vs unchecked

### The family tree
- Everything you can `throw` is a subclass of `Throwable`.
- `Error` = the JVM itself is in trouble (`OutOfMemoryError`, `StackOverflowError`). Don't catch it.
- `Exception` = something an application may handle. Its child `RuntimeException` splits the family in two:
  - under `RuntimeException` → **unchecked**
  - under `Exception` but not under `RuntimeException` → **checked**

```java
Throwable
├── Error                      // JVM trouble, don't catch
└── Exception                  // checked from here...
    ├── IOException            // checked
    │   └── NoSuchFileException
    └── RuntimeException       // ...except this whole branch: unchecked
        ├── NullPointerException
        ├── IllegalArgumentException
        │   └── NumberFormatException
        ├── IllegalStateException
        └── DateTimeException
            └── DateTimeParseException   // NOT an IllegalArgumentException
```

### Checked: javac forces you to deal with it
- A method that can throw a checked exception must either **catch** it or **declare** it with `throws`. Otherwise it does not compile.
- Meant for failures that can happen even when the code is correct: file missing, network down.

```java
static String readFile(String path) {                      // ❌
    return Files.readString(Path.of(path));
}   // → error: unreported exception IOException; must be caught or declared to be thrown

static String readFile(String path) throws IOException {   // ✅ the caller decides
    return Files.readString(Path.of(path));
}
```

### Unchecked: javac stays silent
- No `throws` needed, no `catch` forced. If nobody catches it, the thread ends with a stack trace.
- Meant for wrong calls and bugs: bad argument, `null`, wrong state.

```java
if (quantity <= 0) {
    throw new IllegalArgumentException("quantity must be > 0, got " + quantity);
}
```

### Both kinds happen at run time
- "Checked" describes **what javac checks** (did you catch or declare it?), not when the exception occurs.

- **javac or JVM? Read the first line of the error:**

```java
PriceImport.java:17: error: ...                                    // javac: nothing ran at all
Exception in thread "main" java.lang.NumberFormatException: ...    // JVM: it compiled, then crashed while running
```
- `java File.java` compiles and runs in one command, so the two steps look like one. They are still separate.

### `throw` vs `throws`
```java
throw new IOException("disk full");      // throw  = an action: throws one now
void save() throws IOException { }       // throws = a warning in the signature: this may happen
```

### Catch order and catch width
- Java tries `catch` blocks from top to bottom and runs the first match. A match includes subclasses.

```java
try { ... }
catch (Exception e) { }
catch (NumberFormatException e) { }   // ❌ → error: exception NumberFormatException has already been caught

catch (RuntimeException e) { return "bad number"; }        // ❌ also swallows NullPointerException: hides a real bug
catch (NumberFormatException e) { return "bad number"; }   // ✅ only what we expect
```
- Catching a checked exception that the `try` body can never throw is also a compile error.

---

## 5.2 `finally`, multi-catch, try-with-resources

### `finally`
- Runs when the `try` ends, in every case: normal end, `return`, caught exception, uncaught exception.
- `finally` does **not** catch anything. An uncaught exception runs `finally` and then keeps going up to the caller.

```java
try {
    System.out.println("parsed " + Integer.parseInt(text));
} catch (NumberFormatException e) {
    System.out.println("caught " + e.getMessage());
} finally {
    System.out.println("finally");
}
// text = "42"  → parsed 42, finally
// text = "abc" → caught For input string: "abc", finally
```
- Never `return` from `finally`: it throws away the exception that was on its way up.

```java
finally { return total; }              // ❌ exception lost, caller gets a wrong total
finally { System.out.println("x"); }   // ✅ cleanup only
```

### Multi-catch
- One block for several **unrelated** exceptions. A parent and its child together is a compile error: the parent alone already covers both.

```java
catch (NumberFormatException | DateTimeException e) { ... }          // ✅
catch (IllegalArgumentException | NumberFormatException e) { ... }   // ❌ → error: Alternatives in a multi-catch statement cannot be related by subclassing
```

### try-with-resources
- For anything that must be closed: files, DB connections, sockets. The type must implement `AutoCloseable` (one method: `close()`).
- Java calls `close()` at the end of the block, exception or not.

```java
Connection c = new Connection();       // ❌ query throws → close() is skipped → leak
c.query(sql);
c.close();

try (Connection c = new Connection()) {   // ✅ always closed
    c.query(sql);
}
```
- Several resources close in **reverse** order of opening.
- The resource is closed **before** a `catch` or `finally` of the same `try` runs.
- `close()` may declare a checked exception (`BufferedReader.close()` → `IOException`), so you must catch or declare that too.
- If the body and `close()` both throw, the body's exception wins; the other one is attached to it (`e.getSuppressed()`).
- That is the real advantage over a manual `finally`, where the `close()` exception **replaces** the original one:

```java
// query("") throws "empty query", then close() throws "close failed"   (CloseDemo.java)
try { c.query(sql); } finally { c.close(); }             // ❌ caught: close failed   (real cause lost)
try (Connection c = new Connection()) { c.query(sql); }  // ✅ caught: empty query, suppressed: close failed
```
- The resource variable lives only inside the `try` block and is implicitly `final`.
- javac checks the type:

```java
try (String s = "x") { }   // ❌ → error: incompatible types: try-with-resources not applicable to variable type
```

---

## 5.3 Custom exceptions, wrapping and cause chains

### Writing one
- A custom exception is a normal class. The parent decides the kind: `extends RuntimeException` → unchecked, `extends Exception` → checked.
- Pass the message to `super(...)`. That is what `getMessage()` returns; without it you get `null`.
- It can carry fields, so the caller uses data instead of parsing the message text.

```java
class OutOfStockException extends RuntimeException {
    private final int available;

    OutOfStockException(String sku, int requested, int available) {
        super("only " + available + " of " + sku + " left, requested " + requested);
        this.available = available;
    }
    int getAvailable() { return available; }
}

catch (OutOfStockException e) { System.out.println("suggest: " + e.getAvailable()); }   // → suggest: 3
```

### When to write one
- Write one when the caller needs to tell this failure apart from others (404 vs 500), or needs data from it.
- Otherwise use the built-in ones: `IllegalArgumentException` (bad argument), `IllegalStateException` (wrong state).
- Checked or unchecked? In modern backend code, mostly unchecked: checked ones force `throws` onto every method in between. Spring's own exceptions are unchecked.

### Wrapping (exception translation) and the cause
- A low-level exception (`IOException`) is caught and a new one in the caller's language is thrown. Always pass the original as the second argument.

```java
catch (IOException e) {
    throw new ConfigException("cannot load config " + path);      // ❌ e.getCause() → null, real reason lost
    throw new ConfigException("cannot load config " + path, e);   // ✅ e.getCause() → NoSuchFileException: app.yml
}
```
- In a stack trace the original appears after `Caused by:`. With several of them, the **last** one is the root cause.

```java
Exception in thread "main" ConfigException: cannot load config app.yml
Caused by: java.nio.file.NoSuchFileException: app.yml          // ← start reading here
```
- Cause vs suppressed: cause = why this exception happened. Suppressed = a second failure from `close()`.

---

## 5.4 Exception design: when to catch, when not to

### Catch only when you can do something useful
- Three good reasons: **recover** (use a fallback), **translate** (wrap in the caller's language, with the cause), **report** (at the boundary). Otherwise let it go up.

```java
catch (SQLException e) { e.printStackTrace(); return List.of(); }        // ❌ caller thinks "no orders"
catch (SQLException e) { throw new StorageException("cannot load orders", e); }   // ✅
```

### One boundary handler
- The outermost layer (controller, REPL loop, `main`) turns exceptions into a response. Like Express error middleware; in Spring it is `@ControllerAdvice`.
- Only here is a wide `catch (RuntimeException e)` fine, as the last block. Narrow blocks come first.
- The user gets a safe message, the log gets the full exception. Unexpected message texts can contain internal details.

```java
catch (IllegalArgumentException e)     { return "400 " + e.getMessage(); }
catch (InsufficientBalanceException e) { return "409 " + e.getMessage(); }
catch (RuntimeException e)             { log(e); return "500 internal error"; }   // unknown: hide the details
```

- How it gets there: an exception climbs from method to method until someone catches it. So: inner methods `throw`, middle methods do nothing, the outermost one catches.
- Think of a restaurant: the cook (inner method) reports the problem, only the waiter (`handle`) talks to the customer.

```java
static String findInDb(long id) {
    if (id == 99) throw new UserNotFoundException(id);                  // "user 99 not found"
    if (id == 13) throw new IllegalStateException("db 10.0.0.7 down");
    return "Asha";
}

static String getUser(long id) { return findInDb(id).toUpperCase(); }   // no try/catch: it passes through

static String handle(long id) {
    try {
        return "200 " + getUser(id);
    } catch (UserNotFoundException e) {      // narrow first
        return "404 " + e.getMessage();
    } catch (RuntimeException e) {           // wide last; the other way round is a javac error
        e.printStackTrace();                 // full details for the developer
        return "500 internal error";         // safe text for the user
    }
}
// handle(1)  → 200 ASHA
// handle(99) → 404 user 99 not found
// handle(13) → 500 internal error
```

### Never swallow
```java
catch (NumberFormatException e) { }   // ❌ "1x" silently becomes 0
```
- Returning a made-up value from a middle method is swallowing too: the boundary never sees the failure and reports success.

```java
static String getUser(long id) {
    try {
        return findInDb(id).toUpperCase();
    } catch (RuntimeException e) {
        return "unknown";             // ❌ handle(99) → 200 unknown, handle(13) → 200 unknown (db is down!)
    }
}

catch (IllegalStateException e) {     // ✅ a catch in the middle is fine when it translates and rethrows
    throw new StorageException("cannot load user " + id, e);
}
```
- Before writing a `catch`, ask: am I solving the problem here, or only hiding it?

### Log or rethrow, not both
- Doing both prints the same failure once per layer. Rethrow with the cause; the boundary logs it once.

### Fail fast: check first, change state after
```java
balance -= amount;                                        // ❌ state already changed when we throw
if (balance < 0) throw new IllegalStateException("...");  //    balance 100, withdraw 120 → -20

if (amount > balance) throw new IllegalStateException("...");   // ✅ nothing changed yet
balance -= amount;
```

### Exceptions are not for normal outcomes
- "User not found" during signup is expected → `Optional`. "Order 99 not found" when the client asked for it → exception.

### Java vs Node
- An uncaught exception ends only **its own thread**. In a web server one failed request doesn't stop the others; an uncaught exception in Node ends the process by default.

### Project 1 M4: "not found" as an exception instead of `false`
- A `boolean` result can be ignored without any warning. An exception can't: someone must catch it, or the program stops.
- `catch (LedgerException e)` also catches every child class, so a new exception type needs no new `catch`.

```java
ledger.delete(99);                         // boolean version: returns false, nobody checks, bug stays hidden

public void delete(long id) {              // ✅ exception version
    Expense removed = expenseMap.remove(id);          // old value, or null if the id was not there
    if (removed == null) throw new ExpenseNotFoundException(id);
}
// delete 99 → Error: no expense with id 99     (caught by catch (LedgerException e))
```

### Project 1 M4: format check vs rule check
- **Format** (can the text become the type?) belongs where text comes in: `Cli`. **Rule** (is the value allowed?) belongs in the class that stores the data: `Ledger`.
- Then every caller is covered: `Cli` today, a CSV file in M5, a REST controller later.
- Check first, change state after: a rejected `add` stores nothing and uses up no id.

```java
public Expense add(LocalDate date, BigDecimal amount, Category category, String description) {
    if (amount.signum() <= 0 || amount.stripTrailingZeros().scale() > 2) {
        throw new LedgerException("amount must be positive with at most 2 decimals: '" + amount + "'");
    }
    Expense expense = new Expense(nextId, date, amount, category, description);
    expenseMap.put(nextId, expense);
    nextId++;                              // reached only when every check passed
    return expense;
}
// calling Ledger directly (no Cli):
// ledger.add(today, -500)  before: added #1 ❌    after: LedgerException ✅
// then ledger.add(today, 50)  before: added #3    after: added #1
```

### Statements before `super(...)` (Java 25)
- Java 25 allows statements before `super(...)`, including setting your own fields. Older versions, such as Java 21, require `super(...)` to be the first line.

```java
public ExpenseNotFoundException(long id) {
    this.id = id;                          // ✅ Java 25   ❌ Java 21: error: flexible constructors is not supported in -source 21
    super("no expense with id " + id);
}
// super(...) first works in every version → the common style in real projects
```

---

## Mistakes I keep making (check these first)

```java
Integer.parseInt("12x");             // ❌ "javac error": javac only checks the type (String ✅), not the value
                                     // ✅ compiles, throws NumberFormatException at run time

static void load() throws IOException { System.out.println("loading"); }
static void start() { load(); }      // ❌ "ok, load never throws": javac reads load's `throws`, not its body
                                     // → error: unreported exception IOException; must be caught or declared to be thrown

catch (NullPointerException e) { return "null price: bug"; }   // ❌ a bug turned into a normal return value: the caller thinks it worked
                                     // ✅ don't catch it here; let it reach the caller

// "no catch written, so javac error"    // ❌ only true for CHECKED exceptions
Integer.parseInt("x");                    // unchecked, no catch → ✅ compiles, crashes at run time
Files.readString(path);                   // checked, no catch, no throws → ❌ javac error, even if the file exists

try (Res r = new Res("db")) { ... }       // ❌ forgetting that close() also runs (and prints) at the closing brace
                                          // → open db, work, close db, end

RefundException(String message) { }                     // ❌ Java adds super() with NO arguments → getMessage() is null
RefundException(String message) { super(message); }     // ✅

new OrderException("bad order id")      // e.getCause() → null (not the message!)
new OrderException("bad order id", e)   // e.getCause() → the original NumberFormatException

// try-with-resources order: open → body → close → catch → finally   (close comes BEFORE catch)

catch (IllegalStateException e) { return "500 internal error"; }
catch (RuntimeException e)      { return "400 " + e.getMessage(); }   // ❌ any unknown bug (NPE) is shown to the user as a 400
                                                                      // ✅ name the 400s (IllegalArgumentException); the last wide catch = 500

catch (RuntimeException e) { IO.println("Error: " + e.getMessage()); }   // ❌ widened just to make the output right: also shows our own bugs to the user
catch (LedgerException e)  { IO.println("Error: " + e.getMessage()); }   // ✅ catch exactly the type we throw

try { while (true) { handle(line); } } catch (LedgerException e) { ... }   // ❌ try AROUND the loop: the first error leaves the loop, program ends
while (true) { try { handle(line); } catch (LedgerException e) { ... } }   // ✅ try INSIDE the loop: error printed, next line is read

catch (AppException e) { } catch (NotFoundException e) { }   // ❌ "silent bug": it is a javac error → exception NotFoundException has already been caught
try { IO.println("hi"); } catch (IOException e) { }           // ❌ "fine, prints hi": javac error → exception IOException is never thrown in body of corresponding try statement
                                                              //    only for CHECKED ones; catch (NumberFormatException e) here compiles

// handler returns "500 " + e.getMessage(), but the text must be "500 internal error":
catch (IllegalStateException e) { throw new RuntimeException("internal error", e); }   // ❌ in priceOf: fixes one exception, every other bug still leaks its message
catch (RuntimeException e) { e.printStackTrace(); return "500 internal error"; }       // ✅ in the boundary handler: covers every unknown bug, and logs it

// "silent bug = run-time error"      // ❌ exception thrown → run-time error; wrong result, no exception → silent bug
```
