package pk1;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pk1.DomainLayer.Order;
import pk1.PresentationLayer.ManagerDashboard;
import pk1.ServiceLayer.OrderService;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ManagerDashboardCoverageExtraTest {

    private Map<String, Boolean> savedRestaurants;
    private boolean savedOpen;
    private List<ManagerDashboard.MealItem> savedMeals;
    private List<ManagerDashboard.ManagedDriver> savedDrivers;
    private List<String> savedNotifications;
    private List<Order> savedOrders;
    private Map<Integer, Integer> savedAssignments;
    private int savedNextId;

    @SuppressWarnings("unchecked")
    private static Map<Integer, Integer> assignments() throws Exception {
        Field field = ManagerDashboard.class.getDeclaredField("assignedDrivers");
        field.setAccessible(true);
        return (Map<Integer, Integer>) field.get(null);
    }

    @BeforeEach
    void saveState() throws Exception {
        savedRestaurants = new LinkedHashMap<>(ManagerDashboard.restaurantStatuses);
        savedOpen = ManagerDashboard.isRestaurantCurrentlyOpen;
        savedMeals = new ArrayList<>(ManagerDashboard.customMenuItems);
        savedDrivers = new ArrayList<>(ManagerDashboard.getManagedDrivers());
        savedNotifications = new ArrayList<>(ManagerDashboard.getDriverNotifications());
        savedOrders = new ArrayList<>(OrderService.allOrders);
        savedAssignments = new LinkedHashMap<>(assignments());
        Field nextId = ManagerDashboard.class.getDeclaredField("nextDriverId");
        nextId.setAccessible(true);
        savedNextId = nextId.getInt(null);
    }

    @AfterEach
    void restoreState() throws Exception {
        ManagerDashboard.restaurantStatuses.clear();
        ManagerDashboard.restaurantStatuses.putAll(savedRestaurants);
        ManagerDashboard.isRestaurantCurrentlyOpen = savedOpen;
        ManagerDashboard.customMenuItems.setAll(savedMeals);
        ManagerDashboard.getManagedDrivers().setAll(savedDrivers);
        ManagerDashboard.getDriverNotifications().setAll(savedNotifications);
        OrderService.allOrders.setAll(savedOrders);
        assignments().clear();
        assignments().putAll(savedAssignments);
        Field nextId = ManagerDashboard.class.getDeclaredField("nextDriverId");
        nextId.setAccessible(true);
        nextId.setInt(null, savedNextId);
    }

    @Test
    void restaurantStatusCanBeChangedAndUnknownRestaurantIsRejected() {
        assertFalse(ManagerDashboard.isRestaurantOpen("Unknown Restaurant"));
        ManagerDashboard.setRestaurantOpen("Burger House", false);
        assertFalse(ManagerDashboard.isRestaurantOpen("Burger House"));
        ManagerDashboard.setRestaurantOpen("Burger House", true);
        assertTrue(ManagerDashboard.isRestaurantOpen("Burger House"));
        int count = ManagerDashboard.restaurantStatuses.size();
        ManagerDashboard.setRestaurantOpen("Unknown Restaurant", true);
        assertEquals(count, ManagerDashboard.restaurantStatuses.size());
    }

    @Test
    void globalRestaurantFlagReflectsWhetherAnyRestaurantIsOpen() {
        for (String name : new ArrayList<>(ManagerDashboard.restaurantStatuses.keySet())) {
            ManagerDashboard.setRestaurantOpen(name, false);
        }
        assertFalse(ManagerDashboard.isRestaurantCurrentlyOpen);
        ManagerDashboard.setRestaurantOpen("Pizza Land", true);
        assertTrue(ManagerDashboard.isRestaurantCurrentlyOpen);
    }

    @Test
    void mealGettersSettersAndDefaultRestaurantWork() {
        ManagerDashboard.MealItem meal = new ManagerDashboard.MealItem("Tea", 3.5, "Drinks");
        assertEquals("Unassigned", meal.getRestaurantName());
        meal.setName("Coffee");
        meal.setPrice(5.25);
        meal.setCategory("Coffee");
        meal.setRestaurantName("The Coffee Spot");
        assertEquals("Coffee", meal.getName());
        assertEquals(5.25, meal.getPrice(), 0.0001);
        assertEquals("Coffee", meal.getCategory());
        assertEquals("The Coffee Spot", meal.getRestaurantName());
    }

    @Test
    void mealsAreFilteredByRestaurantAndNullReturnsEmptyList() {
        ManagerDashboard.customMenuItems.clear();
        ManagerDashboard.customMenuItems.addAll(
                new ManagerDashboard.MealItem("Pizza", 10, "Pizza", "Pizza Land"),
                new ManagerDashboard.MealItem("Burger", 8, "Burgers", "Burger House"),
                new ManagerDashboard.MealItem("Pasta", 9, "Pasta", "Pizza Land")
        );
        assertEquals(2, ManagerDashboard.getMealsForRestaurant("Pizza Land").size());
        assertEquals(1, ManagerDashboard.getMealsForRestaurant("Burger House").size());
        assertTrue(ManagerDashboard.getMealsForRestaurant("Unknown").isEmpty());
        assertTrue(ManagerDashboard.getMealsForRestaurant(null).isEmpty());
    }

    @Test
    void driverGettersAndAvailabilityValidationWork() {
        ManagerDashboard.getManagedDrivers().clear();
        ManagerDashboard.ManagedDriver driver = new ManagerDashboard.ManagedDriver(
                501, "Ali", "0599000000", "Car", "AVAILABLE", 3.2, 12.0);
        ManagerDashboard.getManagedDrivers().add(driver);
        assertEquals(501, driver.getId());
        assertEquals("Ali", driver.getName());
        assertEquals("0599000000", driver.getPhone());
        assertEquals("Car", driver.getVehicle());
        assertEquals(3.2, driver.getDistanceKm(), 0.0001);
        assertEquals(12.0, driver.getEtaMinutes(), 0.0001);
        assertFalse(ManagerDashboard.changeDriverAvailability(null, "BUSY"));
        assertFalse(ManagerDashboard.changeDriverAvailability("Ali", null));
        assertFalse(ManagerDashboard.changeDriverAvailability("Ali", "INVALID"));
        assertFalse(ManagerDashboard.changeDriverAvailability("Missing", "BUSY"));
        assertTrue(ManagerDashboard.changeDriverAvailability(" ali ", "BUSY"));
        assertEquals("BUSY", driver.getStatus());
        assertTrue(ManagerDashboard.changeDriverAvailability("ALI", "OFFLINE"));
        assertEquals("OFFLINE", driver.getStatus());
    }

    @Test
    void assignedDriverCannotBecomeAvailableBeforeRelease() throws Exception {
        ManagerDashboard.getManagedDrivers().clear();
        ManagerDashboard.ManagedDriver driver = new ManagerDashboard.ManagedDriver(
                502, "Sara", "0599111111", "Bicycle", "BUSY", 1, 5);
        ManagerDashboard.getManagedDrivers().add(driver);
        assignments().put(9001, 502);
        assertEquals(502, ManagerDashboard.getAssignedDriverId(9001));
        assertFalse(ManagerDashboard.changeDriverAvailability("Sara", "AVAILABLE"));
        assertFalse(ManagerDashboard.changeDriverAvailability("Sara", "OFFLINE"));
        assertTrue(ManagerDashboard.changeDriverAvailability("Sara", "BUSY"));
        assertEquals("BUSY", driver.getStatus());
        assertFalse(ManagerDashboard.completeDriverDelivery(null, 9001));
        assertFalse(ManagerDashboard.completeDriverDelivery("Unknown", 9001));
        assertFalse(ManagerDashboard.completeDriverDelivery("Sara", 9999));
    }

    @Test
    void releasingAssignedDriverUpdatesStatusAndNotification() throws Exception {
        ManagerDashboard.getManagedDrivers().clear();
        ManagerDashboard.ManagedDriver driver = new ManagerDashboard.ManagedDriver(
                503, "Omar", "0599222222", "Motorcycle", "BUSY", 2, 7);
        ManagerDashboard.getManagedDrivers().add(driver);
        assignments().put(9002, 503);
        Method release = ManagerDashboard.class.getDeclaredMethod("releaseAssignedDriver", int.class);
        release.setAccessible(true);
        release.invoke(null, 9002);
        assertNull(ManagerDashboard.getAssignedDriverId(9002));
        assertEquals("AVAILABLE", driver.getStatus());
        assertTrue(ManagerDashboard.getDriverNotifications().get(0).contains("Omar"));
        release.invoke(null, 9002); // no assignment: should do nothing
    }

    @Test
    void completedDeliveryMarksOrderDeliveredUsingMockito() throws Exception {
        ManagerDashboard.getManagedDrivers().clear();
        OrderService.allOrders.clear();
        ManagerDashboard.ManagedDriver driver = new ManagerDashboard.ManagedDriver(
                504, "Lina", "0599333333", "Car", "BUSY", 4, 15);
        ManagerDashboard.getManagedDrivers().add(driver);
        Order order = Mockito.mock(Order.class);
        when(order.getOrderId()).thenReturn(9003);
        when(order.getStatus()).thenReturn(Order.OrderStatus.OUT_FOR_DELIVERY);
        doAnswer(inv -> {
            when(order.getStatus()).thenReturn(Order.OrderStatus.DELIVERED);
            return null;
        }).when(order).setStatus(Order.OrderStatus.DELIVERED);
        OrderService.allOrders.add(order);
        assignments().put(9003, 504);
        assertTrue(ManagerDashboard.completeDriverDelivery(" lina ", 9003));
        verify(order).setStatus(Order.OrderStatus.DELIVERED);
        assertNull(ManagerDashboard.getAssignedDriverId(9003));
        assertEquals("AVAILABLE", driver.getStatus());
        assertTrue(ManagerDashboard.getDriverNotifications()
                .stream().anyMatch(msg ->
                        msg.contains("Driver Lina is available again.")));
    }

    @Test
    void cancelledDeliveryCannotBeCompleted() throws Exception {
        ManagerDashboard.getManagedDrivers().clear();
        OrderService.allOrders.clear();
        ManagerDashboard.getManagedDrivers().add(new ManagerDashboard.ManagedDriver(
                505, "Noor", "0599444444", "Car", "BUSY", 3, 9));
        Order order = mock(Order.class);
        when(order.getOrderId()).thenReturn(9004);
        when(order.getStatus()).thenReturn(Order.OrderStatus.CANCELLED);
        OrderService.allOrders.add(order);
        assignments().put(9004, 505);
        assertFalse(ManagerDashboard.completeDriverDelivery("Noor", 9004));
        verify(order, never()).setStatus(any());
        assertEquals(505, ManagerDashboard.getAssignedDriverId(9004));
    }

    @Test
    void deliveryFailsIfAssignedOrderDoesNotExist() throws Exception {
        ManagerDashboard.getManagedDrivers().clear();
        OrderService.allOrders.clear();
        ManagerDashboard.getManagedDrivers().add(new ManagerDashboard.ManagedDriver(
                506, "Hadi", "0599555555", "Car", "BUSY", 2, 8));
        assignments().put(9005, 506);
        assertFalse(ManagerDashboard.completeDriverDelivery("Hadi", 9005));
        assertEquals(506, ManagerDashboard.getAssignedDriverId(9005));
    }
}