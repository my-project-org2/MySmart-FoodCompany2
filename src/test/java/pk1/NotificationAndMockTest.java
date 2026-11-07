
package pk1;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NotificationAndMockTest {

    @Test
    public void testNotificationServiceCreation() {

        NotificationService service = new NotificationService();

        assertNotNull(
                service,
                "NotificationService should be created successfully"
        );
    }

    @Test
    public void testPaymentServiceCreation() {

        PaymentService service = new PaymentService();

        assertNotNull(
                service,
                "PaymentService should be created successfully"
        );
    }
}
