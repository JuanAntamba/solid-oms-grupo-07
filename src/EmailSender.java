/**
 * Capacidad de enviar mensajes por correo electrónico.
 * Es la única operación que necesita el consumidor de confirmaciones (OrderNotifier).
 * Otros canales (SMS, push) tendrán su propio contrato cuando exista un canal que los soporte.
 */
public interface EmailSender {
    void sendEmail(String message);
}
