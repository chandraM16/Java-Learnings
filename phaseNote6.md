# Phase 6 — I/O

## 6.0 I/O from zero (`exercies/phase6/lesson0/Basics.java`)

### Why files
- Variables live in **memory (RAM)**: fast, but gone when the program ends. A **file** lives on **disk**: slower, but it stays.
- **I/O** = input/output: data coming into the program or going out of it (file, network, keyboard, database).
- Direction is seen from the program: reading a file = **input**, writing a file = **output**.

```java
int inMemory = 0; inMemory++;                                 // every run → 1
int onDisk = Integer.parseInt(Files.readString(counter)) + 1;
Files.writeString(counter, String.valueOf(onDisk));           // run 1, 2, 3 → 1, 2, 3
```

### What a file is
- A row of bytes (numbers 0–255). The disk doesn't know "text" or "photo"; the program decides how to read the bytes.
- `.txt` or `.jpg` is only part of the name.

```java
Files.writeString(hi, "Hi\n");
Files.readAllBytes(hi)      // → [72, 105, 10]     H, i, \n (a new line is a byte too)
```

### Open → read/write → close
- A program can't touch the disk itself; it asks the operating system. The OS opens the file and remembers the **position** reached.
- Every read moves the position forward, like a bookmark. At the end: `-1` (bytes) or `null` (`readLine`).
- The number of files open at once is limited, so close them → try-with-resources.

```java
try (InputStream in = Files.newInputStream(hi)) {   // open
    in.read();   // → 72
    in.read();   // → 105
    in.read();   // → 10
    in.read();   // → -1   (end)
}                                                   // close
```

### Bytes or chars
```java
// price.txt contains ₹5
in.read() ×4       // InputStream → 226 130 185 53    ₹ is 3 bytes in UTF-8
reader.read() ×2   // Reader      → ₹ 5               a Reader puts the bytes together into chars
```

### Which tool
| Situation | Use |
|---|---|
| small text file | `Files.readString` / `readAllLines` / `writeString` (open and close for you) |
| big text file | `Files.newBufferedReader` + `readLine()` |
| photo, PDF, any copy | `InputStream` / `OutputStream` |

---

## 6.1 `Path` and `Files`

### `Path` is an address, `Files` does the work
- `Path` only describes a location. Creating one never touches the disk, so it can't fail because a file is missing.
- `Files` is a class of static methods that read, write, check, move and delete. Almost all of them can throw `IOException` (checked).
- `java.io.File` is the old API; use `Path` + `Files` in new code.

```java
Path dir  = Path.of("out", "phase6", "demo");
Path file = dir.resolve("orders.txt");      // like path.join(dir, "orders.txt")
file.toString()        // → out/phase6/demo/orders.txt
file.getFileName()     // → orders.txt
file.getParent()       // → out/phase6/demo
```
- Don't build paths with `+`: it is easy to lose the separator.

```java
Path.of(dir + "orders.txt")       // ❌ → out/phase6/demoorders.txt
dir.resolve("orders.txt")         // ✅ → out/phase6/demo/orders.txt
```
- A `Path` is immutable, like `String`: `resolve` returns a new one.

### Relative paths
- A relative path starts at the **working directory** (the folder `java` was started from), not at the folder of the `.java` file. Same as `process.cwd()` in Node, not `__dirname`.
- When a file is "missing" although you can see it, print `file.toAbsolutePath()` first.

### Writing
- `writeString` creates the file if needed, but **not** the folder.
- By default it **replaces** the whole content.

```java
Files.writeString(file, "asha,250\n");     // folder missing → NoSuchFileException: out/phase6/demo/orders.txt
Files.createDirectories(file.getParent()); // ✅ like mkdir -p, no error if it already exists

Files.writeString(file, "one\n");
Files.writeString(file, "two\n");          // file now contains only: two

Files.writeString(file, "three\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);   // → two, three
Files.writeString(file, "x\n", StandardOpenOption.APPEND);   // ❌ file missing → NoSuchFileException
```
- Passing any option turns the defaults off, so `APPEND` alone no longer creates the file.
- `Files.write(file, List.of("a", "b"))` writes one line per element.

### Reading: three ways
| Method | Gives | Use for |
|---|---|---|
| `Files.readString(p)` | one `String`, `\n` included | small files, JSON, config |
| `Files.readAllLines(p)` | `List<String>`, no `\n` | small files, line by line |
| `Files.lines(p)` | lazy `Stream<String>` | big files; **must be closed** |

```java
long n = Files.lines(file).count();                    // ❌ file stays open → resource leak

try (Stream<String> lines = Files.lines(file)) {       // ✅
    return lines.filter(l -> l.startsWith("asha,")).count();
}
```
- The first two load the whole file into memory and close it themselves.
- Text is UTF-8 by default in all of these.

### "Missing" is one case, not every `IOException`
```java
catch (IOException e) { return List.of(); }                  // ❌ no permission, broken disk → looks like "no data"

catch (NoSuchFileException e) { return List.of(); }          // ✅ first run, nothing saved yet
catch (IOException e) { throw new StorageException("cannot read " + file, e); }
```
- Better than `if (Files.exists(file))` before reading: the file can disappear between the check and the read.

### Safe save
- `writeString` empties the file first. A crash halfway leaves half a file, and the old data is gone.
- So write a temp file in the same folder, then swap.

```java
Path temp = dir.resolve("orders.txt.tmp");
Files.write(temp, lines);
Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);   // without the option: FileAlreadyExistsException
```

### Deleting
```java
Files.delete(p);           // missing → NoSuchFileException
Files.deleteIfExists(p);   // missing → returns false
```

---

## 6.2 Streams, Readers/Writers, buffering, charsets

### Bytes vs chars: two families
- A disk or network only knows bytes. Text appears when a **charset** translates bytes to chars.

| | read | write | for |
|---|---|---|---|
| bytes | `InputStream` | `OutputStream` | photos, PDFs, zip, HTTP bodies, copying anything |
| chars | `Reader` | `Writer` | text |

- `InputStream` has nothing to do with `java.util.stream.Stream` (`map`/`filter`). Same word, different thing. It is closer to a Node stream: data arrives in chunks.
- A `Reader` over a photo tries to decode bytes that are not text, and damages them.
- All four are `AutoCloseable` → try-with-resources.

### Charset
```java
"A".getBytes(StandardCharsets.UTF_8).length   // → 1
"é".getBytes(StandardCharsets.UTF_8).length   // → 2
"₹".getBytes(StandardCharsets.UTF_8).length   // → 3    so length() (chars) is not the size in bytes
```
- The same text gives different bytes in different charsets:

```java
"café" in UTF-8        // → 99 97 102 195 169     é = 2 bytes
"café" in ISO-8859-1   // → 99 97 102 233         é = 1 byte; only 256 chars exist, so "₹" becomes "?"
```
- `a–z`, `0–9` have the same bytes in both, so a wrong charset stays unnoticed until the first `é` or `₹`.
- Write and read must use the same charset. A mismatch is often silent:

```java
byte[] utf8 = "café".getBytes(StandardCharsets.UTF_8);
new String(utf8, StandardCharsets.ISO_8859_1)     // ❌ → cafÃ©   no exception
new String(latin1Bytes, StandardCharsets.UTF_8)   // ❌ → caf�    no exception, the char is lost
Files.readString(latin1File)                      // → MalformedInputException: Input length = 1   (Files is strict)
Files.readString(latin1File, StandardCharsets.ISO_8859_1)   // ✅ → café
```
- UTF-8 is the default for `Files` methods, and since Java 18 for the rest of the JDK. Name another charset only when the sender uses one.

### Buffering
- Each unbuffered write asks the OS, which is slow. A buffer collects data in memory and passes it on in large pieces.

```java
OutputStream out = Files.newOutputStream(p);                             // 200,000 single bytes → 354 ms
OutputStream out = new BufferedOutputStream(Files.newOutputStream(p));   // same work            →   6 ms
```
- Wrapping one stream in another to add a feature is the **decorator** pattern.
- Data in the buffer is not on disk yet. `flush()` pushes it out; `close()` flushes and closes.

```java
BufferedWriter w = Files.newBufferedWriter(p);
w.write("hello");      // Files.size(p) → 0
w.close();             // Files.size(p) → 5     forget it: empty or cut-off file, no exception

try (BufferedWriter w = Files.newBufferedWriter(p)) { w.write("hello"); }   // ✅
```

### Reading line by line
- `readLine()` returns the next line without `\n`, `""` for an empty line and `null` at the end.
- Every call moves forward, so call it once per round and keep the result.

```java
while (reader.readLine() != null) { use(reader.readLine()); }     // ❌ skips every second line

String line;
while ((line = reader.readLine()) != null) { use(line); }         // ✅
```

### Reading bytes in chunks
- `in.read(buffer)` returns **how many** bytes arrived, `-1` at the end. The last chunk is usually shorter than the buffer.

```java
while (in.read(buffer) != -1) out.write(buffer);                  // ❌ 2500-byte file → 3072-byte copy, old bytes at the end

int n;
while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);      // ✅
in.transferTo(out);                                               // ✅ the same loop, built in
```

### Who closes?
- The code that opens a resource closes it. A method that receives an open stream as a parameter leaves it open.

---

## 6.3 Classpath resources (`exercies/phase6/lesson3/`)

### What a resource is
- A file that ships **inside** the app: config, templates, SQL migrations. It lives in `src/main/resources`.
- Maven copies it to `target/classes`, next to the compiled classes, and from there into the jar (a zip file).
- **Classpath** = the places where Java looks for classes; it looks for resources in the same places.

```
src/main/resources/app.properties  →  target/classes/app.properties  →  app.jar: app.properties
```

### Why not `Files`
- `src/main/resources/...` exists only on the developer's machine, and only when run from the project folder. In production there is only the jar.

```java
Files.readString(Path.of("src/main/resources/welcome.txt"))     // ❌ from another folder → NoSuchFileException
ResourceDemo.class.getResourceAsStream("/welcome.txt")          // ✅ works from every folder
```

### `getResourceAsStream`
- Returns an `InputStream` (bytes) → close it, and pick the charset.
- Missing file → **`null`**, not an exception. Check it, otherwise you get a `NullPointerException` later.
- With `/` it starts at the classpath root; without it, in the package of the class.

```java
try (InputStream in = AppConfig.class.getResourceAsStream(name)) {   // null is allowed here
    if (in == null) throw new IllegalStateException("config not found: " + name);
    ...
}
```

### `InputStreamReader`: from bytes to chars
```java
new InputStreamReader(in, StandardCharsets.UTF_8)     // InputStream (bytes) in, Reader (chars) out
```

### `Properties`: name=value files
```java
Properties props = new Properties();
props.load(in);                                                 // ❌ InputStream version reads ISO-8859-1 → CafÃ©
props.load(new InputStreamReader(in, StandardCharsets.UTF_8));  // ✅ → Café

props.getProperty("server.port")           // String, or null if missing
props.getProperty("server.port", "8080")   // with a default
```

### Resource or file?
| | Resource | File on disk |
|---|---|---|
| Example | default config, templates | user data, uploads, `expenses.csv` |
| Changes while running | no, read-only | yes |
| Read with | `getResourceAsStream` | `Files` |

---

## Mistakes I keep making (check these first)

```java
return Files.lines(file).filter(...).count();        // ❌ right output, but the file stays open. 1000 calls → 1000 open files
try (Stream<String> lines = Files.lines(file)) {     // ✅ 1000 calls → 0 open files
    return lines.filter(...).count();
}

BufferedReader reader = Files.newBufferedReader(file);         // ❌ same leak, total is still right
try (BufferedReader reader = Files.newBufferedReader(file)) {  // ✅ rule: Files.new... and Files.lines always go inside try ( )

byte[] buffer = new byte[2500];                                // ❌ buffer made as big as the test file: a 100-byte file becomes 2500 bytes
out.write(buffer, 0, buffer.length);                           // ❌ length = size of the buffer, always the same
out.write(buffer, 0, bytesRead);                               // ✅ bytesRead = how many arrived this round (the return value of read)

in.read(buffer)   // 5 bytes, buffer of 4 → 4, then 1, then ❌ 1  ✅ -1: at the end it is always -1, on every further call too

static void save(List<String> names) { }
static void save(List<Integer> ids) { }          // ❌ error: name clash ... have the same erasure (both are save(List)); a wildcard doesn't help
static void saveNames(List<String> names) { }    // ✅ different names
static void saveIds(List<Integer> ids) { }

catch (IOException e) { return "io"; }
catch (NoSuchFileException e) { return "missing"; }  // ❌ "ok, both are handled": javac error → exception NoSuchFileException has already been caught
                                                     // ✅ child (NoSuchFileException) first, parent (IOException) after

double percent = 3 / 4 * 100;                        // → 0.0, not 0: a double always prints with a decimal part
double percent = (double) 3 / 4 * 100;               // → 75.0
```
