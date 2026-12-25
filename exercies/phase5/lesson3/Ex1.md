# Lesson 5.3, Ex1: predictions

Don't run them first. Items 2-5 use this class:

```java
static class OrderException extends RuntimeException {
    OrderException(String message) { super(message); }
    OrderException(String message, Throwable cause) { super(message, cause); }
}
```

**1.** Does it compile?

```java
static class PaymentException extends Exception { }

static void pay() {
    throw new PaymentException();
}
```

→ javac ok / error: error, because: not handling the Exception( catch or thorws), Exception could be Checked also 

**2.**

```java
try {
    throw new OrderException("order 7 is closed");
} catch (RuntimeException e) {
    System.out.println(e.getMessage());
}
```

→ output: order 7 is closed

**3.** `super(message)` is missing here.

```java
static class RefundException extends RuntimeException {
    RefundException(String message) { }
}
// main:
System.out.println(new RefundException("too late").getMessage());
```

→ output: too late, because: even if we don't have constructor it will call super by default 

**4.**

```java
try {
    try {
        Integer.parseInt("x");
    } catch (NumberFormatException e) {
        throw new OrderException("bad order id", e);
    }
} catch (OrderException e) {
    System.out.println(e.getMessage());
    System.out.println(e.getCause().getClass().getSimpleName());
}
```

→ line 1: bad order id   
→ line 2: OrderException > i am not sure 

**5.** Same as 4, but the inner catch does `throw new OrderException("bad order id");` and main prints `e.getCause()`.  
→ output: `bad order id`, because: pta nahi 

**6.** `Res` prints `open <name>` in its constructor and `close <name>` in `close()`.

```java
try (Res r = new Res("file")) {
    System.out.println("read");
    throw new OrderException("boom");
} catch (OrderException e) {
    System.out.println("caught");
} finally {
    System.out.println("done");
}
```

→ 5 lines, in order: open file / read / caught / close file / done
