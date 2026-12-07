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

    /** Construye OrderService con el repositorio indicado y la confirmación por correo. */
    private static OrderService newService(OrderRepository repository) {
        return new OrderService(repository, new OrderNotifier(new EmailNotification()));
    }

    public static void main(String[] args) {
        srpScenarios();
        ocpScenarios();
        vipScenarios();
        lspScenarios();
        ispScenarios();
        dipScenarios();
        integralScenarios();
        System.out.println("Passed: " + passed);
    }

    // ---------- SRP: facturación y confirmación separadas de OrderService ----------
    private static void srpScenarios() {
        Order order = new Order("S1", 10000, "REGULAR");

        InvoiceGenerator invoices = new InvoiceGenerator();
        check("SRP invoice format preserved",
                invoices.generateInvoice(order, 9500, 9500)
                        .equals("INVOICE S1 | total cents=9500 | collected cents=9500"));

        OrderNotifier notifier = new OrderNotifier(new EmailNotification());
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

        OrderService service = newService(new MemoryOrderRepository());
        long[] collected = new long[1];
        String output = captureOutput(() ->
                collected[0] = service.processOrder(vip, new CreditCardPayment()));
        check("VIP order collected with discount", collected[0] == 8000);
        check("VIP invoice shows discounted total",
                output.contains("INVOICE V1 | total cents=8000 | collected cents=8000"));
    }

    // ---------- LSP: ambas modalidades cumplen el mismo contrato de Payment ----------
    private static void lspScenarios() {
        Payment[] payments = { new CreditCardPayment(), new DeferredPayment() };
        for (Payment payment : payments) {
            long collected = payment.pay(10000);
            check("LSP contract 0 <= collected <= amount: " + payment.getClass().getSimpleName(),
                    collected >= 0 && collected <= 10000);
        }

        // Escenarios de la guía: pedido sin descuento (OTHER) de 10000 centavos.
        OrderService service = newService(new MemoryOrderRepository());
        Order immediate = new Order("L1", 10000, "OTHER");
        Order deferred = new Order("L2", 10000, "OTHER");
        long[] collected = new long[2];
        String output = captureOutput(() -> {
            collected[0] = service.processOrder(immediate, new CreditCardPayment());
            collected[1] = service.processOrder(deferred, new DeferredPayment());
        });
        check("LSP CreditCardPayment 10000 -> collects 10000", collected[0] == 10000);
        check("LSP DeferredPayment 10000 -> collects 0", collected[1] == 0);
        check("LSP both orders stored",
                service.findOrder("L1") == immediate && service.findOrder("L2") == deferred);
        check("LSP both orders invoiced and confirmed", output.equals(
                "INVOICE L1 | total cents=10000 | collected cents=10000\n"
                + "EMAIL: Order confirmed: L1\n"
                + "INVOICE L2 | total cents=10000 | collected cents=0\n"
                + "EMAIL: Order confirmed: L2\n"));

        // Una modalidad nueva que respeta el contrato funciona sin modificar OrderService.
        Payment halfNow = new Payment() {
            public long pay(long amountCents) { return amountCents / 2; }
        };
        long[] partial = new long[1];
        captureOutput(() -> partial[0] = newService(new MemoryOrderRepository())
                .processOrder(new Order("L3", 10000, "OTHER"), halfNow));
        check("LSP new payment type needs no special handling", partial[0] == 5000);
    }

    // ---------- ISP: contratos de notificación específicos ----------
    private static boolean declaresMethod(Class<?> type, String name) {
        for (java.lang.reflect.Method method : type.getMethods()) {
            if (method.getName().equals(name)) return true;
        }
        return false;
    }

    private static void ispScenarios() {
        check("ISP EmailNotification offers email", new EmailNotification() instanceof EmailSender);
        check("ISP EmailNotification exposes no unsupported SMS",
                !declaresMethod(EmailNotification.class, "sendSMS"));
        check("ISP EmailNotification exposes no unsupported push",
                !declaresMethod(EmailNotification.class, "sendPush"));

        boolean onlyEmailSender = true;
        for (java.lang.reflect.Field field : OrderNotifier.class.getDeclaredFields()) {
            if (!field.getType().equals(EmailSender.class)) onlyEmailSender = false;
        }
        check("ISP OrderNotifier depends only on EmailSender", onlyEmailSender);

        // Escenarios de la guía: A01 REGULAR inmediato, A02 PREMIUM diferido, A03 VIP.
        OrderService service = newService(new MemoryOrderRepository());
        long[] collected = new long[3];
        String output = captureOutput(() -> {
            collected[0] = service.processOrder(new Order("A01", 10000, "REGULAR"), new CreditCardPayment());
            collected[1] = service.processOrder(new Order("A02", 20000, "PREMIUM"), new DeferredPayment());
            collected[2] = service.processOrder(new Order("A03", 10000, "VIP"), new CreditCardPayment());
        });
        check("ISP A01 REGULAR immediate: discount and collection", collected[0] == 9500);
        check("ISP A02 PREMIUM deferred: no immediate collection", collected[1] == 0);
        check("ISP A03 VIP: 20% discount", collected[2] == 8000);
        check("ISP invoices and email confirmations preserved", output.equals(
                "INVOICE A01 | total cents=9500 | collected cents=9500\n"
                + "EMAIL: Order confirmed: A01\n"
                + "INVOICE A02 | total cents=18000 | collected cents=0\n"
                + "EMAIL: Order confirmed: A02\n"
                + "INVOICE A03 | total cents=8000 | collected cents=8000\n"
                + "EMAIL: Order confirmed: A03\n"));
    }

    // ---------- DIP: OrderService depende de OrderRepository y la recibe desde el exterior ----------
    private static void dipScenarios() {
        OrderRepository[] repositories = { new MemoryOrderRepository(), new ListOrderRepository() };
        for (OrderRepository repository : repositories) {
            String name = repository.getClass().getSimpleName();
            OrderService service = newService(repository);
            Order regular = new Order("D1", 10000, "REGULAR");
            Order deferred = new Order("D2", 20000, "PREMIUM");
            long[] collected = new long[2];
            String output = captureOutput(() -> {
                collected[0] = service.processOrder(regular, new CreditCardPayment());
                collected[1] = service.processOrder(deferred, new DeferredPayment());
            });
            check("DIP " + name + ": immediate payment 9500", collected[0] == 9500);
            check("DIP " + name + ": deferred payment 0", collected[1] == 0);
            check("DIP " + name + ": regular order stored and found", service.findOrder("D1") == regular);
            check("DIP " + name + ": deferred order stored and found", service.findOrder("D2") == deferred);
            check("DIP " + name + ": unknown order returns null", service.findOrder("missing") == null);
            check("DIP " + name + ": invoices and confirmations preserved", output.equals(
                    "INVOICE D1 | total cents=9500 | collected cents=9500\n"
                    + "EMAIL: Order confirmed: D1\n"
                    + "INVOICE D2 | total cents=18000 | collected cents=0\n"
                    + "EMAIL: Order confirmed: D2\n"));
        }

        // Garantía del contrato: guardar el mismo id reemplaza el pedido, igual que el repositorio original.
        Order first = new Order("D3", 10000, "REGULAR");
        Order replacement = new Order("D3", 30000, "VIP");
        for (OrderRepository repository : new OrderRepository[] {
                new MemoryOrderRepository(), new ListOrderRepository() }) {
            repository.save(first);
            repository.save(replacement);
            check("DIP " + repository.getClass().getSimpleName() + ": same id replaces order",
                    repository.find("D3") == replacement);
        }

        // Doble de prueba: se verifica la confirmación sin un canal real de correo.
        StringBuilder sent = new StringBuilder();
        OrderService isolated = new OrderService(new ListOrderRepository(),
                new OrderNotifier(message -> sent.append(message)));
        captureOutput(() -> isolated.processOrder(new Order("D4", 10000, "VIP"), new CreditCardPayment()));
        check("DIP fake email sender receives confirmation", sent.toString().equals("Order confirmed: D4"));
    }

    // ---------- Verificación integral: tipos de cliente × modalidades de pago × repositorios ----------
    // Cada combinación comprueba en conjunto el descuento (OCP), el cobro (LSP), el almacenamiento
    // y la consulta (DIP) y la factura y la confirmación (SRP e ISP).
    private static void integralScenarios() {
        String[] customerTypes = { "REGULAR", "PREMIUM", "OTHER", "VIP" };
        long[] expectedTotals = { 9500, 9000, 10000, 8000 };
        Payment[] payments = { new CreditCardPayment(), new DeferredPayment() };
        boolean[] collectsNow = { true, false };
        OrderRepository[] repositories = { new MemoryOrderRepository(), new ListOrderRepository() };

        int sequence = 0;
        for (OrderRepository repository : repositories) {
            OrderService service = newService(repository);
            for (int t = 0; t < customerTypes.length; t++) {
                for (int p = 0; p < payments.length; p++) {
                    String id = "I" + (++sequence);
                    Order order = new Order(id, 10000, customerTypes[t]);
                    Payment payment = payments[p];
                    long total = expectedTotals[t];
                    long expectedCollected = collectsNow[p] ? total : 0;

                    long[] collected = new long[1];
                    String output = captureOutput(() ->
                            collected[0] = service.processOrder(order, payment));

                    check("INTEGRAL " + repository.getClass().getSimpleName() + " | "
                                    + customerTypes[t] + " | " + payment.getClass().getSimpleName()
                                    + ": total " + total + ", collected " + expectedCollected,
                            collected[0] == expectedCollected
                                    && service.findOrder(id) == order
                                    && output.equals("INVOICE " + id + " | total cents=" + total
                                            + " | collected cents=" + expectedCollected + "\n"
                                            + "EMAIL: Order confirmed: " + id + "\n"));
                }
            }
        }
    }
}
