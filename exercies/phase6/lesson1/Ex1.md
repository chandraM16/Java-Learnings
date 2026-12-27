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

→ line 1: data  
→ line 2: data/a.txt

**2.**

```java
Path p = Path.of("data/nope.txt");
System.out.println(p.getFileName());
System.out.println(Files.exists(p));
System.out.println(Files.readString(p));
```

→ line 1: nope.txt  
→ line 2: false  
→ line 3: NoSuchFileException

**3.**

```java
Path p = Path.of("data/a.txt");
Files.writeString(p, "one\n");
Files.writeString(p, "two\n");
System.out.println(Files.readAllLines(p));
```

→ output: two

**4.**

```java
Path p = Path.of("data/a.txt");
Files.writeString(p, "one\n", StandardOpenOption.APPEND);
System.out.println(Files.readAllLines(p));
```

→ output or exception: exception (NoSuchFileException)

**5.**

```java
Path p = Path.of("data/a.txt");
Files.writeString(p, "ab\ncd\n");
System.out.println(Files.readString(p).length());
System.out.println(Files.readAllLines(p).size());
```

→ line 1: 6  
→ line 2: 2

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

→ (a) Reject, because: IOException Files throw karte hai, Path nahi   
→ (b) Reject, because: IOException handle nahi kiya hai, use catch or thorws  
→ (c) OK, because: IOException handle kiya gya hai, aur NoSuchFileException bhai handle kiya gya hai

**7.** 3 of 4 lines were imported from a file.

```java
int imported = 3;
int total = 4;
double percent = imported / total * 100;
System.out.println(percent + "%");
```

→ output: 0%  
→ corrected line: double percent = (double) imported / total * 100;
