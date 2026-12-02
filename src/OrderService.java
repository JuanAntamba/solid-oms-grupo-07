public class OrderService {
    private final MemoryOrderRepository repository = new MemoryOrderRepository();
    private final DiscountCalculator discounts = new DiscountCalculator();
    private final NotificationService notifications = new EmailNotification();

    public long processOrder(Order order, Payment payment) {
        long amount = discounts.finalAmount(order);
        long collected;
        if (payment instanceof DeferredPayment) {
            collected = 0; // Current business rule: deferred payment is allowed.
        } else {
            collected = payment.pay(amount);
        }
        repository.save(order);
        System.out.println(generateInvoice(order, amount, collected));
        sendNotification(order);
        return collected;
    }
    public String generateInvoice(Order order, long amount, long collected) {
        return "INVOICE " + order.getId() + " | total cents=" + amount
                + " | collected cents=" + collected;
    }
    public void sendNotification(Order order) {
        notifications.sendEmail("Order confirmed: " + order.getId());
    }
    public Order findOrder(String id) { return repository.find(id); }
}
