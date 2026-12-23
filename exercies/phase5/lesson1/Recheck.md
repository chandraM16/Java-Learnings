# Lesson 5.1: recheck (3 items)

Don't run them first. Two separate questions each time: does javac accept it, and if yes, what happens at run time?

**1.**

```java
public static void main(String[] args) {
    int n = Integer.parseInt("abc");
    System.out.println("done");
}
```

javac → ok / error: error  
run time → ____, because: ____

**2.**

```java
String s = null;
try {
    System.out.println(s.length());
} catch (IllegalArgumentException e) {
    System.out.println("B");
}
System.out.println("C");
```

javac → ok / error: ____
run time → ____, because: ____

**3.** Which of `a()` and `b()` compile?

```java
static void close() throws IOException { }

static void a() { close(); }
static void b() throws IOException { close(); }
```

a → ok / error: ____, because: ____
b → ok / error: ____, because: ____
