public class OrderManagementTest {
    private static int passed;
    private static void check(String name, boolean condition) {
        if (!condition) throw new AssertionError(name);
        passed++;
        System.out.println("PASS: " + name);
    }
    public static void main(String[] args) {
        DiscountCalculator calculator = new DiscountCalculator();
        Order regular = new Order("T1", 10000, "REGULAR");
        Order premium = new Order("T2", 20000, "PREMIUM");
        check("Regular discount", calculator.finalAmount(regular) == 9500);
        check("Premium discount", calculator.finalAmount(premium) == 18000);
        check("No discount", calculator.finalAmount(new Order("T3", 10000, "OTHER")) == 10000);
        // Inicialización adaptada a la inyección de dependencias (DIP); las comprobaciones no cambian.
        OrderService service = new OrderService(new MemoryOrderRepository(),
                new OrderNotifier(new EmailNotification()));
        check("Immediate payment", service.processOrder(regular, new CreditCardPayment()) == 9500);
        check("Deferred payment", service.processOrder(premium, new DeferredPayment()) == 0);
        check("Stored regular order", service.findOrder("T1") == regular);
        check("Stored deferred order", service.findOrder("T2") == premium);
        check("Unknown order", service.findOrder("missing") == null);
        System.out.println("Passed: " + passed);
    }
}
