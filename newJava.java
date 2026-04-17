import java.time.Duration;
import java.sql.Driver;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Java 21-only feature examples (finalized in Java 21).
 *
 * Included features:
 * 1) Virtual threads (JEP 444)
 * 2) Sequenced collections on List (JEP 431)
 * 3) Pattern matching for switch + record patterns (JEP 441, JEP 440)
 */
public class newJava {

    // Record patterns are used in switch below.
    sealed interface Expr permits Num, Add, Mul {}

    record Num(int value) implements Expr {}

    record Add(Expr left, Expr right) implements Expr {}

    record Mul(Expr left, Expr right) implements Expr {}

    public static void main(String[] args) throws Exception {
        System.out.println("== Java 21 Features (new only) ==");

        demoPatternMatchingAndRecordPatterns();
        demoVirtualThreads();
        demoSequencedCollections();
        demoModuleImportExample();
    }

    private static void demoPatternMatchingAndRecordPatterns() {
        System.out.println("\n[1] Pattern matching for switch + record patterns");
        Expr expression = new Add(new Num(2), new Mul(new Num(3), new Num(4)));
        int result = eval(expression);
        System.out.println("Expression: 2 + (3 * 4)");
        System.out.println("Result: " + result);
    }

    private static int eval(Expr expr) {
        return switch (expr) {
            case Num(int v) -> v;
            case Add(var l, var r) -> eval(l) + eval(r);
            case Mul(var l, var r) -> eval(l) * eval(r);
        };
    }

    private static void demoVirtualThreads() throws Exception {
        System.out.println("\n[2] Virtual threads");

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Callable<String>> tasks = List.of(
                    () -> {
                        Thread.sleep(Duration.ofMillis(80));
                        return "Task A on " + Thread.currentThread();
                    },
                    () -> {
                        Thread.sleep(Duration.ofMillis(40));
                        return "Task B on " + Thread.currentThread();
                    },
                    () -> "Task C on " + Thread.currentThread()
            );

            List<Future<String>> futures = executor.invokeAll(tasks);
            for (Future<String> future : futures) {
                System.out.println(future.get());
            }
        }
    }

    private static void demoSequencedCollections() {
        System.out.println("\n[3] Sequenced collections on List");

        var ordered = new ArrayList<>(List.of("middle"));
        ordered.addFirst("first");
        ordered.addLast("last");

        System.out.println("First: " + ordered.getFirst());
        System.out.println("Last: " + ordered.getLast());
        System.out.println("Reversed view: " + ordered.reversed());
    }

    private static void demoModuleImportExample() {
        System.out.println("\n[4] Module import example (JPMS runtime view)");

        Module stringModule = String.class.getModule();
        Module driverModule = Driver.class.getModule();

        System.out.println("String.class module: " + stringModule.getName());
        System.out.println("Driver.class module: " + driverModule.getName());
        System.out.println("Does java.sql read java.base? " + driverModule.canRead(stringModule));
    }
}

