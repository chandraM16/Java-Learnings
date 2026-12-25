# Lesson 5.2, Ex1: predictions

Don't run them first. For each: **javac ok/error**. If ok, what gets printed (or does it crash)? Plus a short reason.

`Res` in items 4 and 5 prints `open X` in its constructor and `close X` in `close()`.

**1.**

```java
static String load() {
    try {
        System.out.println("A");
        return "B";
    } finally {
        System.out.println("C");
    }
}
// main:
System.out.println(load());
```

javac: OK / output: A C, because: ____

**2.**

```java
try {
    Integer.parseInt("x");
    System.out.println("A");
} finally {
    System.out.println("B");
}
System.out.println("C");
```

javac: error / output: ____, because: catch nahi likha hai, JVM runtime pr handle karega 

**3.**

```java
try {
    System.out.println(Integer.parseInt("5"));
} catch (IllegalArgumentException | NumberFormatException e) {
    System.out.println("bad");
}
```

javac: ok / output: 5, because: ____

**4.**

```java
try (Res a = new Res("a"); Res b = new Res("b")) {
    System.out.println("work");
}
```

javac: ok  / output: work , because: ____

**5.**

```java
try (Res a = new Res("a")) {
    throw new IllegalStateException("boom");
} catch (IllegalStateException e) {
    System.out.println("caught " + e.getMessage());
}
```

javac: ok / output: caught boom, because: ____

**6.** The file exists.

```java
static String firstLine(Path path) {
    try (BufferedReader reader = Files.newBufferedReader(path)) {
        return reader.readLine();
    }
}
```

javac: ok because: ____
