# Lesson 5.1, Ex1: predictions

Don't run them first. For each item fill in: `output / javac error / crash` **and** the reason.

**1.**

```java
try {
    Integer.parseInt("12x");
    System.out.println("A");
} catch (IllegalArgumentException e) {
    System.out.println("B");
}
System.out.println("C");
```

1 → `javac error`, because: '12x' will throw then exception

**2.** Does it compile?

```java
static void save() {
    throw new IOException("disk full");
}
```

2 → No , because: its checked exception so  need to handle exception

**3.** Does it compile?

```java
static void save() {
    throw new IllegalStateException("already closed");
}
```

3 → Yes because: its unchecked exception

**4.** Does `main` compile without a `try`?

```java
static int half(int n) throws IllegalArgumentException {
    if (n % 2 != 0) throw new IllegalArgumentException("odd: " + n);
    return n / 2;
}

public static void main(String[] args) {
    System.out.println(half(4));
}
```

4 → Yes because: Its unchecked exception 

**5.**

```java
try {
    LocalDate.parse("2026-13-01");
    System.out.println("A");
} catch (IllegalArgumentException e) {
    System.out.println("B");
}
System.out.println("C");
```

5 → i dont know, because: ____

**6.** `load()` never actually throws. Does `start()` compile?

```java
static void load() throws IOException {
    System.out.println("loading");
}

static void start() {
    load();
}
```

6 → yes  because: idont know
