package pk1;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import pk1.PresentationLayer.DashBoard;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(value = 30, unit = TimeUnit.SECONDS)
public class DashBoardTest {

    private DashBoard dashboard;
    private Stage stage;

    @BeforeAll
    static void initializeJavaFX() throws Exception {
        Platform.setImplicitExit(false);
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException alreadyStarted) {
            // JavaFX was already initialized.
        }

        runOnFxThread(() -> null);
    }

    @BeforeEach
    void setUp() throws Exception {
        runOnFxThread(() -> {
            dashboard = new DashBoard();
            stage = new Stage();
            dashboard.showDashboard(stage);
            return null;
        });
    }

    @AfterEach
    void tearDown() throws Exception {
        runOnFxThread(() -> {
            if (stage != null) {
                stage.close();
            }
            return null;
        });
    }

    @AfterAll
    static void cleanUpJavaFX() {
        // Keep JavaFX toolkit alive for subsequent test classes in the same JVM.
    }

    // Run UI operations safely on the JavaFX thread.
    private static <T> T runOnFxThread(
            Callable<T> action
    ) throws Exception {

        if (Platform.isFxApplicationThread()) {
            return action.call();
        }

        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);

        return task.get(20, TimeUnit.SECONDS);
    }

    // Find all nodes of a particular type.
    private static <T extends Node> List<T> findNodes(
            Parent root,
            Class<T> type
    ) {
        List<T> result = new ArrayList<>();
        collectNodes(root, type, result);
        return result;
    }

    private static <T extends Node> void collectNodes(
            Node node,
            Class<T> type,
            List<T> result
    ) {
        if (type.isInstance(node)) {
            result.add(type.cast(node));
        }

        if (node instanceof Parent) {
            for (Node child :
                    ((Parent) node).getChildrenUnmodifiable()) {
                collectNodes(child, type, result);
            }
        }
    }

    private Button findButton(String text) {
        Scene scene = stage.getScene();

        return findNodes(scene.getRoot(), Button.class)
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

    private boolean containsLabel(String text) {
        return findNodes(
                stage.getScene().getRoot(),
                Label.class
        ).stream().anyMatch(label ->
                label.getText() != null &&
                        label.getText().contains(text)
        );
    }

    @Test
    void dashboardShouldOpenSuccessfully() throws Exception {
        runOnFxThread(() -> {
            assertNotNull(stage.getScene());

            assertEquals(
                    "Smart Food Delivery",
                    stage.getTitle()
            );

            assertTrue(stage.isShowing());
            return null;
        });
    }

    @Test
    void homePageShouldShowCategoriesAndPopularMeals()
            throws Exception {

        runOnFxThread(() -> {
            assertTrue(
                    containsLabel("Available Categories")
            );

            assertTrue(
                    containsLabel("Popular Meals")
            );

            return null;
        });
    }

    @Test
    void restaurantsButtonShouldDisplayRestaurants()
            throws Exception {

        runOnFxThread(() -> {
            findButton("Restaurants").fire();

            assertTrue(
                    containsLabel("Burger House")
            );

            assertTrue(
                    containsLabel("Pizza Land")
            );

            assertTrue(
                    containsLabel("Green Bowl")
            );

            return null;
        });
    }

    @Test
    void mealsButtonShouldDisplayMealCategories()
            throws Exception {

        runOnFxThread(() -> {
            findButton("Meals").fire();

            assertTrue(
                    containsLabel("Choose a Meal Category")
            );

            assertTrue(
                    containsLabel("Pizza")
            );

            return null;
        });
    }

    @Test
    void favoritesPageShouldShowEmptyMessage()
            throws Exception {

        runOnFxThread(() -> {
            assertEquals(0, DashBoard.getFavoriteCount());

            findButton("Favorites").fire();

            assertTrue(
                    containsLabel("No favorite meals added yet.")
            );

            return null;
        });
    }

    @Test
    void homeButtonShouldReturnToHomePage()
            throws Exception {

        runOnFxThread(() -> {
            findButton("Restaurants").fire();

            findButton("Home").fire();

            assertTrue(
                    containsLabel("Popular Meals")
            );

            return null;
        });
    }

    @Test
    void restaurantSearchShouldFilterCards()
            throws Exception {

        runOnFxThread(() -> {
            findButton("Restaurants").fire();

            TextField search = findNodes(
                    stage.getScene().getRoot(),
                    TextField.class
            ).stream().findFirst().orElseThrow();

            search.setText("Pizza");

            List<Node> cards = findNodes(
                    stage.getScene().getRoot(),
                    Parent.class
            ).stream()
                    .filter(n ->
                            "Pizza Land".equals(n.getUserData()) ||
                                    "Burger House".equals(n.getUserData())
                    )
                    .map(n -> (Node) n)
                    .toList();

            assertEquals(2, cards.size());

            Node pizza = cards.stream()
                    .filter(n -> "Pizza Land".equals(n.getUserData()))
                    .findFirst()
                    .orElseThrow();

            Node burger = cards.stream()
                    .filter(n -> "Burger House".equals(n.getUserData()))
                    .findFirst()
                    .orElseThrow();

            assertTrue(pizza.isVisible());
            assertFalse(burger.isVisible());

            search.clear();

            assertTrue(pizza.isVisible());
            assertTrue(burger.isVisible());

            return null;
        });
    }

    @Test
    void restaurantMenuShouldOpenFromCard()
            throws Exception {

        runOnFxThread(() -> {
            findButton("Restaurants").fire();

            Parent restaurantCard = findNodes(
                    stage.getScene().getRoot(),
                    Parent.class
            ).stream()
                    .filter(n ->
                            "Pizza Land".equals(n.getUserData())
                    )
                    .findFirst()
                    .orElseThrow();

            Button viewMenu = findNodes(
                    restaurantCard,
                    Button.class
            ).stream()
                    .filter(b ->
                            b.getText().contains("View Menu")
                    )
                    .findFirst()
                    .orElseThrow();

            viewMenu.fire();

            assertTrue(
                    containsLabel("Pizza Land Menu")
            );

            assertTrue(
                    containsLabel("Margherita Pizza")
            );

            return null;
        });
    }

    @Test
    void backButtonShouldReturnToRestaurants()
            throws Exception {

        runOnFxThread(() -> {
            findButton("Restaurants").fire();

            Parent restaurantCard = findNodes(
                    stage.getScene().getRoot(),
                    Parent.class
            ).stream()
                    .filter(n ->
                            "Burger House".equals(n.getUserData())
                    )
                    .findFirst()
                    .orElseThrow();

            findNodes(restaurantCard, Button.class)
                    .stream()
                    .filter(b ->
                            b.getText().contains("View Menu")
                    )
                    .findFirst()
                    .orElseThrow()
                    .fire();

            assertTrue(
                    containsLabel("Burger House Menu")
            );

            findButton("Back to Restaurants").fire();

            assertTrue(
                    containsLabel("Browse and order")
            );

            return null;
        });
    }
}