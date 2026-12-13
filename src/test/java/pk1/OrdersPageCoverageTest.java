
package pk1;

import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import org.junit.jupiter.api.*;
import pk1.PresentationLayer.ManagerDashboard;
import pk1.PresentationLayer.OrdersPage;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class OrdersPageCoverageTest {

    private Map<String, Object> originalCart;
    private int originalTotalOrders;
    private int originalOrderNumber;
    private Object originalCurrentPage;
    private Object originalBackAction;
    private boolean originalRestaurantStatus;

    @BeforeAll
    static void startJavaFX() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException alreadyStarted) {
            latch.countDown();
        }

        assertTrue(latch.await(10, TimeUnit.SECONDS));
        Platform.setImplicitExit(false);
    }

    @BeforeEach
    void saveState() throws Exception {
        runOnFxThread(() -> {
            try {
                Map<String, Object> cart = getStaticMap("cart");
                originalCart = new LinkedHashMap<>(cart);
                cart.clear();

                originalTotalOrders = getStaticInt("totalOrders");
                originalOrderNumber = getStaticInt("orderNumber");

                originalCurrentPage = getStaticField("currentPage");
                originalBackAction = getStaticField("backToMeals");

                originalRestaurantStatus =
                        ManagerDashboard.isRestaurantOpen("Burger House");

                ManagerDashboard.setRestaurantOpen(
                        "Burger House", true
                );

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @AfterEach
    void restoreState() throws Exception {
        runOnFxThread(() -> {
            try {
                Map<String, Object> cart = getStaticMap("cart");
                cart.clear();
                cart.putAll(originalCart);

                setStaticField("totalOrders", originalTotalOrders);
                setStaticField("orderNumber", originalOrderNumber);
                setStaticField("currentPage", originalCurrentPage);
                setStaticField("backToMeals", originalBackAction);

                ManagerDashboard.setRestaurantOpen(
                        "Burger House", originalRestaurantStatus
                );

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    void testCartAndPageInteractions() throws Exception {
        runOnFxThread(() -> {
            try {
                Parent root = OrdersPage.createView();

                assertNotNull(root);

                Object page = getStaticField("currentPage");
                assertNotNull(page);

                OrdersPage.addMeal(
                        "Test Burger",
                        5.00,
                        "missing-image.png",
                        "Burger House"
                );

                Map<String, Object> cart = getStaticMap("cart");

                assertEquals(1, cart.size());

                Object item = cart.values().iterator().next();

                assertEquals(1, getIntField(item, "quantity"));
                assertEquals("Test Burger", getField(item, "name"));

                OrdersPage.addMeal(
                        "Test Burger",
                        5.00,
                        "missing-image.png",
                        "Burger House"
                );

                assertEquals(2, getIntField(item, "quantity"));

                VBox itemsContainer =
                        (VBox) getPageField(page, "itemsContainer");

                assertEquals(1, itemsContainer.getChildren().size());

                HBox mealCard =
                        (HBox) itemsContainer.getChildren().get(0);

                HBox controls =
                        (HBox) mealCard.getChildren().get(2);

                Button minus = (Button) controls.getChildren().get(0);
                Label quantity = (Label) controls.getChildren().get(1);
                Button plus = (Button) controls.getChildren().get(2);

                assertEquals("2", quantity.getText());

                plus.fire();

                assertEquals(3, getIntField(item, "quantity"));

                minus.fire();

                assertEquals(2, getIntField(item, "quantity"));

                assertEquals("$10.00",
                        ((Label) getPageField(page, "subtotalLabel")).getText());

                assertEquals("$2.50",
                        ((Label) getPageField(page, "deliveryLabel")).getText());

                assertEquals("$12.50",
                        ((Label) getPageField(page, "totalLabel")).getText());

                assertEquals("2 ITEMS",
                        ((Label) getPageField(page, "itemCountLabel")).getText());

                minus.fire();
                assertEquals(1, getIntField(item, "quantity"));

                minus.fire();

                assertTrue(cart.isEmpty());

                assertEquals(1, itemsContainer.getChildren().size());
                assertTrue(
                        itemsContainer.getChildren().get(0) instanceof Label
                );

                assertEquals("$0.00",
                        ((Label) getPageField(page, "subtotalLabel")).getText());

                assertEquals("$0.00",
                        ((Label) getPageField(page, "deliveryLabel")).getText());

                assertEquals("$0.00",
                        ((Label) getPageField(page, "totalLabel")).getText());

                OrdersPage.addMeal(
                        "Second Burger",
                        6.00,
                        "missing-image.png",
                        "Burger House"
                );

                mealCard = (HBox) itemsContainer.getChildren().get(0);

                Button remove =
                        (Button) mealCard.getChildren().get(3);

                remove.fire();

                assertTrue(cart.isEmpty());

                AtomicReference<Boolean> callbackCalled =
                        new AtomicReference<>(false);

                OrdersPage.setBackToMealsAction(
                        () -> callbackCalled.set(true)
                );

                HBox main = (HBox) ((VBox) root).getChildren().get(1);
                VBox left = (VBox) main.getChildren().get(0);

                Button addMore =
                        (Button) left.getChildren().get(3);

                addMore.fire();

                assertTrue(callbackCalled.get());

                assertEquals(0.0, invokeDeliveryFee(page, 0.0));
                assertEquals(2.50, invokeDeliveryFee(page, 1.0));
                assertEquals(2.50, invokeDeliveryFee(page, 29.99));
                assertEquals(0.0, invokeDeliveryFee(page, 30.0));
                assertEquals(0.0, invokeDeliveryFee(page, 50.0));

                Button createOrder =
                        (Button) getPageField(page, "createOrderButton");

                assertTrue(createOrder.isDisabled());

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    void testCartKeyAndRestaurantValidationHelpers() throws Exception {
        runOnFxThread(() -> {
            try {
                assertEquals(
                        "Burger House::Classic Burger",
                        invokeStatic(
                                "createCartKey",
                                new Class[]{String.class, String.class},
                                "Burger House",
                                "Classic Burger"
                        )
                );

                assertTrue((Boolean) invokeStatic(
                        "hasValidRestaurant",
                        new Class[]{String.class},
                        "Burger House"
                ));

                assertFalse((Boolean) invokeStatic(
                        "hasValidRestaurant",
                        new Class[]{String.class},
                        (Object) null
                ));

                assertFalse((Boolean) invokeStatic(
                        "hasValidRestaurant",
                        new Class[]{String.class},
                        "   "
                ));

                assertFalse((Boolean) invokeStatic(
                        "hasValidRestaurant",
                        new Class[]{String.class},
                        "Unknown Restaurant"
                ));

                assertNull(invokeStatic(
                        "getCartRestaurant",
                        new Class[]{}
                ));

                assertFalse((Boolean) invokeStatic(
                        "isCartRestaurantOpen",
                        new Class[]{}
                ));

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    void testAddOrderItemWithValidPriceAndRestaurant() throws Exception {
        runOnFxThread(() -> {
            try {
                Parent root = OrdersPage.createView();
                assertNotNull(root);

                OrdersPage.addOrderItem(
                        "Test Ice Cream",
                        "$7.50",
                        "Burger House"
                );

                Map<String, Object> cart = getStaticMap("cart");

                assertEquals(1, cart.size());

                assertTrue(cart.containsKey(
                        "Burger House::Test Ice Cream"
                ));

                Object item = cart.get(
                        "Burger House::Test Ice Cream"
                );

                assertNotNull(item);

                assertEquals(
                        "Test Ice Cream",
                        getField(item, "name")
                );

                assertEquals(
                        1,
                        getIntField(item, "quantity")
                );

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    private static double invokeDeliveryFee(
            Object page,
            double subtotal) throws Exception {

        Method method = OrdersPage.class.getDeclaredMethod(
                "calculateDeliveryFee", double.class
        );

        method.setAccessible(true);

        return (double) method.invoke(page, subtotal);
    }

    private static Object invokeStatic(
            String name,
            Class<?>[] parameterTypes,
            Object... args) throws Exception {

        Method method = OrdersPage.class.getDeclaredMethod(
                name, parameterTypes
        );

        method.setAccessible(true);

        return method.invoke(null, args);
    }

    private static Object getPageField(
            Object page,
            String name) throws Exception {

        Field field = OrdersPage.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(page);
    }

    private static Object getField(
            Object object,
            String name) throws Exception {

        Field field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(object);
    }

    private static int getIntField(
            Object object,
            String name) throws Exception {

        return (int) getField(object, name);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> getStaticMap(
            String name) throws Exception {

        return (Map<String, Object>) getStaticField(name);
    }

    private static Object getStaticField(
            String name) throws Exception {

        Field field = OrdersPage.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(null);
    }

    private static int getStaticInt(
            String name) throws Exception {

        return (int) getStaticField(name);
    }

    private static void setStaticField(
            String name,
            Object value) throws Exception {

        Field field = OrdersPage.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }

    private static void runOnFxThread(Runnable action)
            throws Exception {

        if (Platform.isFxApplicationThread()) {
            action.run();
            return;
        }

        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();

        Platform.runLater(() -> {
            try {
                action.run();
            } catch (Throwable e) {
                error.set(e);
            } finally {
                latch.countDown();
            }
        });

        assertTrue(
                latch.await(30, TimeUnit.SECONDS),
                "JavaFX operation timed out"
        );

        if (error.get() != null) {
            throw new AssertionError(
                    "JavaFX test failed",
                    error.get()
            );
        }
    }
}
