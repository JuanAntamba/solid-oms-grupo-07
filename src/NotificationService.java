public interface NotificationService {
    void sendEmail(String message);
    void sendSMS(String message);
    void sendPush(String message);
}
