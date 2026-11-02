package pk1;

import java.util.List;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

public class DeliveryService {
    private NotificationService notificationService;

    public DeliveryService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // US3.1 & US3.2: اختيار سائق متاح وتعيينه للطلب
    public boolean assignDriverToOrder(Order order, List<Driver> availableDrivers) {
        Driver selectedDriver = null;

        // استراتيجية بسيطة لاختيار أول سائق متاح (Nearest/Fastest Strategy Simulation)
        for (Driver driver : availableDrivers) {
            if (driver.isAvailable()) {
                selectedDriver = driver;
                break;
            }
        }

        if (selectedDriver != null) {
            // تغيير حالة السائق إلى مشغول (US3.1)
            selectedDriver.setAvailable(false);

            // إرسال إشعار للعميل باستخدام الدالة الصحيحة وتمرير 3 معاملات
            notificationService.sendEmailNotification(
                    order.getCustomer().getEmail(),
                    "Midnight Roast - Driver Assigned",
                    "Your driver " + selectedDriver.getName() + " has been assigned to your order."
            );
            return true;
        }

        // إذا لم يوجد أي سائق متاح
        return false;
    }

    // US3.4: تحديث حالة التوصيل وإشعار العميل
    public void updateDeliveryStatus(Order order, Order.OrderStatus status) {
        order.setStatus(status);
        if (status == Order.OrderStatus.OUT_FOR_DELIVERY) {
            notificationService.sendEmailNotification(
                    order.getCustomer().getEmail(),
                    "Midnight Roast - Out for Delivery",
                    "Your order is out for delivery!"
            );
        } else if (status == Order.OrderStatus.DELIVERED) {
            notificationService.sendEmailNotification(
                    order.getCustomer().getEmail(),
                    "Midnight Roast - Order Delivered",
                    "Your order has been delivered. Enjoy your meal!"
            );
        }
    }
}