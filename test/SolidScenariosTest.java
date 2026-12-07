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
        ocpScenarios();
        vipScenarios();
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

    // ---------- OCP: políticas de descuento extensibles ----------
    private static void ocpScenarios() {
        DiscountCalculator calculator = new DiscountCalculator();
        check("OCP REGULAR $100 -> $95",
                calculator.finalAmount(new Order("O1", 10000, "REGULAR")) == 9500);
        check("OCP PREMIUM $100 -> $90",
                calculator.finalAmount(new Order("O2", 10000, "PREMIUM")) == 9000);
        check("OCP OTHER $100 -> $100",
                calculator.finalAmount(new Order("O3", 10000, "OTHER")) == 10000);

        // Una política nueva (solo de prueba) se agrega sin modificar DiscountCalculator.
        java.util.List<DiscountPolicy> policies =
                new java.util.ArrayList<>(DiscountPolicies.registered());
        policies.add(new DiscountPolicy() {
            public boolean appliesTo(Order order) { return "STUDENT".equals(order.getCustomerType()); }
            public int percentage() { return 15; }
        });
        DiscountCalculator extended = new DiscountCalculator(policies);
        check("OCP new policy added without modifying calculator",
                extended.finalAmount(new Order("O4", 10000, "STUDENT")) == 8500);
        check("OCP existing policies unaffected by extension",
                extended.finalAmount(new Order("O5", 10000, "REGULAR")) == 9500);
    }

    // ---------- OCP (etapa B): descuento VIP del 20 % ----------
    private static void vipScenarios() {
        Order vip = new Order("V1", 10000, "VIP");
        check("VIP $100 -> $80 (10000 -> 8000 cents)",
                new DiscountCalculator().finalAmount(vip) == 8000);

        OrderService service = new OrderService();
        long[] collected = new long[1];
        String output = captureOutput(() ->
                collected[0] = service.processOrder(vip, new CreditCardPayment()));
        check("VIP order collected with discount", collected[0] == 8000);
        check("VIP invoice shows discounted total",
                output.contains("INVOICE V1 | total cents=8000 | collected cents=8000"));
    }
}
