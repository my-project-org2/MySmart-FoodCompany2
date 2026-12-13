package pk1;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pk1.PresentationLayer.ManagerDashboard;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ManagerDashboardExtraCoverageTest {

    private Map<String, Boolean> originalStatuses;

    @BeforeEach
    void setUp() {
        originalStatuses = new LinkedHashMap<>(ManagerDashboard.restaurantStatuses);
        ManagerDashboard.customMenuItems.clear();
        ManagerDashboard.getManagedDrivers().clear();
        ManagerDashboard.getDriverNotifications().clear();
    }

    @AfterEach
    void tearDown() throws Exception {
        ManagerDashboard.restaurantStatuses.clear();
        ManagerDashboard.restaurantStatuses.putAll(originalStatuses);
        ManagerDashboard.isRestaurantCurrentlyOpen = originalStatuses.values().stream().anyMatch(Boolean.TRUE::equals);
        ManagerDashboard.customMenuItems.clear();
        ManagerDashboard.getManagedDrivers().clear();
        ManagerDashboard.getDriverNotifications().clear();
        assignments().clear();
    }

    @SuppressWarnings("unchecked")
    private Map<Integer, Integer> assignments() throws Exception {
        Field field = ManagerDashboard.class.getDeclaredField("assignedDrivers");
        field.setAccessible(true);
        return (Map<Integer, Integer>) field.get(null);
    }

    @Test
    void restaurantOpenAndCloseUpdatesStatus() {
        ManagerDashboard.setRestaurantOpen("Burger House", false);
        assertFalse(ManagerDashboard.isRestaurantOpen("Burger House"));
        ManagerDashboard.setRestaurantOpen("Burger House", true);
        assertTrue(ManagerDashboard.isRestaurantOpen("Burger House"));
    }

    @Test
    void unknownRestaurantCannotBeAddedByStatusSetter() {
        int before = ManagerDashboard.restaurantStatuses.size();
        ManagerDashboard.setRestaurantOpen("Not Existing", true);
        assertFalse(ManagerDashboard.isRestaurantOpen("Not Existing"));
        assertEquals(before, ManagerDashboard.restaurantStatuses.size());
    }

    @Test
    void globalRestaurantFlagIsFalseWhenAllClosed() {
        for (String name : ManagerDashboard.restaurantStatuses.keySet()) {
            ManagerDashboard.setRestaurantOpen(name, false);
        }
        assertFalse(ManagerDashboard.isRestaurantCurrentlyOpen);
        ManagerDashboard.setRestaurantOpen("Pizza Land", true);
        assertTrue(ManagerDashboard.isRestaurantCurrentlyOpen);
    }

    @Test
    void mealsAreFilteredByRestaurant() {
        ManagerDashboard.MealItem pizza = new ManagerDashboard.MealItem("Pizza", 20, "Pizza", "Pizza Land");
        ManagerDashboard.MealItem burger = new ManagerDashboard.MealItem("Burger", 15, "Burgers", "Burger House");
        ManagerDashboard.customMenuItems.addAll(pizza, burger);
        assertEquals(1, ManagerDashboard.getMealsForRestaurant("Pizza Land").size());
        assertSame(pizza, ManagerDashboard.getMealsForRestaurant("Pizza Land").get(0));
        assertTrue(ManagerDashboard.getMealsForRestaurant("Unknown").isEmpty());
        assertTrue(ManagerDashboard.getMealsForRestaurant(null).isEmpty());
    }

    @Test
    void mealItemConstructorsAndSettersWork() {
        ManagerDashboard.MealItem meal = new ManagerDashboard.MealItem("Old", 10, "Pizza");
        assertEquals("Unassigned", meal.getRestaurantName());
        meal.setName("New");
        meal.setPrice(22.5);
        meal.setCategory("Pasta");
        meal.setRestaurantName("Pasta Bella");
        assertEquals("New", meal.getName());
        assertEquals(22.5, meal.getPrice(), 0.001);
        assertEquals("Pasta", meal.getCategory());
        assertEquals("Pasta Bella", meal.getRestaurantName());
    }

    @Test
    void managedDriverPropertiesAreReadable() {
        ManagerDashboard.ManagedDriver driver = new ManagerDashboard.ManagedDriver(7, "Ali", "0599", "Car", "AVAILABLE", 3.5, 12);
        assertEquals(7, driver.getId());
        assertEquals("Ali", driver.getName());
        assertEquals("0599", driver.getPhone());
        assertEquals("Car", driver.getVehicle());
        assertEquals("AVAILABLE", driver.getStatus());
        assertEquals(3.5, driver.getDistanceKm(), 0.001);
        assertEquals(12, driver.getEtaMinutes(), 0.001);
    }

    @Test
    void changingDriverAvailabilityWorksAndLogsNotification() {
        ManagerDashboard.getManagedDrivers().add(new ManagerDashboard.ManagedDriver(1, "Ali", "0599", "Car", "OFFLINE", 2, 5));
        assertTrue(ManagerDashboard.changeDriverAvailability("  aLi  ", "AVAILABLE"));
        assertEquals("AVAILABLE", ManagerDashboard.getManagedDrivers().get(0).getStatus());
        assertFalse(ManagerDashboard.getDriverNotifications().isEmpty());
        assertTrue(ManagerDashboard.getDriverNotifications().get(0).contains("Ali"));
    }

    @Test
    void invalidDriverStatusAndUnknownDriverAreRejected() {
        ManagerDashboard.getManagedDrivers().add(new ManagerDashboard.ManagedDriver(2, "Sara", "0598", "Bike", "OFFLINE", 1, 4));
        assertFalse(ManagerDashboard.changeDriverAvailability(null, "AVAILABLE"));
        assertFalse(ManagerDashboard.changeDriverAvailability("Sara", null));
        assertFalse(ManagerDashboard.changeDriverAvailability("Sara", "ON_BREAK"));
        assertFalse(ManagerDashboard.changeDriverAvailability("Missing", "BUSY"));
        assertEquals("OFFLINE", ManagerDashboard.getManagedDrivers().get(0).getStatus());
    }

    @Test
    void assignedDriverCannotGoOfflineOrAvailable() throws Exception {
        ManagerDashboard.getManagedDrivers().add(new ManagerDashboard.ManagedDriver(3, "Omar", "0597", "Car", "BUSY", 2, 8));
        assignments().put(90001, 3);
        assertEquals(3, ManagerDashboard.getAssignedDriverId(90001));
        assertFalse(ManagerDashboard.changeDriverAvailability("Omar", "OFFLINE"));
        assertFalse(ManagerDashboard.changeDriverAvailability("Omar", "AVAILABLE"));
        assertTrue(ManagerDashboard.changeDriverAvailability("Omar", "BUSY"));
        assertEquals("BUSY", ManagerDashboard.getManagedDrivers().get(0).getStatus());
    }

    @Test
    void deliveryCompletionRejectsMissingDriverAndAssignments() throws Exception {
        ManagerDashboard.getManagedDrivers().add(new ManagerDashboard.ManagedDriver(4, "Lina", "0596", "Bike", "BUSY", 1, 3));
        assertFalse(ManagerDashboard.completeDriverDelivery(null, 90002));
        assertFalse(ManagerDashboard.completeDriverDelivery("Unknown", 90002));
        assertFalse(ManagerDashboard.completeDriverDelivery("Lina", 90002));
        assignments().put(90002, 999);
        assertFalse(ManagerDashboard.completeDriverDelivery("Lina", 90002));
    }
}
