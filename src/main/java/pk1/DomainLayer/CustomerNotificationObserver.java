package pk1.DomainLayer;

import pk1.ServiceLayer.NotificationService;

public class CustomerNotificationObserver
        implements OrderObserver {

    private final NotificationService notificationService;

    public CustomerNotificationObserver(
            NotificationService notificationService) {

        this.notificationService = notificationService;
    }

    @Override
    public void update(Order order) {

        if (order == null || order.getCustomer() == null) {
            return;
        }

        String subject =
                "Smart Food Delivery - Order Update";

        String message =
                "Your order #" + order.getOrderId()
                        + " status has changed to: "
                        + order.getStatus();

        notificationService.sendOrderEmail(
                order.getCustomer().getEmail(),
                subject,
                message
        );
    }
}