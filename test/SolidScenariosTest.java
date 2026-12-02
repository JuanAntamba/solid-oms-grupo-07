import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Escenarios adicionales que verifican las refactorizaciones SOLID.
 * Complementan, sin reemplazarlas, las ocho pruebas de OrderManagementTest.
 */
public class SolidScenariosTest {
    private static int passed;

    private static void check(String name, boolean condition) {
        if (!condition) throw new AssertionError(name);
        passed++;
        System.out.println("PASS: " + name);
    }

    /** Ejecuta una acción y devuelve lo que imprimió en la salida estándar. */
    private static String captureOutput(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true));
        try {
            action.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString().replace("\r\n", "\n");
    }

    public static void main(String[] args) {
        srpScenarios();
        System.out.println("Passed: " + passed);
    }

    // ---------- SRP: facturación y confirmación separadas de OrderService ----------
    private static void srpScenarios() {
        Order order = new Order("S1", 10000, "REGULAR");

        InvoiceGenerator invoices = new InvoiceGenerator();
        check("SRP invoice format preserved",
                invoices.generateInvoice(order, 9500, 9500)
                        .equals("INVOICE S1 | total cents=9500 | collected cents=9500"));

        OrderNotifier notifier = new OrderNotifier();
        String email = captureOutput(() -> notifier.sendNotification(order));
        check("SRP email confirmation preserved", email.equals("EMAIL: Order confirmed: S1\n"));
    }
}
