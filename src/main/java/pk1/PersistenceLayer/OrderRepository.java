package pk1.PersistenceLayer;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import pk1.DomainLayer.Order;

/**
 * In-memory repository responsible for storing orders.
 */
public class OrderRepository {

    private static final ObservableList<Order> orders =
            FXCollections.observableArrayList();

    public ObservableList<Order> findAll() {
        return orders;
    }

    public void save(Order order) {
        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null."
            );
        }

        orders.add(order);
    }

    public Order findById(int orderId) {
        for (Order order : orders) {
            if (order.getOrderId() == orderId) {
                return order;
            }
        }

        return null;
    }

    public boolean delete(Order order) {
        return orders.remove(order);
    }

    public void clear() {
        orders.clear();
    }
}