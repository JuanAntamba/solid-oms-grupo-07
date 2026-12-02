/**
 * Coordina el procesamiento de pedidos: calcula el importe, cobra y almacena.
 * Delega la generación de facturas a InvoiceGenerator y la confirmación a OrderNotifier.
 */
public class OrderService {
    private final MemoryOrderRepository repository = new MemoryOrderRepository();
    private final DiscountCalculator discounts = new DiscountCalculator();
    private final InvoiceGenerator invoices = new InvoiceGenerator();
    private final OrderNotifier notifier = new OrderNotifier();

    public long processOrder(Order order, Payment payment) {
        long amount = discounts.finalAmount(order);
        long collected;
        if (payment instanceof DeferredPayment) {
            collected = 0; // Current business rule: deferred payment is allowed.
        } else {
            collected = payment.pay(amount);
        }
        repository.save(order);
        System.out.println(invoices.generateInvoice(order, amount, collected));
        notifier.sendNotification(order);
        return collected;
    }

    public Order findOrder(String id) { return repository.find(id); }
}
