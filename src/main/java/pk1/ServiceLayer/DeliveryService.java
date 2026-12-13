package pk1.ServiceLayer;

import pk1.DomainLayer.Driver;
import pk1.DomainLayer.DriverSelectionStrategy;
import pk1.DomainLayer.Order;

import java.util.List;
import java.util.ArrayList;

public class DeliveryService {

    private final NotificationService notificationService;
    private DriverSelectionStrategy strategy;

    public DeliveryService(
            NotificationService notificationService
    ) {
        this.notificationService = notificationService;

        // Default strategy: first eligible driver
        this.strategy = (drivers, order) -> {

            for (Driver driver : drivers) {

                if (canAssignDriver(order, driver)) {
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

    // ================= DRIVER ELIGIBILITY =================

    public boolean canAssignDriver(Order order, Driver driver) {

        if (order == null || driver == null) {
            return false;
        }

        if (!driver.isAvailable()) {
            return false;
        }

        if (order.getStatus() == Order.OrderStatus.DELIVERED
                || order.getStatus() == Order.OrderStatus.CANCELLED) {

            return false;
        }

        double distance = order.getDeliveryDistance();

        if (!Double.isFinite(distance) || distance < 0) {
            return false;
        }

        // Polymorphism: each vehicle has its own rules.
        return driver.canDeliver(order);
    }

    // ================= DRIVER ASSIGNMENT =================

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
                selectDriver(order, availableDrivers);

        if (!canAssignDriver(order, selectedDriver)) {
            return false;
        }

        selectedDriver.setAvailable(false);

        // Driver assignment notification
        if (order.getCustomer() != null
                && notificationService != null) {

            notificationService.sendOrderEmail(
                    order.getCustomer().getEmail(),
                    "Midnight Roast - Driver Assigned",
                    "Your driver "
                            + selectedDriver.getName()
                            + " has been assigned to your order."
            );
        }

        return true;
    }

    // ================= OBSERVER PATTERN =================

    /**
     * Updates the delivery status.
     * Registered observers are notified automatically
     * through Order.setStatus().
     */

    // US3.4
    public void updateDeliveryStatus(
            Order order,
            Order.OrderStatus status
    ) {

        if (order == null) {

            throw new IllegalArgumentException(
                    "Order cannot be null."
            );
        }

        if (status == null) {

            throw new IllegalArgumentException(
                    "Order status cannot be null."
            );
        }

        // Automatically triggers the Observer Pattern.
        order.setStatus(status);
    }

    // ================= DRIVER SELECTION STRATEGY =================

    public Driver selectDriver(
            Order order,
            List<Driver> availableDrivers
    ) {

        if (order == null
                || availableDrivers == null
                || availableDrivers.isEmpty()) {

            return null;
        }

        List<Driver> eligibleDrivers = new ArrayList<>();

        for (Driver driver : availableDrivers) {

            if (canAssignDriver(order, driver)) {
                eligibleDrivers.add(driver);
            }
        }

        if (eligibleDrivers.isEmpty()) {
            return null;
        }

        Driver selectedDriver = strategy.selectDriver(
                eligibleDrivers,
                order
        );

        if (!eligibleDrivers.contains(selectedDriver)
                || !canAssignDriver(order, selectedDriver)) {

            return null;
        }

        return selectedDriver;
    }
}