# Lesson 6.1, Ex1: predictions

Don't run them first. Assume the folder `data` exists and is empty before each item.
If an item throws, write the exception name. Items 6 and 7 re-check older topics.

**1.**

```java
Path p = Path.of("data");
p.resolve("a.txt");
System.out.println(p);
System.out.println(p.resolve("a.txt"));
```

→ line 1:  
→ line 2:

**2.**

```java
Path p = Path.of("data/nope.txt");
System.out.println(p.getFileName());
System.out.println(Files.exists(p));
System.out.println(Files.readString(p));
```

→ line 1:  
→ line 2:  
→ line 3:

**3.**

```java
Path p = Path.of("data/a.txt");
Files.writeString(p, "one\n");
Files.writeString(p, "two\n");
System.out.println(Files.readAllLines(p));
```

→ output:

**4.**

```java
Path p = Path.of("data/a.txt");
Files.writeString(p, "one\n", StandardOpenOption.APPEND);
System.out.println(Files.readAllLines(p));
```

→ output or exception:

**5.**

```java
Path p = Path.of("data/a.txt");
Files.writeString(p, "ab\ncd\n");
System.out.println(Files.readString(p).length());
System.out.println(Files.readAllLines(p).size());
```

→ line 1:  
→ line 2:

**6.** Does javac accept each one? Write `ok` or `reject`.

```java
// (a)
static Path a() {
    try {
        return Path.of("data/a.txt");
    } catch (IOException e) {
        return null;
    }
}

// (b)
static String b() {
    return Files.readString(Path.of("data/a.txt"));
}

// (c)
static String c() throws IOException {
    try {
        return Files.readString(Path.of("data/a.txt"));
    } catch (IOException e) {
        return "io";
    } catch (NoSuchFileException e) {
        return "missing";
    }
}
```

→ (a) ____, because:  
→ (b) ____, because:  
→ (c) ____, because:

**7.** 3 of 4 lines were imported from a file.

```java
int imported = 3;
int total = 4;
double percent = imported / total * 100;
System.out.println(percent + "%");
```

→ output:  
→ corrected line:
