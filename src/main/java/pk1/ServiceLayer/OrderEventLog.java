package pk1.ServiceLayer;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import pk1.DomainLayer.Order;
import pk1.DomainLayer.OrderObserver;
import java.time.LocalTime;

/** Shared in-memory event log for order and driver notifications. */
public final class OrderEventLog {
    private static final ObservableList<String> notifications =
            FXCollections.observableArrayList();
    private static final OrderObserver observer = order -> log(
            "Order #" + order.getOrderId() + " status changed to " + order.getStatus() + ".");

    private OrderEventLog() { }

    public static ObservableList<String> getNotifications() {
        return notifications;
    }

    public static void log(String message) {
        notifications.add(0, LocalTime.now().withNano(0) + "  " + message);
    }

    public static void registerOrderObserver(Order order) {
        if (order != null) {
            order.addObserver(observer);
        }
    }
}
