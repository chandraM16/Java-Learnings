# Lesson 5.2: recheck (~3 min)

Don't run them first. Items 1-5: the method is called from `main`, nobody catches anything.
Write one word: `javac` (does not compile) or `JVM` (compiles, crashes while running), plus the exception's kind: checked / unchecked.

**1.** `static int age() { return Integer.parseInt("abc"); }`  
→ `JVM`, unchecked

**2.** `static String read() { return Files.readString(Path.of("a.txt")); }`
→ `javac`, checked

**3.** `static int size() { String s = null; return s.length(); }`
→ `JVM`, unchecked

**4.** `static void save() { throw new IOException("disk full"); }`
→ `javac`, checked

**5.** `static void close() { throw new IllegalStateException("already closed"); }`
→ `JVM`, unchecked

**6.** Write every printed line. `Res` prints `open X` in its constructor and `close X` in `close()`.

```java
try (Res r = new Res("db")) {
    System.out.println("work");
}
System.out.println("end");
```

→  open X work end 
