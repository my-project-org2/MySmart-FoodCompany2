package pk1;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

public class NotificationService {

    private static final String SENDER_EMAIL = "midnight.roast.delivery@gmail.com";
    private static final String APP_PASSWORD = "vxzh mcih xfwz pezg";

    /**
     * دالة غير استاتيكية لكي يتم عمل Mock لها بسهولة في اختبارات الـ Mockito (US3.3, US3.4)
     */
    public boolean sendNotification(String messageBody) {
        return sendEmailNotification(SENDER_EMAIL, "Order Notification", messageBody);
    }

    /**
     * الدالة الفعلية لإرسال الإيميلات عبر سيرفر Gmail
     */
    public static boolean sendEmailNotification(String recipientEmail, String subject, String body) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, APP_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SENDER_EMAIL, "Midnight Roast Delivery"));
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(recipientEmail));
            message.setSubject(subject);
            message.setText(body);

            Transport.send(message);
            System.out.println("Email sent successfully to: " + recipientEmail);
            return true;

        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}