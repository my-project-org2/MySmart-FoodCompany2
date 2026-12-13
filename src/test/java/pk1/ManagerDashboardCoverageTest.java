package pk1;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pk1.PresentationLayer.ManagerDashboard;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ManagerDashboardCoverageTest {
    private Map<String, Boolean> savedRestaurants;
    private List<ManagerDashboard.MealItem> savedMeals;
    private List<ManagerDashboard.ManagedDriver> savedDrivers;
    private List<String> savedNotifications;
    private Map<Integer, Integer> savedAssignments;
    private boolean savedOpen;

    @SuppressWarnings("unchecked")
    private static Map<Integer, Integer> assignments() throws Exception {
        Field field = ManagerDashboard.class.getDeclaredField("assignedDrivers");
        field.setAccessible(true);
        return (Map<Integer, Integer>) field.get(null);
    }

    @BeforeEach
    void saveState() throws Exception {
        savedRestaurants = new LinkedHashMap<>(ManagerDashboard.restaurantStatuses);
        savedMeals = new ArrayList<>(ManagerDashboard.customMenuItems);
        savedDrivers = new ArrayList<>(ManagerDashboard.getManagedDrivers());
        savedNotifications = new ArrayList<>(ManagerDashboard.getDriverNotifications());
        savedAssignments = new LinkedHashMap<>(assignments());
        savedOpen = ManagerDashboard.isRestaurantCurrentlyOpen;
        ManagerDashboard.customMenuItems.clear();
        ManagerDashboard.getManagedDrivers().clear();
        ManagerDashboard.getDriverNotifications().clear();
        assignments().clear();
    }

    @AfterEach
    void restoreState() throws Exception {
        ManagerDashboard.restaurantStatuses.clear();
        ManagerDashboard.restaurantStatuses.putAll(savedRestaurants);
        ManagerDashboard.customMenuItems.setAll(savedMeals);
        ManagerDashboard.getManagedDrivers().setAll(savedDrivers);
        ManagerDashboard.getDriverNotifications().setAll(savedNotifications);
        assignments().clear();
        assignments().putAll(savedAssignments);
        ManagerDashboard.isRestaurantCurrentlyOpen = savedOpen;
    }

    @Test
    void restaurantAvailabilityAndUnknownRestaurant() {
        assertFalse(ManagerDashboard.isRestaurantOpen("Unknown Restaurant"));
        ManagerDashboard.setRestaurantOpen("Unknown Restaurant", true);
        assertFalse(ManagerDashboard.restaurantStatuses.containsKey("Unknown Restaurant"));
        ManagerDashboard.setRestaurantOpen("Burger House", false);
        assertFalse(ManagerDashboard.isRestaurantOpen("Burger House"));
        ManagerDashboard.setRestaurantOpen("Burger House", true);
        assertTrue(ManagerDashboard.isRestaurantOpen("Burger House"));
    }

    @Test
    void allRestaurantsClosedThenOneOpened() {
        for (String name : new ArrayList<>(ManagerDashboard.restaurantStatuses.keySet())) {
            ManagerDashboard.setRestaurantOpen(name, false);
        }
        assertFalse(ManagerDashboard.isRestaurantCurrentlyOpen);
        ManagerDashboard.setRestaurantOpen("Pizza Land", true);
        assertTrue(ManagerDashboard.isRestaurantCurrentlyOpen);
    }

    @Test
    void mealItemGettersSettersAndFiltering() {
        ManagerDashboard.MealItem meal = new ManagerDashboard.MealItem("Pizza", 12.5, "Pizza");
        assertEquals("Unassigned", meal.getRestaurantName());
        meal.setName("Large Pizza");
        meal.setPrice(15.0);
        meal.setCategory("Main");
        meal.setRestaurantName("Pizza Land");
        assertEquals("Large Pizza", meal.getName());
        assertEquals(15.0, meal.getPrice(), 0.0001);
        assertEquals("Main", meal.getCategory());
        assertEquals("Pizza Land", meal.getRestaurantName());
        ManagerDashboard.customMenuItems.add(meal);
        ManagerDashboard.customMenuItems.add(new ManagerDashboard.MealItem("Burger", 8, "Burgers", "Burger House"));
        assertEquals(0, ManagerDashboard.getMealsForRestaurant(null).size());
        assertEquals(1, ManagerDashboard.getMealsForRestaurant("Pizza Land").size());
        assertSame(meal, ManagerDashboard.getMealsForRestaurant("Pizza Land").get(0));
        assertTrue(ManagerDashboard.getMealsForRestaurant("Not Found").isEmpty());
    }

    @Test
    void driverGettersAndAvailability() {
        ManagerDashboard.ManagedDriver driver = new ManagerDashboard.ManagedDriver(101, "Ahmad", "059000", "Car", "AVAILABLE", 2.5, 7);
        ManagerDashboard.getManagedDrivers().add(driver);
        assertEquals(101, driver.getId());
        assertEquals("Ahmad", driver.getName());
        assertEquals("059000", driver.getPhone());
        assertEquals("Car", driver.getVehicle());
        assertEquals(2.5, driver.getDistanceKm(), 0.0001);
        assertEquals(7, driver.getEtaMinutes(), 0.0001);
        assertEquals("AVAILABLE", driver.getStatus());
        assertFalse(ManagerDashboard.changeDriverAvailability(null, "BUSY"));
        assertFalse(ManagerDashboard.changeDriverAvailability("Ahmad", null));
        assertFalse(ManagerDashboard.changeDriverAvailability("Ahmad", "INVALID"));
        assertFalse(ManagerDashboard.changeDriverAvailability("Missing", "BUSY"));
        assertTrue(ManagerDashboard.changeDriverAvailability(" ahMAD ", "BUSY"));
        assertEquals("BUSY", driver.getStatus());
        assertTrue(ManagerDashboard.changeDriverAvailability("Ahmad", "OFFLINE"));
        assertEquals("OFFLINE", driver.getStatus());
        assertFalse(ManagerDashboard.getDriverNotifications().isEmpty());
    }

    @Test
    void assignedDriverCannotBecomeAvailable() throws Exception {
        ManagerDashboard.ManagedDriver driver = new ManagerDashboard.ManagedDriver(102, "Sara", "059111", "Bicycle", "BUSY", 1, 4);
        ManagerDashboard.getManagedDrivers().add(driver);
        assignments().put(5001, 102);
        assertEquals(102, ManagerDashboard.getAssignedDriverId(5001));
        assertFalse(ManagerDashboard.changeDriverAvailability("Sara", "AVAILABLE"));
        assertFalse(ManagerDashboard.changeDriverAvailability("Sara", "OFFLINE"));
        assertEquals("BUSY", driver.getStatus());
        assertTrue(ManagerDashboard.changeDriverAvailability("Sara", "BUSY"));
        assertNull(ManagerDashboard.getAssignedDriverId(-999));
    }

    @Test
    void deliveryRejectsInvalidDriverOrAssignment() throws Exception {
        ManagerDashboard.ManagedDriver driver = new ManagerDashboard.ManagedDriver(103, "Omar", "059222", "Car", "BUSY", 3, 8);
        ManagerDashboard.getManagedDrivers().add(driver);
        assertFalse(ManagerDashboard.completeDriverDelivery(null, 6001));
        assertFalse(ManagerDashboard.completeDriverDelivery("Unknown", 6001));
        assertFalse(ManagerDashboard.completeDriverDelivery("Omar", 6001));
        assignments().put(6001, 999);
        assertFalse(ManagerDashboard.completeDriverDelivery("Omar", 6001));
        assertEquals("BUSY", driver.getStatus());
    }

    @Test
    void deliveryRejectsNonexistentOrderWithoutChangingAssignment() throws Exception {
        ManagerDashboard.ManagedDriver driver = new ManagerDashboard.ManagedDriver(104, "Lina", "059333", "Motorcycle", "BUSY", 4, 10);
        ManagerDashboard.getManagedDrivers().add(driver);
        int missingOrderId = Integer.MIN_VALUE;
        assignments().put(missingOrderId, driver.getId());
        assertFalse(ManagerDashboard.completeDriverDelivery(" lina ", missingOrderId));
        assertEquals(driver.getId(), ManagerDashboard.getAssignedDriverId(missingOrderId));
    }
}
