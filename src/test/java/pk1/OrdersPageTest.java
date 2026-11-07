
package pk1;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@Timeout(value = 30, unit = TimeUnit.SECONDS)
public class OrdersPageTest {

    private Parent root;
    private String restaurant;

    @BeforeAll
    static void startJavaFX() throws Exception {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException ignored) {
            // JavaFX is already running.
        }

        Platform.setImplicitExit(false);
        fx(() -> null);
    }

    @BeforeEach
    void setUp() throws Exception {
        fx(() -> {
            clearCart();

            OrdersPage.setBackToMealsAction(null);

            restaurant = ManagerDashboard.restaurantStatuses
                    .keySet()
                    .stream()
                    .filter(ManagerDashboard::isRestaurantOpen)
                    .findFirst()
                    .orElse(null);

            root = OrdersPage.createView();

            return null;
        });
    }

    @AfterEach
    void tearDown() throws Exception {
        fx(() -> {
            clearCart();

            OrdersPage.setBackToMealsAction(null);

            Field currentPage =
                    OrdersPage.class.getDeclaredField(
                            "currentPage"
                    );

            currentPage.setAccessible(true);
            currentPage.set(null, null);

            return null;
        });
    }

    private static <T> T fx(Callable<T> action)
            throws Exception {

        if (Platform.isFxApplicationThread()) {
            return action.call();
        }

        FutureTask<T> task = new FutureTask<>(action);

        Platform.runLater(task);

        return task.get(25, TimeUnit.SECONDS);
    }

    private static void clearCart() throws Exception {
        Field field =
                OrdersPage.class.getDeclaredField("cart");

        field.setAccessible(true);

        Map<?, ?> cart = (Map<?, ?>) field.get(null);
        cart.clear();
    }

    private void requireOpenRestaurant() {
        assumeTrue(
                restaurant != null,
                "No open restaurant is configured"
        );
    }

    private void addMeal(String name, double price) {
        OrdersPage.addMeal(
                name,
                price,
                null,
                restaurant
        );
    }

    private static <T extends Node> List<T> findNodes(
            Node node,
            Class<T> type
    ) {
        List<T> result = new ArrayList<>();
        collect(node, type, result);
        return result;
    }

    private static <T extends Node> void collect(
            Node node,
            Class<T> type,
            List<T> result
    ) {
        if (node == null) {
            return;
        }

        if (type.isInstance(node)) {
            result.add(type.cast(node));
        }

        if (node instanceof ScrollPane scrollPane) {
            collect(scrollPane.getContent(), type, result);
        }

        if (node instanceof Parent parent) {
            for (Node child :
                    parent.getChildrenUnmodifiable()) {

                collect(child, type, result);
            }
        }
    }

    private boolean hasLabel(String text) {
        return findNodes(root, Label.class)
                .stream()
                .anyMatch(label ->
                        label.getText() != null
                                && label.getText().contains(text)
                );
    }

    private Button button(String text) {
        return findNodes(root, Button.class)
                .stream()
                .filter(b -> b.getText() != null)
                .filter(b -> b.getText().contains(text))
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError(
                                "Button not found: " + text
                        )
                );
    }

    private long countLabels(String exactText) {
        return findNodes(root, Label.class)
                .stream()
                .filter(label ->
                        exactText.equals(label.getText())
                )
                .count();
    }

    @Test
    void pageShouldOpenSuccessfully() throws Exception {
        fx(() -> {
            assertNotNull(root);
            assertTrue(hasLabel("My Orders"));
            assertTrue(hasLabel("Order Summary"));
            assertTrue(hasLabel("Delivery Policy"));
            return null;
        });
    }

    @Test
    void emptyCartShouldShowMessage() throws Exception {
        fx(() -> {
            assertTrue(hasLabel("Your order is empty"));
            assertTrue(hasLabel("0 ITEMS"));
            assertTrue(hasLabel("No active order"));

            assertTrue(
                    button("Create New Order").isDisabled()
            );

            return null;
        });
    }

    @Test
    void emptyCartShouldHaveZeroTotal() throws Exception {
        fx(() -> {
            assertTrue(
                    countLabels("$0.00") >= 3
            );

            return null;
        });
    }

    @Test
    void addingMealShouldUpdateCart() throws Exception {
        fx(() -> {
            requireOpenRestaurant();

            addMeal("Test Burger", 10.00);

            assertTrue(hasLabel("Test Burger"));
            assertTrue(hasLabel("1 ITEMS"));
            assertTrue(hasLabel("$12.50"));

            return null;
        });
    }

    @Test
    void addingSameMealShouldIncreaseQuantity()
            throws Exception {

        fx(() -> {
            requireOpenRestaurant();

            addMeal("Test Pizza", 8.00);
            addMeal("Test Pizza", 8.00);

            assertTrue(hasLabel("2 ITEMS"));
            assertTrue(hasLabel("$16.00"));
            assertTrue(hasLabel("$18.50"));

            return null;
        });
    }

    @Test
    void addingDifferentMealsShouldUpdateTotal()
            throws Exception {

        fx(() -> {
            requireOpenRestaurant();

            addMeal("Test Coffee", 5.00);
            addMeal("Test Cake", 7.00);

            assertTrue(hasLabel("2 ITEMS"));
            assertTrue(hasLabel("Test Coffee"));
            assertTrue(hasLabel("Test Cake"));
            assertTrue(hasLabel("$14.50"));

            return null;
        });
    }

    @Test
    void deliveryShouldBeFreeAtThirtyDollars()
            throws Exception {

        fx(() -> {
            requireOpenRestaurant();

            addMeal("Test Family Meal", 30.00);

            assertTrue(hasLabel("1 ITEMS"));
            assertTrue(hasLabel("$30.00"));
            assertTrue(
                    countLabels("$0.00") >= 1
            );

            return null;
        });
    }

    @Test
    void deliveryShouldBeFreeAboveThirtyDollars()
            throws Exception {

        fx(() -> {
            requireOpenRestaurant();

            addMeal("Test Large Meal", 45.00);

            assertTrue(hasLabel("$45.00"));
            assertTrue(
                    countLabels("$0.00") >= 1
            );

            return null;
        });
    }

    @Test
    void plusButtonShouldIncreaseQuantity()
            throws Exception {

        fx(() -> {
            requireOpenRestaurant();

            addMeal("Test Sandwich", 6.00);

            button("+").fire();

            assertTrue(hasLabel("2 ITEMS"));
            assertTrue(hasLabel("$12.00"));
            assertTrue(hasLabel("$14.50"));

            return null;
        });
    }

    @Test
    void minusButtonShouldDecreaseQuantity()
            throws Exception {

        fx(() -> {
            requireOpenRestaurant();

            addMeal("Test Salad", 7.00);
            addMeal("Test Salad", 7.00);

            button("-").fire();

            assertTrue(hasLabel("1 ITEMS"));
            assertTrue(hasLabel("$9.50"));

            return null;
        });
    }

    @Test
    void minusButtonShouldRemoveLastItem()
            throws Exception {

        fx(() -> {
            requireOpenRestaurant();

            addMeal("Test Soup", 5.00);

            button("-").fire();

            assertTrue(hasLabel("0 ITEMS"));
            assertTrue(hasLabel("Your order is empty"));

            return null;
        });
    }

    @Test
    void removeButtonShouldDeleteMeal()
            throws Exception {

        fx(() -> {
            requireOpenRestaurant();

            addMeal("Test Fries", 4.00);

            button("✕").fire();

            assertTrue(hasLabel("0 ITEMS"));
            assertTrue(hasLabel("Your order is empty"));

            return null;
        });
    }

    @Test
    void addingMealShouldEnableCreateOrder()
            throws Exception {

        fx(() -> {
            requireOpenRestaurant();

            addMeal("Test Pasta", 15.00);

            assertFalse(
                    button("Create New Order").isDisabled()
            );

            return null;
        });
    }

    @Test
    void addMoreButtonShouldCallBackAction()
            throws Exception {

        fx(() -> {
            AtomicInteger calls = new AtomicInteger();

            OrdersPage.setBackToMealsAction(
                    calls::incrementAndGet
            );

            button("Add More Items").fire();

            assertEquals(1, calls.get());

            return null;
        });
    }

    @Test
    void orderCountShouldNotChangeWhenAddingMeals()
            throws Exception {

        fx(() -> {
            requireOpenRestaurant();

            int before = OrdersPage.getOrderCount();

            addMeal("Test Wrap", 9.00);

            assertEquals(
                    before,
                    OrdersPage.getOrderCount()
            );

            return null;
        });
    }
}
