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

## Mistakes I keep making (check these first)

```java
// "silent bug = run-time error"      // ❌ exception thrown → run-time error; wrong result, no exception → silent bug
```
