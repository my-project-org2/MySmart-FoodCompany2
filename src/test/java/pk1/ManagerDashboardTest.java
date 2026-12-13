
package pk1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import pk1.PresentationLayer.ManagerDashboard;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ManagerDashboardTest {

    private Map<String, Boolean> originalStatuses;
    private List<ManagerDashboard.MealItem> originalMeals;
    private List<ManagerDashboard.ManagedDriver> originalDrivers;
    private List<String> originalNotifications;
    private boolean originalOpen;

    @BeforeEach
    void setUp() {
        originalStatuses = new LinkedHashMap<>(
                ManagerDashboard.restaurantStatuses
        );

        originalMeals = new ArrayList<>(
                ManagerDashboard.customMenuItems
        );

        originalDrivers = new ArrayList<>(
                ManagerDashboard.getManagedDrivers()
        );

        originalNotifications = new ArrayList<>(
                ManagerDashboard.getDriverNotifications()
        );

        originalOpen = ManagerDashboard.isRestaurantCurrentlyOpen;

        ManagerDashboard.customMenuItems.clear();
        ManagerDashboard.getManagedDrivers().clear();
        ManagerDashboard.getDriverNotifications().clear();
    }

    @AfterEach
    void tearDown() {
        ManagerDashboard.restaurantStatuses.clear();
        ManagerDashboard.restaurantStatuses.putAll(originalStatuses);

        ManagerDashboard.customMenuItems.setAll(originalMeals);
        ManagerDashboard.getManagedDrivers().setAll(originalDrivers);
        ManagerDashboard.getDriverNotifications()
                .setAll(originalNotifications);

        ManagerDashboard.isRestaurantCurrentlyOpen = originalOpen;
    }

    @Test
    void restaurantShouldInitiallyBeOpen() {
        assertTrue(
                ManagerDashboard.isRestaurantOpen("Burger House")
        );
    }

    @Test
    void closingRestaurantShouldUpdateItsStatus() {
        ManagerDashboard.setRestaurantOpen(
                "Burger House", false
        );

        assertFalse(
                ManagerDashboard.isRestaurantOpen("Burger House")
        );
    }

    @Test
    void reopeningRestaurantShouldUpdateItsStatus() {
        ManagerDashboard.setRestaurantOpen(
                "Burger House", false
        );

        ManagerDashboard.setRestaurantOpen(
                "Burger House", true
        );

        assertTrue(
                ManagerDashboard.isRestaurantOpen("Burger House")
        );
    }

    @Test
    void unknownRestaurantShouldBeClosed() {
        assertFalse(
                ManagerDashboard.isRestaurantOpen("Unknown Restaurant")
        );
    }

    @Test
    void unknownRestaurantShouldNotBeAdded() {
        int originalSize =
                ManagerDashboard.restaurantStatuses.size();

        ManagerDashboard.setRestaurantOpen(
                "Unknown Restaurant", true
        );

        assertEquals(
                originalSize,
                ManagerDashboard.restaurantStatuses.size()
        );
    }

    @Test
    void closingAllRestaurantsShouldUpdateGlobalStatus() {
        for (String restaurant :
                ManagerDashboard.restaurantStatuses.keySet()) {

            ManagerDashboard.setRestaurantOpen(
                    restaurant, false
            );
        }

        assertFalse(ManagerDashboard.isRestaurantCurrentlyOpen);
    }

    @Test
    void openingOneRestaurantShouldUpdateGlobalStatus() {
        for (String restaurant :
                ManagerDashboard.restaurantStatuses.keySet()) {

            ManagerDashboard.setRestaurantOpen(
                    restaurant, false
            );
        }

        ManagerDashboard.setRestaurantOpen(
                "Pizza Land", true
        );

        assertTrue(ManagerDashboard.isRestaurantCurrentlyOpen);
    }

    @Test
    void mealConstructorShouldStoreValues() {
        ManagerDashboard.MealItem meal =
                new ManagerDashboard.MealItem(
                        "Pizza",
                        15.0,
                        "Pizza",
                        "Pizza Land"
                );

        assertAll(
                () -> assertEquals("Pizza", meal.getName()),
                () -> assertEquals(15.0, meal.getPrice()),
                () -> assertEquals("Pizza", meal.getCategory()),
                () -> assertEquals(
                        "Pizza Land", meal.getRestaurantName()
                )
        );
    }

    @Test
    void mealDefaultConstructorShouldUseUnassigned() {
        ManagerDashboard.MealItem meal =
                new ManagerDashboard.MealItem(
                        "Burger", 10.0, "Burgers"
                );

        assertEquals(
                "Unassigned", meal.getRestaurantName()
        );
    }

    @Test
    void mealSettersShouldUpdateValues() {
        ManagerDashboard.MealItem meal =
                new ManagerDashboard.MealItem(
                        "Old", 5.0, "Other"
                );

        meal.setName("New Pizza");
        meal.setPrice(20.0);
        meal.setCategory("Pizza");
        meal.setRestaurantName("Pizza Land");

        assertAll(
                () -> assertEquals(
                        "New Pizza", meal.getName()
                ),
                () -> assertEquals(20.0, meal.getPrice()),
                () -> assertEquals("Pizza", meal.getCategory()),
                () -> assertEquals(
                        "Pizza Land", meal.getRestaurantName()
                )
        );
    }

    @Test
    void mealsShouldBeFilteredByRestaurant() {
        ManagerDashboard.customMenuItems.add(
                new ManagerDashboard.MealItem(
                        "Pizza", 12, "Pizza", "Pizza Land"
                )
        );

        ManagerDashboard.customMenuItems.add(
                new ManagerDashboard.MealItem(
                        "Burger", 8, "Burgers", "Burger House"
                )
        );

        var result =
                ManagerDashboard.getMealsForRestaurant(
                        "Pizza Land"
                );

        assertEquals(1, result.size());
        assertEquals("Pizza", result.get(0).getName());
    }

    @Test
    void nullRestaurantShouldReturnEmptyMeals() {
        assertTrue(
                ManagerDashboard
                        .getMealsForRestaurant(null)
                        .isEmpty()
        );
    }

    @Test
    void restaurantWithNoMealsShouldReturnEmptyList() {
        assertTrue(
                ManagerDashboard
                        .getMealsForRestaurant("Green Bowl")
                        .isEmpty()
        );
    }

    @Test
    void managedDriverShouldStoreAllValues() {
        ManagerDashboard.ManagedDriver driver =
                new ManagerDashboard.ManagedDriver(
                        1,
                        "Ahmad",
                        "0599000000",
                        "Car",
                        "AVAILABLE",
                        2.5,
                        10.0
                );

        assertAll(
                () -> assertEquals(1, driver.getId()),
                () -> assertEquals("Ahmad", driver.getName()),
                () -> assertEquals(
                        "0599000000", driver.getPhone()
                ),
                () -> assertEquals("Car", driver.getVehicle()),
                () -> assertEquals(
                        "AVAILABLE", driver.getStatus()
                ),
                () -> assertEquals(2.5, driver.getDistanceKm()),
                () -> assertEquals(10.0, driver.getEtaMinutes())
        );
    }

    @Test
    void driverStatusShouldChangeSuccessfully() {
        ManagerDashboard.getManagedDrivers().add(
                new ManagerDashboard.ManagedDriver(
                        1, "Ahmad", "0599",
                        "Car", "AVAILABLE", 2, 10
                )
        );

        boolean result =
                ManagerDashboard.changeDriverAvailability(
                        "Ahmad", "OFFLINE"
                );

        assertTrue(result);

        assertEquals(
                "OFFLINE",
                ManagerDashboard.getManagedDrivers()
                        .get(0).getStatus()
        );

        assertFalse(
                ManagerDashboard.getDriverNotifications().isEmpty()
        );
    }

    @Test
    void driverLookupShouldIgnoreCaseAndSpaces() {
        ManagerDashboard.getManagedDrivers().add(
                new ManagerDashboard.ManagedDriver(
                        2, "Sara", "0598",
                        "Bicycle", "AVAILABLE", 1, 5
                )
        );

        assertTrue(
                ManagerDashboard.changeDriverAvailability(
                        "  sArA  ", "BUSY"
                )
        );

        assertEquals(
                "BUSY",
                ManagerDashboard.getManagedDrivers()
                        .get(0).getStatus()
        );
    }

    @Test
    void invalidDriverStatusShouldBeRejected() {
        ManagerDashboard.getManagedDrivers().add(
                new ManagerDashboard.ManagedDriver(
                        1, "Ahmad", "0599",
                        "Car", "AVAILABLE", 2, 10
                )
        );

        assertFalse(
                ManagerDashboard.changeDriverAvailability(
                        "Ahmad", "ON_BREAK"
                )
        );

        assertEquals(
                "AVAILABLE",
                ManagerDashboard.getManagedDrivers()
                        .get(0).getStatus()
        );
    }

    @Test
    void nullDriverInputsShouldBeRejected() {
        assertFalse(
                ManagerDashboard.changeDriverAvailability(
                        null, "AVAILABLE"
                )
        );

        assertFalse(
                ManagerDashboard.changeDriverAvailability(
                        "Ahmad", null
                )
        );
    }

    @Test
    void unknownDriverShouldBeRejected() {
        assertFalse(
                ManagerDashboard.changeDriverAvailability(
                        "Nobody", "AVAILABLE"
                )
        );
    }

    @Test
    void completingDeliveryWithNullUsernameShouldFail() {
        assertFalse(
                ManagerDashboard.completeDriverDelivery(
                        null, 100
                )
        );
    }

    @Test
    void completingDeliveryForUnknownDriverShouldFail() {
        assertFalse(
                ManagerDashboard.completeDriverDelivery(
                        "Unknown Driver", 100
                )
        );
    }

    @Test
    void completingUnassignedDeliveryShouldFail() {
        ManagerDashboard.getManagedDrivers().add(
                new ManagerDashboard.ManagedDriver(
                        1, "Ahmad", "0599",
                        "Car", "AVAILABLE", 2, 10
                )
        );

        assertFalse(
                ManagerDashboard.completeDriverDelivery(
                        "Ahmad", -999
                )
        );
    }

    @Test
    void unknownOrderShouldHaveNoAssignedDriver() {
        assertNull(
                ManagerDashboard.getAssignedDriverId(-999)
        );
    }
}
