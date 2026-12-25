// Lesson 5.2: what try-with-resources does for us. Run: java exercies/phase5/lesson2/CloseDemo.java
public class CloseDemo {

    static class Connection implements AutoCloseable {
        private final boolean closeFails;

        Connection(boolean closeFails) {
            this.closeFails = closeFails;
            System.out.println("  open");
        }

        void query(String sql) {
            if (sql.isBlank()) {
                throw new IllegalArgumentException("empty query");
            }
            System.out.println("  run " + sql);
        }

        @Override
        public void close() {
            System.out.println("  close");
            if (closeFails) {
                throw new IllegalStateException("close failed");
            }
        }
    }

    // The old way: we call close() ourselves in finally
    static void oldWay(String sql, boolean closeFails) {
        Connection c = new Connection(closeFails);
        try {
            c.query(sql);
        } finally {
            c.close();
        }
    }

    // The new way: no close() anywhere in our code
    static void newWay(String sql, boolean closeFails) {
        try (Connection c = new Connection(closeFails)) {
            c.query(sql);
        }
    }

    public static void main(String[] args) {
        System.out.println("--- 1. new way, all good");
        newWay("select 1", false);

        System.out.println("--- 2. old way: query AND close both fail");
        try {
            oldWay("", true);
        } catch (RuntimeException e) {
            System.out.println("  caught: " + e.getMessage());
            System.out.println("  suppressed: " + e.getSuppressed().length);
        }

        System.out.println("--- 3. new way: query AND close both fail");
        try {
            newWay("", true);
        } catch (RuntimeException e) {
            System.out.println("  caught: " + e.getMessage());
            System.out.println("  suppressed: " + e.getSuppressed()[0].getMessage());
        }
    }
}
