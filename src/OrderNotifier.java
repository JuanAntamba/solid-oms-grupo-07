/**
 * Responsabilidad única: gestionar la confirmación del pedido al cliente.
 * Un cambio en el mensaje de confirmación solo afecta a esta clase.
 * Depende únicamente de la capacidad que utiliza: enviar correos (EmailSender).
 */
public class OrderNotifier {
    private final EmailSender emailSender = new EmailNotification();

    public void sendNotification(Order order) {
        emailSender.sendEmail("Order confirmed: " + order.getId());
    }
}
