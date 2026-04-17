import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Test {
    sealed interface Shape permits Circle, Rectangle {
    }

    record Circle(double radius) implements Shape {
    }

    record Rectangle(double width, double height) implements Shape {
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        System.out.println("== Java 21 Features Demo ==");

        // Record + sealed type + pattern matching for switch.
        List<Shape> shapes = List.of(new Circle(3), new Rectangle(3, 5));
        for (Shape shape : shapes) {
            System.out.println(describe(shape));
        }

        // Virtual threads (final in Java 21).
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

        // SequencedCollection APIs on List in Java 21.
        var ordered = new ArrayList<>(List.of("first", "middle"));
        ordered.addFirst("new-first");
        ordered.addLast("new-last");
        System.out.println("List first: " + ordered.getFirst());
        System.out.println("List last: " + ordered.getLast());
        System.out.println("Reversed view: " + ordered.reversed());
    }

    private static String describe(Shape shape) {
        return switch (shape) {
            case Circle(double radius) when radius > 10 -> "Large circle (r=" + radius + ")";
            case Circle(double radius) -> "Circle (r=" + radius + ")";
            case Rectangle(double width, double height) ->
                    "Rectangle (area=" + (width * height) + ")";
        };
    }
}
