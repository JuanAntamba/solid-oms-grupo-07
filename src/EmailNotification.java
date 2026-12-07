/** Canal de correo electrónico: implementa únicamente la capacidad que realmente ofrece. */
public class EmailNotification implements EmailSender {
    public void sendEmail(String message) { System.out.println("EMAIL: " + message); }
}
