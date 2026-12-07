/**
 * Coordina el procesamiento de pedidos: calcula el importe, cobra y almacena.
 * Delega la generación de facturas a InvoiceGenerator y la confirmación a OrderNotifier.
 * Depende de la abstracción OrderRepository y recibe sus dependencias sustituibles
 * (almacenamiento y confirmación) desde el exterior, mediante el constructor.
 */
public class OrderService {
    private final OrderRepository repository;
    private final OrderNotifier notifier;
    private final DiscountCalculator discounts = new DiscountCalculator();
    private final InvoiceGenerator invoices = new InvoiceGenerator();

    public OrderService(OrderRepository repository, OrderNotifier notifier) {
        if (repository == null || notifier == null)
            throw new IllegalArgumentException("Missing dependency");
        this.repository = repository;
        this.notifier = notifier;
    }

    public long processOrder(Order order, Payment payment) {
        long amount = discounts.finalAmount(order);
        long collected = payment.pay(amount);
        repository.save(order);
        System.out.println(invoices.generateInvoice(order, amount, collected));
        notifier.sendNotification(order);
        return collected;
    }

    public Order findOrder(String id) { return repository.find(id); }
}
