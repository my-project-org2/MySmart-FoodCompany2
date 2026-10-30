package pk1;

public class NotificationService {

    // US3.3 & US3.4: إرسال إشعارات للعميل أو السائق
    public void sendNotification(String recipient, String message) {
        System.out.println("NOTIFICATION to [" + recipient + "]: " + message);
    }
}