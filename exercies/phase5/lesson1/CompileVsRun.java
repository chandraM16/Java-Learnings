// Lesson 5.1: who reports the error, javac or the JVM?
//   javac -d out exercies/phase5/lesson1/CompileVsRun.java     (step 1: compile only)
//   java -cp out CompileVsRun                                  (step 2: run only)
public class CompileVsRun {
    public static void main(String[] args) {
        System.out.println("program started");
        int n = Integer.parseInt("abc");
        System.out.println("done");
    }
}
