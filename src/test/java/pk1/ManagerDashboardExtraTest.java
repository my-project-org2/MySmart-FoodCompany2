
package pk1;

import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import org.junit.jupiter.api.*;
import pk1.DomainLayer.Order;
import pk1.PresentationLayer.ManagerDashboard;
import pk1.ServiceLayer.OrderService;

import java.lang.reflect.Field;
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

    private Map<Integer, Integer> originalAssignments;
    private ArrayList<Order> originalOrders;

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

    // لا نستخدم Platform.exit() هنا حتى لا تتعطل الاختبارات الأخرى.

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

        originalAssignments = new LinkedHashMap<>(
                getAssignedDriversMap()
        );

        originalOrders = new ArrayList<>(
                OrderService.allOrders
        );
    }

    @AfterEach
    void restoreState() {

        ManagerDashboard.restaurantStatuses.clear();
        ManagerDashboard.restaurantStatuses.putAll(originalStatuses);

        ManagerDashboard.isRestaurantCurrentlyOpen =
                originalStatuses.values().stream()
                        .anyMatch(Boolean::booleanValue);

        ManagerDashboard.customMenuItems.setAll(originalMeals);

        ManagerDashboard.getManagedDrivers().setAll(originalDrivers);

        ManagerDashboard.getDriverNotifications()
                .setAll(originalNotifications);

        getAssignedDriversMap().clear();
        getAssignedDriversMap().putAll(originalAssignments);

        OrderService.allOrders.clear();
        OrderService.allOrders.addAll(originalOrders);
    }

    @SuppressWarnings("unchecked")
    private static Map<Integer, Integer> getAssignedDriversMap() {

        try {
            Field field = ManagerDashboard.class
                    .getDeclaredField("assignedDrivers");

            field.setAccessible(true);

            return (Map<Integer, Integer>) field.get(null);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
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
            Object target,
            String methodName,
            Class<?>[] types,
            Object... args
    ) throws Exception {

        Method method = ManagerDashboard.class
                .getDeclaredMethod(methodName, types);

        method.setAccessible(true);

        return method.invoke(target, args);
    }

    // --------------------------------------------------
    // Restaurant tests
    // --------------------------------------------------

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

        assertFalse(ManagerDashboard.isRestaurantCurrentlyOpen);
    }

    // --------------------------------------------------
    // Meal tests
    // --------------------------------------------------

    @Test
    void mealsAreFilteredByRestaurant() {

        ManagerDashboard.customMenuItems.clear();

        ManagerDashboard.customMenuItems.addAll(
                new ManagerDashboard.MealItem(
                        "Burger", 12, "Burgers", "Burger House"
                ),
                new ManagerDashboard.MealItem(
                        "Pizza", 15, "Pizza", "Pizza Land"
                ),
                new ManagerDashboard.MealItem(
                        "Fries", 5, "Sides", "Burger House"
                )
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

    // --------------------------------------------------
    // Driver tests
    // --------------------------------------------------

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
                        "Car", "AVAILABLE", 2, 8
                )
        );

        assertTrue(
                ManagerDashboard.changeDriverAvailability(
                        "test driver", "BUSY"
                )
        );

        assertEquals(
                "BUSY",
                ManagerDashboard.getManagedDrivers()
                        .get(0).getStatus()
        );

        assertFalse(
                ManagerDashboard.getDriverNotifications().isEmpty()
        );
    }

    @Test
    void invalidDriverStatusIsRejected() {

        assertFalse(
                ManagerDashboard.changeDriverAvailability(
                        "Test Driver", "FLYING"
                )
        );

        assertFalse(
                ManagerDashboard.changeDriverAvailability(
                        null, "BUSY"
                )
        );

        assertFalse(
                ManagerDashboard.changeDriverAvailability(
                        "Test Driver", null
                )
        );
    }

    @Test
    void unknownDriverCannotChangeStatus() {

        assertFalse(
                ManagerDashboard.changeDriverAvailability(
                        "Nonexistent Driver", "AVAILABLE"
                )
        );
    }

    @Test
    void deliveryCompletionRejectsInvalidDriver() {

        assertFalse(
                ManagerDashboard.completeDriverDelivery(null, 99999)
        );

        assertFalse(
                ManagerDashboard.completeDriverDelivery(
                        "Nonexistent Driver", 99999
                )
        );
    }

    // --------------------------------------------------
    // Dashboard UI tests
    // --------------------------------------------------

    @Test
    void dashboardViewIsCreated() throws Exception {

        runFx(() -> {

            Parent view = ManagerDashboard.createView();

            assertNotNull(view);
            assertInstanceOf(BorderPane.class, view);

            BorderPane root = (BorderPane) view;

            assertNotNull(root.getLeft());
            assertNotNull(root.getCenter());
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
                        manager,
                        "styleButton",
                        new Class<?>[]{String.class},
                        "Save Changes"
                );

                assertEquals("Save Changes", button.getText());

                VBox panel = (VBox) callPrivate(
                        manager,
                        "homePanel",
                        new Class<?>[]{
                                String.class, String.class
                        },
                        "Orders", "Live orders"
                );

                assertEquals(2, panel.getChildren().size());

                VBox progress = (VBox) callPrivate(
                        manager,
                        "homeProgress",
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

        assertEquals(
                "/Burgers.png",
                callPrivate(
                        manager,
                        "getRestaurantImage",
                        new Class<?>[]{String.class},
                        "Burger House"
                )
        );

        assertEquals(
                "/Pizza.png",
                callPrivate(
                        manager,
                        "getRestaurantImage",
                        new Class<?>[]{String.class},
                        "Pizza Land"
                )
        );

        assertEquals(
                "/background.png",
                callPrivate(
                        manager,
                        "getRestaurantImage",
                        new Class<?>[]{String.class},
                        "Unknown"
                )
        );
    }

    // --------------------------------------------------
    // Additional driver assignment and delivery tests
    // --------------------------------------------------

    @Test
    void assignedDriverMustRemainBusy() {

        ManagerDashboard.getManagedDrivers().clear();

        var driver = new ManagerDashboard.ManagedDriver(
                701, "Assigned Driver", "0591111111",
                "Car", "BUSY", 2, 10
        );

        ManagerDashboard.getManagedDrivers().add(driver);

        getAssignedDriversMap().put(9001, 701);

        assertFalse(
                ManagerDashboard.changeDriverAvailability(
                        "Assigned Driver", "AVAILABLE"
                )
        );

        assertFalse(
                ManagerDashboard.changeDriverAvailability(
                        "Assigned Driver", "OFFLINE"
                )
        );

        assertTrue(
                ManagerDashboard.changeDriverAvailability(
                        "Assigned Driver", "BUSY"
                )
        );

        assertEquals("BUSY", driver.getStatus());
    }

    @Test
    void driverCanChangeStatusWhenNotAssigned() {

        ManagerDashboard.getManagedDrivers().clear();

        var driver = new ManagerDashboard.ManagedDriver(
                702, "Free Driver", "0592222222",
                "Car", "AVAILABLE", 3, 12
        );

        ManagerDashboard.getManagedDrivers().add(driver);

        assertTrue(
                ManagerDashboard.changeDriverAvailability(
                        "Free Driver", "OFFLINE"
                )
        );

        assertEquals("OFFLINE", driver.getStatus());

        assertTrue(
                ManagerDashboard.changeDriverAvailability(
                        "Free Driver", "AVAILABLE"
                )
        );

        assertEquals("AVAILABLE", driver.getStatus());
    }

    @Test
    void deliveryCanBeCompletedSuccessfully() {

        ManagerDashboard.getManagedDrivers().clear();
        OrderService.allOrders.clear();

        var driver = new ManagerDashboard.ManagedDriver(
                703, "Delivery Driver", "0593333333",
                "Car", "BUSY", 2, 8
        );

        ManagerDashboard.getManagedDrivers().add(driver);

        Order order = new Order(
                9002, new pk1.DomainLayer.Customer(1, "Test", "test@example.com", "Ramallah"), new pk1.DomainLayer.Restaurant(1, "Test", true, null), "Ramallah"
        );

        OrderService.allOrders.add(order);

        advanceToDelivery(order);
        getAssignedDriversMap().put(9002, 703);

        assertTrue(
                ManagerDashboard.completeDriverDelivery(
                        "Delivery Driver", 9002
                )
        );

        assertEquals(
                Order.OrderStatus.DELIVERED,
                order.getStatus()
        );

        assertNull(
                ManagerDashboard.getAssignedDriverId(9002)
        );

        assertEquals("AVAILABLE", driver.getStatus());

        assertFalse(
                ManagerDashboard.getDriverNotifications().isEmpty()
        );
    }

    @Test
    void deliveryCompletionRejectsWrongDriverAssignment() {

        ManagerDashboard.getManagedDrivers().clear();

        ManagerDashboard.getManagedDrivers().add(
                new ManagerDashboard.ManagedDriver(
                        704, "Driver One", "0594444444",
                        "Car", "BUSY", 2, 8
                )
        );

        ManagerDashboard.getManagedDrivers().add(
                new ManagerDashboard.ManagedDriver(
                        705, "Driver Two", "0595555555",
                        "Car", "BUSY", 3, 9
                )
        );

        Order order = new Order(
                9003, new pk1.DomainLayer.Customer(1, "Test", "test@example.com", "Ramallah"), new pk1.DomainLayer.Restaurant(1, "Test", true, null), "Ramallah"
        );

        OrderService.allOrders.add(order);

        getAssignedDriversMap().put(9003, 704);

        assertFalse(
                ManagerDashboard.completeDriverDelivery(
                        "Driver Two", 9003
                )
        );

        assertEquals(
                Order.OrderStatus.PENDING,
                order.getStatus()
        );
    }

    @Test
    void deliveredAndCancelledOrdersCannotBeCompletedAgain() {

        ManagerDashboard.getManagedDrivers().clear();

        ManagerDashboard.getManagedDrivers().add(
                new ManagerDashboard.ManagedDriver(
                        706, "Status Driver", "0596666666",
                        "Car", "BUSY", 2, 8
                )
        );

        Order delivered = new Order(
                9004, new pk1.DomainLayer.Customer(1, "Test", "test@example.com", "Ramallah"), new pk1.DomainLayer.Restaurant(1, "Test", true, null), "Ramallah"
        );

        advanceToDelivery(delivered);
        delivered.setStatus(Order.OrderStatus.DELIVERED);

        Order cancelled = new Order(
                9005, new pk1.DomainLayer.Customer(1, "Test", "test@example.com", "Ramallah"), new pk1.DomainLayer.Restaurant(1, "Test", true, null), "Ramallah"
        );

        cancelled.setStatus(Order.OrderStatus.CANCELLED);

        OrderService.allOrders.addAll(delivered, cancelled);

        getAssignedDriversMap().put(9004, 706);
        getAssignedDriversMap().put(9005, 706);

        assertFalse(
                ManagerDashboard.completeDriverDelivery(
                        "Status Driver", 9004
                )
        );

        assertFalse(
                ManagerDashboard.completeDriverDelivery(
                        "Status Driver", 9005
                )
        );
    }

    @Test
    void driverRemainsBusyWhenAnotherAssignmentExists() {

        ManagerDashboard.getManagedDrivers().clear();

        var driver = new ManagerDashboard.ManagedDriver(
                707, "Multiple Orders Driver", "0597777777",
                "Car", "BUSY", 2, 8
        );

        ManagerDashboard.getManagedDrivers().add(driver);

        Order firstOrder = new Order(
                9006, new pk1.DomainLayer.Customer(1, "Test", "test@example.com", "Ramallah"), new pk1.DomainLayer.Restaurant(1, "Test", true, null), "Ramallah"
        );

        Order secondOrder = new Order(
                9007, new pk1.DomainLayer.Customer(1, "Test", "test@example.com", "Ramallah"), new pk1.DomainLayer.Restaurant(1, "Test", true, null), "Ramallah"
        );

        advanceToDelivery(firstOrder);
        advanceToDelivery(secondOrder);
        OrderService.allOrders.addAll(firstOrder, secondOrder);

        getAssignedDriversMap().put(9006, 707);
        getAssignedDriversMap().put(9007, 707);

        assertTrue(
                ManagerDashboard.completeDriverDelivery(
                        "Multiple Orders Driver", 9006
                )
        );

        assertEquals("BUSY", driver.getStatus());

        assertEquals(
                Integer.valueOf(707),
                ManagerDashboard.getAssignedDriverId(9007)
        );
    }

    @Test
    void deliveryCompletionRejectsMissingOrder() {

        ManagerDashboard.getManagedDrivers().clear();

        ManagerDashboard.getManagedDrivers().add(
                new ManagerDashboard.ManagedDriver(
                        708, "Missing Order Driver", "0598888888",
                        "Car", "BUSY", 2, 8
                )
        );

        getAssignedDriversMap().put(9999, 708);

        assertFalse(
                ManagerDashboard.completeDriverDelivery(
                        "Missing Order Driver", 9999
                )
        );
    }
    private void advanceToDelivery(Order order) {
        order.setStatus(Order.OrderStatus.CONFIRMED);
        order.setStatus(Order.OrderStatus.PREPARING);
        order.setStatus(Order.OrderStatus.READY);
        order.setStatus(Order.OrderStatus.OUT_FOR_DELIVERY);
    }
}
