import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.LongAdder;

/**
 * Standalone concurrent map stress test.
 *
 * Compile: javac src\ClasssMultiTheadMAP.java
 * Run:     java -cp src ClasssMultiTheadMAP
 */
public class ClasssMultiTheadMAP {
    private static final int WRITER_THREADS = 8;
    private static final int READER_THREADS = 4;
    private static final int WRITE_OPERATIONS_PER_WRITER = 50_000;
    private static final int KEY_SPACE = 200;

    public static void main(String[] args) throws Exception {
        int totalThreads = WRITER_THREADS + READER_THREADS;
        ExecutorService pool = Executors.newFixedThreadPool(totalThreads);
        ConcurrentHashMap<Integer, LongAdder> counts = new ConcurrentHashMap<>();
        CountDownLatch startGate = new CountDownLatch(1);

        List<Future<?>> futures = new ArrayList<>();

        long expectedWrites = (long) WRITER_THREADS * WRITE_OPERATIONS_PER_WRITER;
        long expectedPerKey = expectedWrites / KEY_SPACE;

        for (int writerId = 0; writerId < WRITER_THREADS; writerId++) {
            final int id = writerId;
            futures.add(pool.submit(() -> {
                startGate.await();
                // Deterministic key pattern ensures stable expected counts.
                for (int i = 0; i < WRITE_OPERATIONS_PER_WRITER; i++) {
                    int key = (id + (i * WRITER_THREADS)) % KEY_SPACE;
                    counts.computeIfAbsent(key, k -> new LongAdder()).increment();
                }
                return null;
            }));
        }

        for (int readerId = 0; readerId < READER_THREADS; readerId++) {
            futures.add(pool.submit(() -> {
                startGate.await();
                long observedTotal = 0;
                for (int i = 0; i < WRITE_OPERATIONS_PER_WRITER; i++) {
                    int key = i % KEY_SPACE;
                    LongAdder adder = counts.get(key);
                    observedTotal += (adder == null ? 0 : adder.sum());
                }
                return observedTotal;
            }));
        }

        long startNanos = System.nanoTime();
        startGate.countDown();

        long readerObservedAggregate = 0;
        for (Future<?> future : futures) {
            Object value = future.get();
            if (value instanceof Long) {
                readerObservedAggregate += (Long) value;
            }
        }

        pool.shutdown();
        long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000;

        long actualTotalWrites = counts.values().stream().mapToLong(LongAdder::sum).sum();
        boolean keyCountOk = counts.size() == KEY_SPACE;
        boolean totalOk = actualTotalWrites == expectedWrites;
        boolean perKeyOk = counts.values().stream().allMatch(v -> v.sum() == expectedPerKey);
        boolean readerObservedNonNegative = readerObservedAggregate >= 0;

        System.out.println("== ConcurrentHashMap Stress Test ==");
        System.out.println("writers=" + WRITER_THREADS + ", readers=" + READER_THREADS + ", keys=" + KEY_SPACE);
        System.out.println("expectedWrites=" + expectedWrites + ", actualWrites=" + actualTotalWrites);
        System.out.println("expectedPerKey=" + expectedPerKey + ", mapSize=" + counts.size());
        System.out.println("readerObservedAggregate=" + readerObservedAggregate + ", elapsedMs=" + elapsedMs);

        boolean pass = keyCountOk && totalOk && perKeyOk && readerObservedNonNegative;
        System.out.println("checks: keyCountOk=" + keyCountOk
                + ", totalOk=" + totalOk
                + ", perKeyOk=" + perKeyOk
                + ", readerObservedNonNegative=" + readerObservedNonNegative);
        System.out.println(pass ? "RESULT: PASS" : "RESULT: FAIL");

        if (!pass) {
            System.exit(1);
        }
    }
}

