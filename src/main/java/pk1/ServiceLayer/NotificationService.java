
package pk1.ServiceLayer;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

public class NotificationService {

    private static final String SENDER_EMAIL =
            "midnight.roast.delivery@gmail.com";

    // Set the Gmail App Password as an environment variable.
    private static final String APP_PASSWORD =
            System.getenv("GMAIL_APP_PASSWORD");

    public boolean sendNotification(String messageBody) {
        return sendOrderEmail(
                SENDER_EMAIL,
                "Order Notification",
                messageBody
        );
    }

    // Non-static method: can be mocked with Mockito.
    public boolean sendOrderEmail(
            String recipientEmail,
            String subject,
            String body
    ) {
        return sendEmailNotification(
                recipientEmail,
                subject,
                body
        );
    }

    // Real Gmail email sender.
    // Kept static for compatibility with existing project code.
    public static boolean sendEmailNotification(
            String recipientEmail,
            String subject,
            String body
    ) {
        if (APP_PASSWORD == null || APP_PASSWORD.isBlank()) {
            System.err.println(
                    "GMAIL_APP_PASSWORD environment variable is missing."
            );
            return false;
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        // Prevent indefinite network waits.
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "10000");
        props.put("mail.smtp.writetimeout", "10000");

        Session session = Session.getInstance(
                props,
                new Authenticator() {
                    @Override
                    protected PasswordAuthentication
                    getPasswordAuthentication() {
                        return new PasswordAuthentication(
                                SENDER_EMAIL,
                                APP_PASSWORD
                        );
                    }
                }
        );

        try {
            Message message = new MimeMessage(session);

            message.setFrom(
                    new InternetAddress(
                            SENDER_EMAIL,
                            "Midnight Roast Delivery"
                    )
            );

            message.setRecipient(
                    Message.RecipientType.TO,
                    new InternetAddress(recipientEmail)
            );

            message.setSubject(subject);
            message.setText(body);

            Transport.send(message);

            System.out.println(
                    "Email sent successfully to: "
                            + recipientEmail
            );

            return true;

        } catch (Exception e) {
            System.err.println(
                    "Failed to send email: " + e.getMessage()
            );
            return false;
        }
    }
}
