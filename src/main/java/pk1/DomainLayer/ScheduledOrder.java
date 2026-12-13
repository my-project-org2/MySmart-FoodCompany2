package pk1.DomainLayer;

import java.time.LocalDateTime;

public class ScheduledOrder extends Order {

    private final LocalDateTime scheduledTime;

    public ScheduledOrder(int orderId, Customer customer,
                          Restaurant restaurant, String deliveryAddress,
                          LocalDateTime scheduledTime) {

        super(orderId, customer, restaurant, deliveryAddress);

        this.scheduledTime = scheduledTime;

        validateOrderType();
    }

    @Override
    public String getOrderType() {
        return "Scheduled";
    }

    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

    @Override
    public void validateOrderType() {

        if (scheduledTime == null ||
                !scheduledTime.isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Scheduled delivery time must be in the future."
            );
        }
    }
}