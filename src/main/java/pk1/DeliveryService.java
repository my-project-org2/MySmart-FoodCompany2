
package pk1;

import java.util.List;

public class DeliveryService {

    private final NotificationService notificationService;

    public DeliveryService(
            NotificationService notificationService
    ) {
        this.notificationService = notificationService;
    }

    // US3.1 & US3.2:
    // Assign the first available driver to an order.
    public boolean assignDriverToOrder(
            Order order,
            List<Driver> availableDrivers
    ) {
        Driver selectedDriver = null;

        for (Driver driver : availableDrivers) {
            if (driver.isAvailable()) {
                selectedDriver = driver;
                break;
            }
        }

        if (selectedDriver != null) {
            selectedDriver.setAvailable(false);

            notificationService.sendOrderEmail(
                    order.getCustomer().getEmail(),
                    "Midnight Roast - Driver Assigned",
                    "Your driver "
                            + selectedDriver.getName()
                            + " has been assigned to your order."
            );

            return true;
        }

        return false;
    }

    // US3.4:
    // Update order status and notify the customer.
    public void updateDeliveryStatus(
            Order order,
            Order.OrderStatus status
    ) {
        order.setStatus(status);

        if (status == Order.OrderStatus.OUT_FOR_DELIVERY) {

            notificationService.sendOrderEmail(
                    order.getCustomer().getEmail(),
                    "Midnight Roast - Out for Delivery",
                    "Your order is out for delivery!"
            );

        } else if (status == Order.OrderStatus.DELIVERED) {

            notificationService.sendOrderEmail(
                    order.getCustomer().getEmail(),
                    "Midnight Roast - Order Delivered",
                    "Your order has been delivered. Enjoy your meal!"
            );
        }
    }
}
