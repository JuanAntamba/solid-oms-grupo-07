/**
 * Responsabilidad única: gestionar la confirmación del pedido al cliente.
 * Un cambio en el mensaje de confirmación solo afecta a esta clase.
 */
public class OrderNotifier {
    private final NotificationService notifications = new EmailNotification();

    public void sendNotification(Order order) {
        notifications.sendEmail("Order confirmed: " + order.getId());
    }
}
