package pk1;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.*;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class ManagerDashboardExtraTest {

    private Map<String, Boolean> originalStatuses;
    private ArrayList<ManagerDashboard.MealItem> originalMeals;
    private ArrayList<ManagerDashboard.ManagedDriver> originalDrivers;
    private ArrayList<String> originalNotifications;

    @BeforeAll
    static void initJavaFX() throws Exception {
        try {
            CountDownLatch latch = new CountDownLatch(1);
            Platform.startup(latch::countDown);
            assertTrue(latch.await(10, TimeUnit.SECONDS));
        } catch (IllegalStateException alreadyStarted) {
            // JavaFX was started by another test class.
        }
    }

    @AfterAll
    static void tearDownJavaFX() {
        try {
            Platform.exit();
        } catch (IllegalStateException ignored) {
            // JavaFX toolkit not running or already stopped.
        }
    }

    @BeforeEach
    void saveState() {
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
    }

    @AfterEach
    void restoreState() {
        ManagerDashboard.restaurantStatuses.clear();
        ManagerDashboard.restaurantStatuses.putAll(originalStatuses);

        ManagerDashboard.isRestaurantOpen =
                originalStatuses.values().stream()
                        .anyMatch(Boolean::booleanValue);

        ManagerDashboard.customMenuItems.setAll(originalMeals);
        ManagerDashboard.getManagedDrivers().setAll(originalDrivers);
        ManagerDashboard.getDriverNotifications()
                .setAll(originalNotifications);
    }

    private static void runFx(Runnable task) throws Exception {
        if (Platform.isFxApplicationThread()) {
            task.run();
            return;
        }

        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();

        Platform.runLater(() -> {
            try {
                task.run();
            } catch (Throwable t) {
                error.set(t);
            } finally {
                latch.countDown();
            }
        });

        assertTrue(latch.await(15, TimeUnit.SECONDS),
                "JavaFX task timed out");

        if (error.get() != null) {
            throw new AssertionError(error.get());
        }
    }

    private static Object callPrivate(
            Object target, String methodName,
            Class<?>[] types, Object... args) throws Exception {

        Method method = ManagerDashboard.class
                .getDeclaredMethod(methodName, types);
        method.setAccessible(true);
        return method.invoke(target, args);
    }

    @Test
    void restaurantCanBeClosedAndOpened() {
        ManagerDashboard.setRestaurantOpen("Burger House", false);
        assertFalse(
                ManagerDashboard.isRestaurantOpen("Burger House")
        );

        ManagerDashboard.setRestaurantOpen("Burger House", true);
        assertTrue(
                ManagerDashboard.isRestaurantOpen("Burger House")
        );
    }

    @Test
    void unknownRestaurantRemainsClosed() {
        assertFalse(
                ManagerDashboard.isRestaurantOpen("Unknown Restaurant")
        );

        ManagerDashboard.setRestaurantOpen(
                "Unknown Restaurant", true
        );

        assertFalse(
                ManagerDashboard.restaurantStatuses
                        .containsKey("Unknown Restaurant")
        );
    }

    @Test
    void allRestaurantsClosedUpdatesGlobalStatus() {
        for (String restaurant :
                new ArrayList<>(
                        ManagerDashboard.restaurantStatuses.keySet())) {
            ManagerDashboard.setRestaurantOpen(restaurant, false);
        }

        assertFalse(ManagerDashboard.isRestaurantOpen);
    }

    @Test
    void mealsAreFilteredByRestaurant() {
        ManagerDashboard.customMenuItems.clear();

        ManagerDashboard.customMenuItems.addAll(
                new ManagerDashboard.MealItem(
                        "Burger", 12, "Burgers", "Burger House"),
                new ManagerDashboard.MealItem(
                        "Pizza", 15, "Pizza", "Pizza Land"),
                new ManagerDashboard.MealItem(
                        "Fries", 5, "Sides", "Burger House")
        );

        var meals = ManagerDashboard
                .getMealsForRestaurant("Burger House");

        assertEquals(2, meals.size());
        assertEquals("Burger", meals.get(0).getName());
        assertEquals("Fries", meals.get(1).getName());
    }

    @Test
    void nullRestaurantReturnsEmptyMeals() {
        assertTrue(
                ManagerDashboard.getMealsForRestaurant(null).isEmpty()
        );
    }

    @Test
    void mealPropertiesCanBeUpdated() {
        var meal = new ManagerDashboard.MealItem(
                "Old", 10, "Food"
        );

        assertEquals("Unassigned", meal.getRestaurantName());

        meal.setName("New");
        meal.setPrice(20);
        meal.setCategory("Dinner");
        meal.setRestaurantName("Pizza Land");

        assertEquals("New", meal.getName());
        assertEquals(20, meal.getPrice(), 0.001);
        assertEquals("Dinner", meal.getCategory());
        assertEquals("Pizza Land", meal.getRestaurantName());
    }

    @Test
    void driverPropertiesAreCorrect() {
        var driver = new ManagerDashboard.ManagedDriver(
                101, "Ahmad", "0599999999",
                "Car", "AVAILABLE", 3.5, 12
        );

        assertEquals(101, driver.getId());
        assertEquals("Ahmad", driver.getName());
        assertEquals("0599999999", driver.getPhone());
        assertEquals("Car", driver.getVehicle());
        assertEquals("AVAILABLE", driver.getStatus());
        assertEquals(3.5, driver.getDistanceKm(), 0.001);
        assertEquals(12, driver.getEtaMinutes(), 0.001);
    }

    @Test
    void driverAvailabilityCanChange() {
        ManagerDashboard.getManagedDrivers().clear();
        ManagerDashboard.getManagedDrivers().add(
                new ManagerDashboard.ManagedDriver(
                        501, "Test Driver", "0599000000",
                        "Car", "AVAILABLE", 2, 8)
        );

        assertTrue(ManagerDashboard.changeDriverAvailability(
                "test driver", "BUSY"
        ));

        assertEquals("BUSY",
                ManagerDashboard.getManagedDrivers()
                        .get(0).getStatus());

        assertFalse(
                ManagerDashboard.getDriverNotifications().isEmpty()
        );
    }

    @Test
    void invalidDriverStatusIsRejected() {
        assertFalse(
                ManagerDashboard.changeDriverAvailability(
                        "Test Driver", "FLYING")
        );
        assertFalse(
                ManagerDashboard.changeDriverAvailability(
                        null, "BUSY")
        );
        assertFalse(
                ManagerDashboard.changeDriverAvailability(
                        "Test Driver", null)
        );
    }

    @Test
    void unknownDriverCannotChangeStatus() {
        assertFalse(
                ManagerDashboard.changeDriverAvailability(
                        "Nonexistent Driver", "AVAILABLE")
        );
    }

    @Test
    void deliveryCompletionRejectsInvalidDriver() {
        assertFalse(
                ManagerDashboard.completeDriverDelivery(null, 99999)
        );
        assertFalse(
                ManagerDashboard.completeDriverDelivery(
                        "Nonexistent Driver", 99999)
        );
    }

    @Test
    void dashboardViewIsCreated() throws Exception {
        runFx(() -> {
            Parent view = ManagerDashboard.createView();

            assertNotNull(view);
            assertInstanceOf(BorderPane.class, view);

            BorderPane root = (BorderPane) view;
            assertNotNull(root.getLeft());
            assertNotNull(root.getCenter());

            try {
                Object dashboard = null;
                // The view is checked without opening a Stage.
            } finally {
                // No Stage is opened by this test.
            }
        });
    }

    @Test
    void managerSectionsAreCreated() throws Exception {
        runFx(() -> {
            try {
                ManagerDashboard manager = new ManagerDashboard();

                String[] methods = {
                        "createRestaurantsManagementSection",
                        "createOrdersManagementSection",
                        "createMenuManagementSection",
                        "createDriversManagementSection"
                };

                for (String name : methods) {
                    Object section = callPrivate(
                            manager, name, new Class<?>[0]
                    );

                    assertInstanceOf(VBox.class, section);
                    assertFalse(
                            ((VBox) section).getChildren().isEmpty(),
                            name + " should have content"
                    );
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    void dashboardHelpersCreateValidControls() throws Exception {
        runFx(() -> {
            try {
                ManagerDashboard manager = new ManagerDashboard();

                Button button = (Button) callPrivate(
                        manager, "styleButton",
                        new Class<?>[]{String.class},
                        "Save Changes"
                );
                assertEquals("Save Changes", button.getText());

                VBox panel = (VBox) callPrivate(
                        manager, "homePanel",
                        new Class<?>[]{
                                String.class, String.class
                        },
                        "Orders", "Live orders"
                );
                assertEquals(2, panel.getChildren().size());

                VBox progress = (VBox) callPrivate(
                        manager, "homeProgress",
                        new Class<?>[]{
                                String.class, int.class,
                                int.class, String.class
                        },
                        "Delivered", 5, 10, "#438b58"
                );
                assertEquals(2, progress.getChildren().size());

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    void restaurantImagesHaveExpectedPaths() throws Exception {
        ManagerDashboard manager = new ManagerDashboard();

        assertEquals("/Burgers.png",
                callPrivate(manager, "getRestaurantImage",
                        new Class<?>[]{String.class},
                        "Burger House"));

        assertEquals("/Pizza.png",
                callPrivate(manager, "getRestaurantImage",
                        new Class<?>[]{String.class},
                        "Pizza Land"));

        assertEquals("/background.png",
                callPrivate(manager, "getRestaurantImage",
                        new Class<?>[]{String.class},
                        "Unknown"));
    }
}