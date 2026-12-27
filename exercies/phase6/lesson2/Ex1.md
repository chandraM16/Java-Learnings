# Lesson 6.2, Ex1: predictions

Write your answer first, run it only afterwards. `p` is a `Path` to a writable file.
Item 7 re-checks lesson 3.6.

**1.**

```java
System.out.println("₹50".length());
System.out.println("₹50".getBytes(StandardCharsets.UTF_8).length);
```

→ line 1: 3  
→ line 2: 5

**2.**

```java
BufferedWriter w = Files.newBufferedWriter(p);
w.write("hello");
System.out.println(Files.size(p));
w.close();
System.out.println(Files.size(p));
```

→ line 1: 0  
→ line 2: 5

**3.**

```java
Files.writeString(p, "a\n\nb\n");
int count = 0;
try (BufferedReader r = Files.newBufferedReader(p)) {
    while (r.readLine() != null) {
        count++;
    }
}
System.out.println(count);
```

→ output: 3

**4.** `ByteArrayInputStream` is an `InputStream` that reads from memory.

```java
InputStream in = new ByteArrayInputStream(new byte[5]);
byte[] buffer = new byte[4];
System.out.println(in.read(buffer));
System.out.println(in.read(buffer));
System.out.println(in.read(buffer));
```

→ line 1: 4  
→ line 2: 1  
→ line 3: 1

**5.**

```java
byte[] bytes = "é".getBytes(StandardCharsets.UTF_8);
System.out.println(new String(bytes, StandardCharsets.ISO_8859_1).length());
```

→ output or exception: 2, no exception

**6.** Pick A or B, with a short reason.

(a) Save an uploaded photo. A: `InputStream`. B: `Reader`.  
→ `InputStream`, because:  photo number banege aur Reader usefull nahi aayega 

(b) Count the `ERROR` lines in a 5 GB log. A: `Files.readAllLines`. B: `Files.newBufferedReader`.  
→ `newBufferedReader`, because: log file is too big, it might fill up entire RAM if read it from `Files.readAllLines`

**7.** Both methods are in the same class. Does javac accept it? Write `ok` or `reject`.

```java
static void save(List<String> names) { }
static void save(List<Integer> ids) { }
```

→ `reject`, because:  complie ke baad type hat jata hai, apn ko wildcard use karna padega 
