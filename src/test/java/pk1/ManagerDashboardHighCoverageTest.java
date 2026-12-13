
package pk1;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pk1.PresentationLayer.ManagerDashboard;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ManagerDashboardHighCoverageTest {

    private Map<String, Boolean> originalStatuses;
    private Map<Integer, Integer> originalAssignments;

    @SuppressWarnings("unchecked")
    private Map<Integer, Integer> assignments() throws Exception {
        Field field = ManagerDashboard.class
                .getDeclaredField("assignedDrivers");
        field.setAccessible(true);
        return (Map<Integer, Integer>) field.get(null);
    }

    @BeforeEach
    void setUp() throws Exception {
        originalStatuses = new LinkedHashMap<>(
                ManagerDashboard.restaurantStatuses
        );
        originalAssignments = new LinkedHashMap<>(assignments());

        ManagerDashboard.getManagedDrivers().clear();
        ManagerDashboard.getDriverNotifications().clear();
        ManagerDashboard.customMenuItems.clear();
        assignments().clear();
    }

    @AfterEach
    void tearDown() throws Exception {
        ManagerDashboard.restaurantStatuses.clear();
        ManagerDashboard.restaurantStatuses.putAll(originalStatuses);

        ManagerDashboard.isRestaurantCurrentlyOpen =
                originalStatuses.values().stream()
                        .anyMatch(Boolean.TRUE::equals);

        ManagerDashboard.getManagedDrivers().clear();
        ManagerDashboard.getDriverNotifications().clear();
        ManagerDashboard.customMenuItems.clear();

        assignments().clear();
        assignments().putAll(originalAssignments);
    }

    @Test
    void driverCanMoveThroughAllValidStatuses() {
        ManagerDashboard.ManagedDriver driver =
                new ManagerDashboard.ManagedDriver(
                        10, "Ahmad", "0599",
                        "Car", "OFFLINE", 2.5, 8
                );

        ManagerDashboard.getManagedDrivers().add(driver);

        assertTrue(ManagerDashboard.changeDriverAvailability(
                "Ahmad", "AVAILABLE"));
        assertEquals("AVAILABLE", driver.getStatus());

        assertTrue(ManagerDashboard.changeDriverAvailability(
                "Ahmad", "BUSY"));
        assertEquals("BUSY", driver.getStatus());

        assertTrue(ManagerDashboard.changeDriverAvailability(
                "Ahmad", "OFFLINE"));
        assertEquals("OFFLINE", driver.getStatus());

        assertEquals(3,
                ManagerDashboard.getDriverNotifications().size());
    }

    @Test
    void assignedDriverMustStayBusy() throws Exception {
        ManagerDashboard.ManagedDriver driver =
                new ManagerDashboard.ManagedDriver(
                        11, "Sara", "0598",
                        "Bike", "BUSY", 1, 4
                );

        ManagerDashboard.getManagedDrivers().add(driver);
        assignments().put(7001, 11);

        assertFalse(ManagerDashboard.changeDriverAvailability(
                "Sara", "AVAILABLE"));
        assertFalse(ManagerDashboard.changeDriverAvailability(
                "Sara", "OFFLINE"));

        assertEquals("BUSY", driver.getStatus());
        assertEquals(11,
                ManagerDashboard.getAssignedDriverId(7001));
    }

    @Test
    void sameDriverCanHaveMultipleAssignments() throws Exception {
        ManagerDashboard.ManagedDriver driver =
                new ManagerDashboard.ManagedDriver(
                        12, "Omar", "0597",
                        "Car", "BUSY", 3, 9
                );

        ManagerDashboard.getManagedDrivers().add(driver);
        assignments().put(7002, 12);
        assignments().put(7003, 12);

        assertFalse(ManagerDashboard.changeDriverAvailability(
                "Omar", "AVAILABLE"));

        assertEquals("BUSY", driver.getStatus());
        assertEquals(2, assignments().size());
    }

    @Test
    void releasingAssignedDriverRestoresAvailability()
            throws Exception {

        ManagerDashboard.ManagedDriver driver =
                new ManagerDashboard.ManagedDriver(
                        13, "Lina", "0596",
                        "Car", "BUSY", 2, 6
                );

        ManagerDashboard.getManagedDrivers().add(driver);
        assignments().put(7004, 13);

        Method release = ManagerDashboard.class
                .getDeclaredMethod(
                        "releaseAssignedDriver", int.class
                );
        release.setAccessible(true);
        release.invoke(null, 7004);

        assertNull(ManagerDashboard.getAssignedDriverId(7004));
        assertEquals("AVAILABLE", driver.getStatus());

        assertTrue(
                ManagerDashboard.getDriverNotifications()
                        .stream()
                        .anyMatch(s -> s.contains("Lina"))
        );
    }

    @Test
    void releasingUnknownAssignmentDoesNotChangeDriver()
            throws Exception {

        ManagerDashboard.ManagedDriver driver =
                new ManagerDashboard.ManagedDriver(
                        14, "Ali", "0595",
                        "Car", "BUSY", 2, 5
                );

        ManagerDashboard.getManagedDrivers().add(driver);

        Method release = ManagerDashboard.class
                .getDeclaredMethod(
                        "releaseAssignedDriver", int.class
                );
        release.setAccessible(true);
        release.invoke(null, 99999);

        assertEquals("BUSY", driver.getStatus());
        assertTrue(
                ManagerDashboard.getDriverNotifications().isEmpty()
        );
    }

    @Test
    void releasingAssignmentWithMissingDriver()
            throws Exception {

        assignments().put(7005, 999);

        Method release = ManagerDashboard.class
                .getDeclaredMethod(
                        "releaseAssignedDriver", int.class
                );
        release.setAccessible(true);
        release.invoke(null, 7005);

        assertNull(ManagerDashboard.getAssignedDriverId(7005));
    }

    @Test
    void deliveryCannotCompleteWithWrongDriver()
            throws Exception {

        ManagerDashboard.getManagedDrivers().add(
                new ManagerDashboard.ManagedDriver(
                        15, "Ahmad", "0594",
                        "Car", "BUSY", 2, 5
                )
        );

        assignments().put(7006, 999);

        assertFalse(
                ManagerDashboard.completeDriverDelivery(
                        "Ahmad", 7006
                )
        );

        assertEquals(999,
                ManagerDashboard.getAssignedDriverId(7006));
    }

    @Test
    void deliveryCannotCompleteWhenOrderDoesNotExist()
            throws Exception {

        ManagerDashboard.ManagedDriver driver =
                new ManagerDashboard.ManagedDriver(
                        16, "Noor", "0593",
                        "Bike", "BUSY", 1, 3
                );

        ManagerDashboard.getManagedDrivers().add(driver);
        assignments().put(-987654, 16);

        assertFalse(
                ManagerDashboard.completeDriverDelivery(
                        "Noor", -987654
                )
        );

        assertEquals("BUSY", driver.getStatus());
    }

    @Test
    void restaurantImagePathsCoverAllRestaurants()
            throws Exception {

        ManagerDashboard dashboard = new ManagerDashboard();

        Method method = ManagerDashboard.class
                .getDeclaredMethod(
                        "getRestaurantImage", String.class
                );
        method.setAccessible(true);

        Map<String, String> expected = Map.of(
                "Burger House", "/Burgers.png",
                "Pizza Land", "/Pizza.png",
                "Pasta Bella", "/Pasta.png",
                "Green Bowl", "/salad.png",
                "The Coffee Spot", "/Coffee.png",
                "Shawarma City", "/Shawarma.png"
        );

        for (Map.Entry<String, String> entry
                : expected.entrySet()) {

            assertEquals(
                    entry.getValue(),
                    method.invoke(dashboard, entry.getKey())
            );
        }

        assertEquals(
                "/background.png",
                method.invoke(dashboard, "Unknown")
        );
    }

    @Test
    void restaurantStatusesHandleAllClosedAndReopened() {
        for (String restaurant :
                ManagerDashboard.restaurantStatuses.keySet()) {
            ManagerDashboard.setRestaurantOpen(
                    restaurant, false
            );
        }

        assertFalse(ManagerDashboard.isRestaurantCurrentlyOpen);

        ManagerDashboard.setRestaurantOpen(
                "Green Bowl", true
        );

        assertTrue(ManagerDashboard.isRestaurantCurrentlyOpen);
        assertTrue(
                ManagerDashboard.isRestaurantOpen("Green Bowl")
        );
    }

    @Test
    void mealFilteringReturnsOnlyMatchingRestaurant() {
        ManagerDashboard.MealItem a =
                new ManagerDashboard.MealItem(
                        "Pizza", 20, "Pizza", "Pizza Land"
                );

        ManagerDashboard.MealItem b =
                new ManagerDashboard.MealItem(
                        "Pasta", 18, "Pasta", "Pasta Bella"
                );

        ManagerDashboard.customMenuItems.addAll(a, b);

        assertEquals(
                1,
                ManagerDashboard
                        .getMealsForRestaurant("Pizza Land")
                        .size()
        );

        assertSame(
                b,
                ManagerDashboard
                        .getMealsForRestaurant("Pasta Bella")
                        .get(0)
        );
    }
}
