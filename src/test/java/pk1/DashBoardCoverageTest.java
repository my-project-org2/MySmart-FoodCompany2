
package pk1;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import org.junit.jupiter.api.*;
import pk1.PresentationLayer.DashBoard;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class DashBoardCoverageTest {

    private DashBoard dashboard;
    private VBox content;
    private Map<String, Object> originalFavorites;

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
    void setUp() throws Exception {
        runOnFxThread(() -> {
            try {
                dashboard = new DashBoard();
                content = new VBox();

                Field contentField =
                        DashBoard.class.getDeclaredField("content");
                contentField.setAccessible(true);
                contentField.set(dashboard, content);

                Field favoritesField =
                        DashBoard.class.getDeclaredField("favoriteMeals");
                favoritesField.setAccessible(true);

                Map<String, Object> favorites =
                        (Map<String, Object>) favoritesField.get(null);

                originalFavorites = new LinkedHashMap<>(favorites);
                favorites.clear();

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @AfterEach
    void restoreFavorites() throws Exception {
        runOnFxThread(() -> {
            try {
                Field field =
                        DashBoard.class.getDeclaredField("favoriteMeals");
                field.setAccessible(true);

                Map<String, Object> favorites =
                        (Map<String, Object>) field.get(null);

                favorites.clear();
                favorites.putAll(originalFavorites);

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    void testDashboardCoverage() throws Exception {
        runOnFxThread(() -> {
            try {
                // 1. Image and category helper methods
                assertEquals("icecream.png",
                        invoke("getImageForCategory",
                                new Class[]{String.class}, (Object) null));

                assertEquals("burgere.png",
                        invoke("getImageForCategory",
                                new Class[]{String.class}, "Burgers"));

                assertEquals("margherita.png",
                        invoke("getImageForCategory",
                                new Class[]{String.class}, "Pizza"));

                assertEquals("pasta.png",
                        invoke("getImageForCategory",
                                new Class[]{String.class}, "Pasta"));

                assertEquals("chicken.png",
                        invoke("getImageForCategory",
                                new Class[]{String.class}, "Shawarma"));

                assertEquals("coffee.png",
                        invoke("getImageForCategory",
                                new Class[]{String.class}, "Coffee"));

                assertEquals("salad.png",
                        invoke("getImageForCategory",
                                new Class[]{String.class}, "Salads"));

                assertEquals("desserts.png",
                        invoke("getImageForCategory",
                                new Class[]{String.class}, "Desserts"));

                assertEquals("drinks.png",
                        invoke("getImageForCategory",
                                new Class[]{String.class}, "Drinks"));

                assertEquals("fries.png",
                        invoke("getImageForCategory",
                                new Class[]{String.class}, "Fries & Sides"));

                assertEquals("fried_chicken.png",
                        invoke("getImageForCategory",
                                new Class[]{String.class}, "Fried Chicken"));

                assertEquals("sushi.png",
                        invoke("getImageForCategory",
                                new Class[]{String.class}, "Sushi"));

                assertEquals("falafel.png",
                        invoke("getImageForCategory",
                                new Class[]{String.class}, "Falafel"));

                assertEquals("breakfast.png",
                        invoke("getImageForCategory",
                                new Class[]{String.class}, "Breakfast"));

                assertEquals("icecream.png",
                        invoke("getImageForCategory",
                                new Class[]{String.class}, "Ice Cream"));

                assertEquals("sandwich.png",
                        invoke("getImageForCategory",
                                new Class[]{String.class}, "Sandwiches"));

                assertEquals("icecream.png",
                        invoke("getImageForCategory",
                                new Class[]{String.class}, "Unknown"));

                // 2. Missing image resources
                javafx.scene.image.ImageView image =
                        (javafx.scene.image.ImageView) invoke(
                                "createImage",
                                new Class[]{String.class, double.class, double.class},
                                "missing-test-image.png", 100.0, 80.0
                        );

                assertNotNull(image);
                assertNull(image.getImage());

                StackPane imageArea =
                        (StackPane) invoke(
                                "createRestaurantImageArea",
                                new Class[]{String.class, String.class},
                                "missing-test-image.png", "🍔"
                        );

                assertNotNull(imageArea);
                assertFalse(imageArea.getChildren().isEmpty());

                // 3. Category cards
                VBox normalCategory =
                        (VBox) invoke(
                                "createCategoryCard",
                                new Class[]{
                                        String.class, String.class,
                                        String.class, boolean.class
                                },
                                "🍔", "Burgers",
                                "missing-test-image.png", false
                        );

                assertNotNull(normalCategory);

                VBox clickableCategory =
                        (VBox) invoke(
                                "createCategoryCard",
                                new Class[]{
                                        String.class, String.class,
                                        String.class, boolean.class
                                },
                                "🍕", "Pizza",
                                "missing-test-image.png", true
                        );

                assertNotNull(clickableCategory);
                assertTrue(clickableCategory.getChildren().size() >= 2);

                // 4. Main content sections
                invoke("showHome", new Class[]{});
                assertFalse(content.getChildren().isEmpty());

                invoke("showAllCategories", new Class[]{});
                assertFalse(content.getChildren().isEmpty());

                // 5. Category meals - all switch cases
                String[] categories = {
                        "Burgers", "Pizza", "Pasta", "Shawarma",
                        "Coffee", "Salads", "Desserts", "Drinks",
                        "Fries & Sides", "Fried Chicken", "Sushi",
                        "Falafel", "Breakfast", "Ice Cream",
                        "Sandwiches", "Unknown"
                };

                for (String category : categories) {
                    invoke("showCategoryMeals",
                            new Class[]{String.class}, category);

                    assertFalse(content.getChildren().isEmpty(),
                            "Category page should be created: " + category);
                }

                // 6. Restaurant menu pages
                String[] restaurants = {
                        "Burger House", "Pizza Land", "Pasta Bella",
                        "Green Bowl", "The Coffee Spot",
                        "Shawarma City", "Unknown Restaurant"
                };

                for (String restaurant : restaurants) {
                    invoke("showRestaurantMenu",
                            new Class[]{String.class}, restaurant);

                    assertFalse(content.getChildren().isEmpty(),
                            "Restaurant page should be created: " + restaurant);
                }

                // 7. Restaurants page and search filtering
                invoke("showRestaurants", new Class[]{});

                assertEquals(3, content.getChildren().size());

                HBox searchRow = (HBox) content.getChildren().get(1);
                TextField searchField =
                        (TextField) searchRow.getChildren().get(0);

                GridPane grid =
                        (GridPane) content.getChildren().get(2);

                assertEquals(6, grid.getChildren().size());

                searchField.setText("Burger");

                long visibleAfterSearch = grid.getChildren()
                        .stream()
                        .filter(Node::isVisible)
                        .count();

                assertEquals(1, visibleAfterSearch);

                searchField.setText("");

                long visibleAfterClear = grid.getChildren()
                        .stream()
                        .filter(Node::isVisible)
                        .count();

                assertEquals(6, visibleAfterClear);

                // 8. Favorites - empty list
                assertEquals(0, DashBoard.getFavoriteCount());

                invoke("showFavorites", new Class[]{});
                assertFalse(content.getChildren().isEmpty());

                // 9. Favorites - populated list
                Field favoritesField =
                        DashBoard.class.getDeclaredField("favoriteMeals");
                favoritesField.setAccessible(true);

                Map<String, Object> favorites =
                        (Map<String, Object>) favoritesField.get(null);

                Class<?> favoriteClass =
                        Class.forName("pk1.PresentationLayer.DashBoard$FavoriteMeal");

                Constructor<?> constructor =
                        favoriteClass.getDeclaredConstructor(
                                String.class, String.class,
                                String.class, String.class
                        );

                constructor.setAccessible(true);

                Object favorite = constructor.newInstance(
                        "Test Burger",
                        "Test description",
                        "$5.00",
                        "missing.png"
                );

                favorites.put("Test Burger", favorite);

                assertEquals(1, DashBoard.getFavoriteCount());

                invoke("showFavorites", new Class[]{});

                FlowPane favoriteCards =
                        (FlowPane) content.getChildren().get(1);

                assertEquals(1, favoriteCards.getChildren().size());

                // 10. Shared UI helpers
                Button menuButton =
                        (Button) invoke(
                                "createMenuButton",
                                new Class[]{
                                        String.class,
                                        String.class,
                                        boolean.class
                                },
                                "⌂", "Home", true
                        );

                assertNotNull(menuButton);

                invoke("selectMenu",
                        new Class[]{Button.class}, menuButton);

                HBox topBar =
                        (HBox) invoke("createTopBar", new Class[]{});

                assertNotNull(topBar);

                Label title =
                        (Label) invoke(
                                "createSectionTitle",
                                new Class[]{String.class}, "Test Title"
                        );

                assertEquals("Test Title", title.getText());

                Button lightButton =
                        (Button) invoke(
                                "createLightButton",
                                new Class[]{String.class}, "Back"
                        );

                assertEquals("Back", lightButton.getText());

                // 11. Popular sections and cards
                VBox popularSection =
                        (VBox) invoke("createPopularSection", new Class[]{});

                assertFalse(popularSection.getChildren().isEmpty());

                VBox popularCard =
                        (VBox) invoke(
                                "createPopularCard",
                                new Class[]{
                                        String.class, String.class,
                                        String.class, String.class
                                },
                                "Test Meal", "Description",
                                "$5.00", "missing.png"
                        );

                assertNotNull(popularCard);

                VBox restaurantCard =
                        (VBox) invoke(
                                "createRestaurantCard",
                                new Class[]{
                                        String.class, String.class,
                                        String.class, String.class,
                                        String.class, String.class
                                },
                                "Burger House", "Burgers",
                                "4.7", "25 - 35 min",
                                "missing.png", "🍔"
                        );

                assertNotNull(restaurantCard);

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    private Object invoke(String methodName,
                          Class<?>[] parameterTypes,
                          Object... args) throws Exception {

        Method method =
                DashBoard.class.getDeclaredMethod(
                        methodName, parameterTypes
                );

        method.setAccessible(true);

        return method.invoke(dashboard, args);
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

        assertTrue(latch.await(30, TimeUnit.SECONDS),
                "JavaFX operation timed out");

        if (error.get() != null) {
            throw new AssertionError("JavaFX test failed", error.get());
        }
    }
}
