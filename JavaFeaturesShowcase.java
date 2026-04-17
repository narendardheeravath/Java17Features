/**
 * Modern Java Features Showcase (Java 17+)
 *
 * Demonstrates:
 * - Records (Java 14)
 * - Sealed Classes (Java 15)
 * - Pattern Matching (Java 16+)
 * - Text Blocks (Java 13)
 * - Switch Expressions (Java 12)
 * - instanceof with Pattern Matching (Java 16)
 */

public class JavaFeaturesShowcase {

    // ────────────────────────────────────────────────────────────────────
    // 1. RECORDS — Immutable data carriers with built-in toString, equals, hashCode
    // ────────────────────────────────────────────────────────────────────

    record Person(String name, int age) {
        // Compact constructor for validation
        public Person {
            if (age < 0) throw new IllegalArgumentException("Age cannot be negative");
        }
    }

    record Product(String id, String title, double price) {}

    // ────────────────────────────────────────────────────────────────────
    // 2. SEALED CLASSES — Restrict which classes can extend/implement
    // ────────────────────────────────────────────────────────────────────

    static sealed abstract class Vehicle permits Car, Truck, Motorcycle {
        abstract double getTopSpeed();
    }

    static final class Car extends Vehicle {
        @Override
        double getTopSpeed() { return 200.0; }
    }

    static final class Truck extends Vehicle {
        @Override
        double getTopSpeed() { return 150.0; }
    }

    static final class Motorcycle extends Vehicle {
        @Override
        double getTopSpeed() { return 250.0; }
    }

    // ────────────────────────────────────────────────────────────────────
    // 3. PATTERN MATCHING in instanceof
    // ────────────────────────────────────────────────────────────────────

    static void demonstratePatternMatching(Object obj) {
        // Old way (pre-Java 16):
        // if (obj instanceof String) {
        //     String str = (String) obj;
        //     System.out.println("String: " + str.toUpperCase());
        // }

        // Modern way with pattern matching:
        if (obj instanceof String str) {
            System.out.println("  → String (length " + str.length() + "): " + str);
        } else if (obj instanceof Integer num) {
            System.out.println("  → Integer: " + num + " (even: " + (num % 2 == 0) + ")");
        } else if (obj instanceof Person person) {
            System.out.println("  → Person: " + person.name() + " (age: " + person.age() + ")");
        } else if (obj instanceof Double d) {
            System.out.println("  → Double: " + String.format("%.2f", d));
        } else {
            System.out.println("  → Unknown type");
        }
    }

    // ────────────────────────────────────────────────────────────────────
    // 4. SWITCH EXPRESSIONS (Java 12+)
    // ────────────────────────────────────────────────────────────────────

    static String getVehicleCategory(Vehicle v) {
        if (v instanceof Car) {
            return "Compact transport (Car)";
        } else if (v instanceof Truck) {
            return "Heavy hauler (Truck)";
        } else if (v instanceof Motorcycle) {
            return "Two-wheeler (Motorcycle)";
        }
        return "Unknown vehicle";
    }

    // ────────────────────────────────────────────────────────────────────
    // 5. TEXT BLOCKS (Java 13+) — Multi-line strings without escaping
    // ────────────────────────────────────────────────────────────────────

    static void demonstrateTextBlocks() {
        String json = """
                {
                  "name": "Alice",
                  "age": 28,
                  "city": "New York"
                }
                """;

        String html = """
                <div class="container">
                  <h1>Welcome to Java 17+</h1>
                  <p>Text blocks make multi-line strings readable!</p>
                </div>
                """;

        System.out.println("\n=== TEXT BLOCKS ===");
        System.out.println("JSON Example:");
        System.out.println(json);
        System.out.println("HTML Example:");
        System.out.println(html);
    }

    // ────────────────────────────────────────────────────────────────────
    // 6. RECORD WITH SEALED INTERFACE
    // ────────────────────────────────────────────────────────────────────

    static sealed interface Result permits Success, Failure {}

    static record Success<T>(T value) implements Result {}

    static record Failure(String error) implements Result {}

    static String handleResult(Result result) {
        if (result instanceof Success<?> s) {
            return "SUCCESS: " + s.value();
        } else if (result instanceof Failure f) {
            return "FAILURE: " + f.error();
        }
        return "UNKNOWN";
    }

    // ────────────────────────────────────────────────────────────────────
    // 7. MAIN METHOD — Simplifies entry point (preview in Java 21)
    // ────────────────────────────────────────────────────────────────────

    public static void main(String[] args) {
        System.out.println("========== Modern Java Features Showcase (Java 17) ==========\n");

        // 1. Records Demo
        System.out.println("=== RECORDS ===");
        Person p1 = new Person("Alice", 28);
        Person p2 = new Person("Bob", 35);
        System.out.println("Record 1: " + p1);                    // toString() is auto-generated
        System.out.println("Record 2: " + p2);
        System.out.println("p1.equals(p2): " + p1.equals(p2));   // equals() is auto-generated
        System.out.println();

        Product prod = new Product("P001", "Laptop", 999.99);
        System.out.println("Product: " + prod);
        System.out.println();

        // 2. Pattern Matching Demo
        System.out.println("=== PATTERN MATCHING in instanceof ===");
        demonstratePatternMatching("Hello, Java!");
        demonstratePatternMatching(42);
        demonstratePatternMatching(p1);
        demonstratePatternMatching(3.14159);
        System.out.println();

        // 3. Sealed Classes + Switch Expressions Demo
        System.out.println("=== SEALED CLASSES + SWITCH EXPRESSIONS ===");
        Vehicle car = new Car();
        Vehicle truck = new Truck();
        Vehicle bike = new Motorcycle();

        System.out.println("Car top speed: " + car.getTopSpeed() + " km/h");
        System.out.println("Category: " + getVehicleCategory(car));
        System.out.println();

        System.out.println("Truck top speed: " + truck.getTopSpeed() + " km/h");
        System.out.println("Category: " + getVehicleCategory(truck));
        System.out.println();

        System.out.println("Motorcycle top speed: " + bike.getTopSpeed() + " km/h");
        System.out.println("Category: " + getVehicleCategory(bike));
        System.out.println();

        // 4. Text Blocks Demo
        demonstrateTextBlocks();

        // 5. Result<T> with Records + Sealed Interface
        System.out.println("\n=== SEALED INTERFACES + RECORDS ===");
        Result successResult = new Success<>(42);
        Result failureResult = new Failure("Database connection failed");

        System.out.println(handleResult(successResult));
        System.out.println(handleResult(failureResult));
    }
}

