package pk1;

import javafx.application.Platform;
import javafx.scene.control.*;
import org.junit.jupiter.api.*;
import pk1.PresentationLayer.ManagerDashboard;
import pk1.PresentationLayer.OrdersPage;

import java.lang.reflect.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(30)
class OrdersPageExtraCoverageTest {

    private OrdersPage page;
    private String restaurant;
    private Object oldPage;
    private final Map<Object, Object> oldCart = new LinkedHashMap<>();

    @BeforeAll
    static void startFx() {
        Platform.setImplicitExit(false);

        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException ignored) {
        }
    }

    private static void fx(Callable<Void> action) throws Exception {
        FutureTask<Void> task = new FutureTask<>(action);
        Platform.runLater(task);
        task.get(25, TimeUnit.SECONDS);
    }

    private static Field field(String name) throws Exception {
        Field f = OrdersPage.class.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    @SuppressWarnings("unchecked")
    private static Map<Object, Object> cart() throws Exception {
        return (Map<Object, Object>) field("cart").get(null);
    }

    @SuppressWarnings("unchecked")
    private <T> T get(String name) throws Exception {
        return (T) field(name).get(page);
    }

    private Object call(
            String name,
            Class<?>[] types,
            Object... args
    ) throws Exception {

        Method m = OrdersPage.class.getDeclaredMethod(name, types);
        m.setAccessible(true);
        return m.invoke(page, args);
    }

    private Object call(String name) throws Exception {
        return call(name, new Class<?>[0]);
    }

    @BeforeEach
    void setup() throws Exception {
        fx(() -> {
            oldPage = field("currentPage").get(null);

            oldCart.putAll(cart());
            cart().clear();

            restaurant = ManagerDashboard.restaurantStatuses
                    .keySet()
                    .stream()
                    .filter(ManagerDashboard::isRestaurantOpen)
                    .findFirst()
                    .orElse(null);

            OrdersPage.createView();

            page = (OrdersPage) field("currentPage").get(null);

            return null;
        });
    }

    @AfterEach
    void cleanup() throws Exception {
        fx(() -> {
            cart().clear();
            cart().putAll(oldCart);

            field("currentPage").set(null, oldPage);

            return null;
        });
    }

    private void meal(double price) {
        Assumptions.assumeTrue(
                restaurant != null,
                "No open restaurant"
        );

        OrdersPage.addMeal(
                "Coverage Meal",
                price,
                null,
                restaurant
        );
    }

    @Test
    void distanceValidation() throws Exception {
        fx(() -> {
            meal(25);

            TextField distance = get("distanceField");
            Button create = get("createOrderButton");

            for (String invalid : List.of(
                    "-1", "abc", "NaN", "Infinity", ""
            )) {
                distance.setText(invalid);

                assertTrue(
                        Double.isNaN(
                                (Double) call("getDeliveryDistance")
                        )
                );

                assertTrue(create.isDisabled());
            }

            distance.setText("0");

            assertEquals(
                    0.0,
                    (Double) call("getDeliveryDistance"),
                    0.001
            );

            assertFalse(create.isDisabled());

            distance.setText(" 5.5 ");

            assertEquals(
                    5.5,
                    (Double) call("getDeliveryDistance"),
                    0.001
            );

            return null;
        });
    }

    @Test
    void scheduleValidation() throws Exception {
        fx(() -> {
            meal(25);

            ComboBox<String> type = get("orderTypeBox");
            DatePicker date = get("scheduledDate");
            TextField time = get("scheduledTime");
            Button create = get("createOrderButton");

            assertNull(call("getScheduledDateTime"));

            type.setValue("Scheduled");

            date.setValue(LocalDate.now().minusDays(1));
            call("refresh");

            assertTrue(
                    create.isDisabled(),
                    "Past date"
            );

            date.setValue(LocalDate.now().plusDays(2));
            time.setText("25:99");
            call("refresh");

            assertNull(call("getScheduledDateTime"));

            assertTrue(
                    create.isDisabled(),
                    "Invalid time"
            );

            time.setText("12:30");
            call("refresh");

            assertNotNull(call("getScheduledDateTime"));

            assertFalse(
                    create.isDisabled(),
                    "Valid schedule"
            );

            date.setValue(null);
            call("refresh");

            assertTrue(
                    create.isDisabled(),
                    "Missing date"
            );

            type.setValue("Standard");
            call("refresh");

            assertFalse(
                    create.isDisabled(),
                    "Standard order"
            );

            return null;
        });
    }

    @Test
    void pricingAndAdjustments() throws Exception {
        fx(() -> {
            meal(25);

            ComboBox<String> pricing = get("pricingBox");
            ComboBox<String> type = get("orderTypeBox");
            Label total = get("totalLabel");

            assertEquals("$29.00", total.getText());

            type.setValue("Express");
            call("refresh");

            assertEquals("$39.00", total.getText());

            pricing.setValue("Express");
            call("refresh");

            assertEquals("$39.00", total.getText());

            type.setValue("Standard");

            for (String p : List.of(
                    "Peak Hour", "Promotional", "Normal"
            )) {
                pricing.setValue(p);
                call("refresh");

                assertTrue(total.getText().startsWith("$"));
            }

            assertEquals(
                    "$0.00",
                    call(
                            "formatAdjustment",
                            new Class<?>[]{double.class},
                            0.001
                    )
            );

            assertEquals(
                    "+$2.50",
                    call(
                            "formatAdjustment",
                            new Class<?>[]{double.class},
                            2.5
                    )
            );

            assertEquals(
                    "-$2.50",
                    call(
                            "formatAdjustment",
                            new Class<?>[]{double.class},
                            -2.5
                    )
            );

            return null;
        });
    }

    @Test
    void restaurantValidation() throws Exception {
        fx(() -> {
            assertEquals(
                    false,
                    call(
                            "hasValidRestaurant",
                            new Class<?>[]{String.class},
                            (Object) null
                    )
            );

            assertEquals(
                    false,
                    call(
                            "hasValidRestaurant",
                            new Class<?>[]{String.class},
                            " "
                    )
            );

            assertEquals(
                    false,
                    call(
                            "hasValidRestaurant",
                            new Class<?>[]{String.class},
                            "__unknown__"
                    )
            );

            meal(25);

            assertEquals(
                    true,
                    call("isCartRestaurantOpen")
            );

            assertEquals(
                    restaurant,
                    call("getCartRestaurant")
            );

            return null;
        });
    }

    @Test
    void validStringPriceAndRefreshWithoutPage() throws Exception {
        fx(() -> {
            Assumptions.assumeTrue(restaurant != null);

            field("currentPage").set(null, null);

            OrdersPage.addOrderItem(
                    "String Price Meal",
                    "$ 25.00",
                    restaurant
            );

            assertEquals(1, cart().size());

            field("currentPage").set(null, page);

            call("refresh");

            assertEquals(
                    "$29.00",
                    ((Label) get("totalLabel")).getText()
            );

            return null;
        });
    }

    @Test
    void refreshBeforeViewConstruction() throws Exception {
        fx(() -> {
            OrdersPage unbuilt = new OrdersPage();

            Method refresh = OrdersPage.class
                    .getDeclaredMethod("refresh");

            refresh.setAccessible(true);

            assertDoesNotThrow(
                    () -> refresh.invoke(unbuilt)
            );

            return null;
        });
    }
}