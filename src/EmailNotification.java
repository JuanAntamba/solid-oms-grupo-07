public class EmailNotification implements NotificationService {
    public void sendEmail(String message) { System.out.println("EMAIL: " + message); }
    public void sendSMS(String message) { throw new UnsupportedOperationException("SMS unavailable"); }
    public void sendPush(String message) { throw new UnsupportedOperationException("Push unavailable"); }
}
