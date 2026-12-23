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

// "silent bug = run-time error"      // ❌ exception thrown → run-time error; wrong result, no exception → silent bug
```
