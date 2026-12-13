
package pk1;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pk1.DomainLayer.Order;
import pk1.PresentationLayer.ManagerDashboard;
import pk1.ServiceLayer.OrderService;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ManagerDashboardDeliveryTest {

    private Map<Integer, Integer> assignments;
    private Map<Integer, Integer> originalAssignments;

    private List<ManagerDashboard.ManagedDriver> originalDrivers;
    private List<Order> originalOrders;
    private List<String> originalNotifications;

    private ManagerDashboard.ManagedDriver driver;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() throws Exception {

        Field field = ManagerDashboard.class
                .getDeclaredField("assignedDrivers");

        field.setAccessible(true);

        assignments = (Map<Integer, Integer>) field.get(null);

        originalAssignments = new LinkedHashMap<>(assignments);

        originalDrivers = new ArrayList<>(
                ManagerDashboard.getManagedDrivers()
        );

        originalOrders = new ArrayList<>(
                OrderService.allOrders
        );

        originalNotifications = new ArrayList<>(
                ManagerDashboard.getDriverNotifications()
        );

        assignments.clear();
        ManagerDashboard.getManagedDrivers().clear();
        OrderService.allOrders.clear();
        ManagerDashboard.getDriverNotifications().clear();

        driver = new ManagerDashboard.ManagedDriver(
                101,
                "Ahmad",
                "0599999999",
                "Car",
                "BUSY",
                2.5,
                10.0
        );

        ManagerDashboard.getManagedDrivers().add(driver);
    }

    private Order mockOrder(
            int id,
            Order.OrderStatus status) {

        Order order = mock(Order.class);

        when(order.getOrderId()).thenReturn(id);
        when(order.getStatus()).thenReturn(status);
        doAnswer(inv -> {
            when(order.getStatus()).thenReturn(inv.getArgument(0, Order.OrderStatus.class));
            return null;
        }).when(order).setStatus(any(Order.OrderStatus.class));

        return order;
    }

    @AfterEach
    void tearDown() {

        assignments.clear();
        assignments.putAll(originalAssignments);

        ManagerDashboard.getManagedDrivers().setAll(
                originalDrivers
        );

        OrderService.allOrders.setAll(originalOrders);

        ManagerDashboard.getDriverNotifications().setAll(
                originalNotifications
        );
    }

    @Test
    void shouldReturnFalseForNullUsername() {

        boolean result =
                ManagerDashboard.completeDriverDelivery(
                        null, 1001
                );

        assertFalse(result);
    }

    @Test
    void shouldReturnFalseForUnknownDriver() {

        boolean result =
                ManagerDashboard.completeDriverDelivery(
                        "Unknown", 1001
                );

        assertFalse(result);
    }

    @Test
    void shouldReturnFalseWhenNoDriverAssigned() {

        boolean result =
                ManagerDashboard.completeDriverDelivery(
                        "Ahmad", 1001
                );

        assertFalse(result);
    }

    @Test
    void shouldReturnFalseWhenAssignedToAnotherDriver() {

        assignments.put(1001, 999);

        boolean result =
                ManagerDashboard.completeDriverDelivery(
                        "Ahmad", 1001
                );

        assertFalse(result);
        assertEquals(999, assignments.get(1001));
    }

    @Test
    void shouldReturnFalseForAlreadyDeliveredOrder() {

        Order order = mockOrder(
                1001,
                Order.OrderStatus.DELIVERED
        );

        OrderService.allOrders.add(order);
        assignments.put(1001, 101);

        boolean result =
                ManagerDashboard.completeDriverDelivery(
                        "Ahmad", 1001
                );

        assertFalse(result);

        verify(order, never()).setStatus(
                Order.OrderStatus.DELIVERED
        );

        assertEquals(101, assignments.get(1001));
    }

    @Test
    void shouldReturnFalseForCancelledOrder() {

        Order order = mockOrder(
                1001,
                Order.OrderStatus.CANCELLED
        );

        OrderService.allOrders.add(order);
        assignments.put(1001, 101);

        boolean result =
                ManagerDashboard.completeDriverDelivery(
                        "Ahmad", 1001
                );

        assertFalse(result);

        verify(order, never()).setStatus(
                Order.OrderStatus.DELIVERED
        );

        assertTrue(assignments.containsKey(1001));
    }

    @Test
    void shouldReturnFalseWhenOrderDoesNotExist() {

        assignments.put(1001, 101);

        boolean result =
                ManagerDashboard.completeDriverDelivery(
                        "Ahmad", 1001
                );

        assertFalse(result);
        assertTrue(assignments.containsKey(1001));
    }

    @Test
    void shouldCompleteDeliverySuccessfully() {

        Order order = mockOrder(
                1001,
                Order.OrderStatus.OUT_FOR_DELIVERY
        );

        OrderService.allOrders.add(order);
        assignments.put(1001, 101);

        boolean result =
                ManagerDashboard.completeDriverDelivery(
                        "Ahmad", 1001
                );

        assertTrue(result);

        verify(order).setStatus(
                Order.OrderStatus.DELIVERED
        );

        assertFalse(assignments.containsKey(1001));

        assertEquals(
                "AVAILABLE",
                driver.getStatus()
        );

        assertTrue(
                ManagerDashboard.getDriverNotifications()
                        .stream()
                        .anyMatch(message ->
                                message.contains("1001")
                                        && message.contains("Ahmad"))
        );
    }

    @Test
    void shouldKeepDriverBusyWhenAnotherOrderAssigned() {

        Order order = mockOrder(
                1001,
                Order.OrderStatus.OUT_FOR_DELIVERY
        );

        OrderService.allOrders.add(order);

        assignments.put(1001, 101);
        assignments.put(1002, 101);

        boolean result =
                ManagerDashboard.completeDriverDelivery(
                        "Ahmad", 1001
                );

        assertTrue(result);

        verify(order).setStatus(
                Order.OrderStatus.DELIVERED
        );

        assertFalse(assignments.containsKey(1001));
        assertEquals(101, assignments.get(1002));

        assertEquals("BUSY", driver.getStatus());
    }

    @Test
    void shouldMatchDriverNameIgnoringCaseAndSpaces() {

        Order order = mockOrder(
                1001,
                Order.OrderStatus.OUT_FOR_DELIVERY
        );

        OrderService.allOrders.add(order);
        assignments.put(1001, 101);

        boolean result =
                ManagerDashboard.completeDriverDelivery(
                        "  aHmAd  ", 1001
                );

        assertTrue(result);

        verify(order).setStatus(
                Order.OrderStatus.DELIVERED
        );
    }
}
