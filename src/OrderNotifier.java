/**
 * Responsabilidad única: gestionar la confirmación del pedido al cliente.
 * Un cambio en el mensaje de confirmación solo afecta a esta clase.
 * Depende únicamente de la capacidad que utiliza (EmailSender) y recibe
 * el canal concreto desde el exterior.
 */
public class OrderNotifier {
    private final EmailSender emailSender;

    public OrderNotifier(EmailSender emailSender) {
        if (emailSender == null) throw new IllegalArgumentException("Missing email sender");
        this.emailSender = emailSender;
    }

    public void sendNotification(Order order) {
        emailSender.sendEmail("Order confirmed: " + order.getId());
    }
}
