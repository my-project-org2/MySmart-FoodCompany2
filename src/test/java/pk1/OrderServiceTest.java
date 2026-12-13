
package pk1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pk1.DomainLayer.*;
import pk1.ServiceLayer.OrderService;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class OrderServiceTest {

    private OrderService orderService;
    private Customer customer;
    private Restaurant restaurant;
    private MenuItem itemAvailable;
    private MenuItem itemUnavailable;

    @BeforeEach
    public void setUp() {
        orderService = new OrderService(null, org.mockito.Mockito.mock(pk1.ServiceLayer.NotificationService.class));
        customer = new Customer(1, "Noor", "noor@example.com", "Nablus Main St.");
        itemAvailable = new MenuItem(101, "Burger", 25.0, true);
        itemUnavailable = new MenuItem(102, "Pizza", 30.0, false);

        restaurant = new Restaurant(1, "Roast Burger", true, new ArrayList<>());
    }

    @Test
    public void testPlaceValidOrder() {
        Order order = orderService.placeOrder(1, customer, restaurant, "Nablus Main St.");

        orderService.addItemToOrder(order, itemAvailable, 2);

        orderService.confirmOrder(order, new ArrayList<Driver>());

        assertEquals(Order.OrderStatus.CONFIRMED, order.getStatus());
        assertEquals(50.0, order.calculateTotal());
    }

    @Test
    public void testRejectUnavailableItem() {
        Order order = orderService.placeOrder(1, customer, restaurant, "Nablus Main St.");

        assertThrows(IllegalArgumentException.class, () -> {
            orderService.addItemToOrder(order, itemUnavailable, 1);
        });
    }

    @Test
    public void testCancelPendingOrderSuccess() {
        Order order = orderService.placeOrder(1, customer, restaurant, "Nablus Main St.");

        boolean cancelled = orderService.cancelOrder(order);

        assertTrue(cancelled);
        assertEquals(Order.OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    public void testCancelPreparingOrderFails() {
        Order order = orderService.placeOrder(1, customer, restaurant, "Nablus Main St.");

        order.setStatus(Order.OrderStatus.CONFIRMED);
        order.setStatus(Order.OrderStatus.PREPARING);

        boolean cancelled = orderService.cancelOrder(order);

        assertFalse(cancelled);
        assertEquals(Order.OrderStatus.PREPARING, order.getStatus());
    }
}
