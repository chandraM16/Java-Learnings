# Phase 6 — I/O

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
