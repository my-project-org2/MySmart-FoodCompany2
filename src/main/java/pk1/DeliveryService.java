package pk1;

import java.util.List;

public class DeliveryService {

    private final NotificationService notificationService;
    private DriverSelectionStrategy strategy;

    public DeliveryService(
            NotificationService notificationService
    ) {
        this.notificationService = notificationService;

        // Default strategy: first available driver
        this.strategy = (drivers, order) -> {
            for (Driver driver : drivers) {
                if (driver != null && driver.isAvailable()) {
                    return driver;
                }
            }
            return null;
        };
    }

    public DeliveryService(
            NotificationService notificationService,
            DriverSelectionStrategy strategy
    ) {
        this(notificationService);
        setStrategy(strategy);
    }

    public void setStrategy(DriverSelectionStrategy strategy) {
        if (strategy != null) {
            this.strategy = strategy;
        }
    }

    // US3.1 & US3.2
    public boolean assignDriverToOrder(
            Order order,
            List<Driver> availableDrivers
    ) {

        if (order == null || availableDrivers == null
                || availableDrivers.isEmpty()) {
            return false;
        }

        Driver selectedDriver =
                strategy.selectDriver(availableDrivers, order);

        if (selectedDriver != null
                && selectedDriver.isAvailable()) {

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

    // US3.4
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
    public Driver selectDriver(
            Order order,
            List<Driver> availableDrivers
    ) {
        if (availableDrivers == null
                || availableDrivers.isEmpty()) {
            return null;
        }

        return strategy.selectDriver(availableDrivers, order);
    }
}