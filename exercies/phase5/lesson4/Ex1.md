# Lesson 5.4, Ex1: predictions + choices

Don't run them first. Items 3-5 re-check lesson 5.3.

**1.**
```java
static int parse(String text) {
    int n = 0;
    try {
        n = Integer.parseInt(text);
    } catch (NumberFormatException e) {
    }
    return n;
}
// main:
System.out.println(parse("12") + parse("1x"));
```
→ output: ____
→ what is dangerous here: ____

**2.**
```java
static int balance = 100;

static void withdraw(int amount) {
    balance -= amount;
    if (balance < 0) {
        throw new IllegalStateException("not enough balance");
    }
}
// main:
try {
    withdraw(120);
} catch (IllegalStateException e) {
    System.out.println(e.getMessage());
}
System.out.println(balance);
```
→ line 1: ____
→ line 2: ____

**3.**
```java
RuntimeException e = new RuntimeException("cannot save", new IOException("disk full"));
System.out.println(e.getMessage());
System.out.println(e.getCause().getMessage());
System.out.println(e.getCause().getCause());
```
→ line 1: ____
→ line 2: ____
→ line 3: ____

**4.**
```java
static class A extends RuntimeException {
    A(String sku) { super("no stock: " + sku); }
}
static class B extends RuntimeException {
    B(String sku) { }
}
// main:
System.out.println(new A("pen").getMessage());
System.out.println(new B("pen").getMessage());
```
→ line 1: ____
→ line 2: ____

**5.** `Res` prints `open <name>` in its constructor and `close <name>` in `close()`.
```java
try (Res r = new Res("db")) {
    throw new IllegalStateException("boom");
} catch (IllegalStateException e) {
    System.out.println("caught");
}
```
→ 3 lines, in order: ____ / ____ / ____

**6.** Pick A or B, with a short reason.

(a) A service method gets a negative amount. A: print an error and return `null`. B: throw `IllegalArgumentException`.
→ ____, because: ____

(b) A repository method gets an `SQLException` it cannot fix. A: wrap it with the cause and throw. B: print it and return an empty list.
→ ____, because: ____

(c) `findByEmail` finds no user, which is normal during signup. A: throw `UserNotFoundException`. B: return `Optional.empty()`.
→ ____, because: ____
