package pk1;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class NotificationAndMockTest {

    @Test
    public void testNotificationServiceMocking() {
        // إنشاء Mock لخدمة الإشعارات
        NotificationService mockNotificationService = Mockito.mock(NotificationService.class);

        // محاكاة إرسال إشعار لتغيير حالة الطلب
        mockNotificationService.sendNotification("Order #1 is Out for Delivery");

        // التحقق من استدعاء الدالة
        verify(mockNotificationService, times(1)).sendNotification("Order #1 is Out for Delivery");
    }

    @Test
    public void testPaymentServiceMocking() {
        // إنشاء Mock لخدمة الدفع ومعامل الطلب
        PaymentService mockPaymentService = Mockito.mock(PaymentService.class);
        Order mockOrder = Mockito.mock(Order.class);

        // تمرير المعاملين (Order و double) بناءً على تصميم دالتكِ
        when(mockPaymentService.processCashPayment(eq(mockOrder), eq(100.0))).thenReturn(true);

        boolean paymentResult = mockPaymentService.processCashPayment(mockOrder, 100.0);
        assertTrue(paymentResult, "Cash payment should be processed successfully");

        // التحقق من الاستدعاء بمعاملين اثنين
        verify(mockPaymentService, times(1)).processCashPayment(mockOrder, 100.0);
    }
}