
package pk1;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.Duration;

import org.junit.jupiter.api.*;
import pk1.PresentationLayer.ManagerDashboard;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class ManagerDashboardMenuUITest {

    private List<ManagerDashboard.MealItem> originalMeals;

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
    void saveMeals() throws Exception {
        runOnFxThread(() -> {
            originalMeals = new ArrayList<>(
                    ManagerDashboard.customMenuItems
            );

            ManagerDashboard.customMenuItems.clear();
        });
    }

    @AfterEach
    void restoreMeals() throws Exception {
        runOnFxThread(() -> {
            ManagerDashboard.customMenuItems.setAll(originalMeals);
        });
    }

    @Test
    void testMenuManagementActions() throws Exception {

        runOnFxThread(() -> {

            try {
                ManagerDashboard dashboard =
                        new ManagerDashboard();

                Method method =
                        ManagerDashboard.class.getDeclaredMethod(
                                "createMenuManagementSection"
                        );

                method.setAccessible(true);

                VBox section = (VBox) method.invoke(dashboard);

                ComboBox<String> restaurantBox =
                        (ComboBox<String>) section.getChildren().get(2);

                TextField nameField =
                        (TextField) section.getChildren().get(3);

                TextField priceField =
                        (TextField) section.getChildren().get(4);

                ComboBox<String> categoryBox =
                        (ComboBox<String>) section.getChildren().get(5);

                Button addButton =
                        (Button) section.getChildren().get(6);

                HBox editButtons =
                        (HBox) section.getChildren().get(7);

                Button updateButton =
                        (Button) editButtons.getChildren().get(0);

                Button deleteButton =
                        (Button) editButtons.getChildren().get(1);

                Button clearButton =
                        (Button) editButtons.getChildren().get(2);

                TableView<ManagerDashboard.MealItem> table =
                        (TableView<ManagerDashboard.MealItem>)
                                section.getChildren().get(11);

                assertNotNull(restaurantBox.getValue());

                // 1. Add a valid meal.
                nameField.setText("Test Burger");
                priceField.setText("12.50");
                categoryBox.setValue("Burgers");

                fireAndDismiss(addButton);

                assertEquals(
                        1,
                        ManagerDashboard.customMenuItems.size()
                );

                assertEquals(
                        "Test Burger",
                        ManagerDashboard.customMenuItems.get(0).getName()
                );

                // 2. Reject a duplicate meal.
                nameField.setText("Test Burger");
                priceField.setText("15");
                categoryBox.setValue("Burgers");

                fireAndDismiss(addButton);

                assertEquals(
                        1,
                        ManagerDashboard.customMenuItems.size()
                );

                // 3. Reject an invalid price.
                nameField.setText("Invalid Price Meal");
                priceField.setText("-5");
                categoryBox.setValue("Burgers");

                fireAndDismiss(addButton);

                assertEquals(
                        1,
                        ManagerDashboard.customMenuItems.size()
                );

                // 4. Select and update the meal.
                table.getSelectionModel().selectFirst();

                assertFalse(updateButton.isDisabled());
                assertFalse(deleteButton.isDisabled());

                nameField.setText("Updated Burger");
                priceField.setText("18.75");
                categoryBox.setValue("Fries & Sides");

                fireAndDismiss(updateButton);

                ManagerDashboard.MealItem updated =
                        ManagerDashboard.customMenuItems.get(0);

                assertEquals("Updated Burger", updated.getName());

                assertEquals(
                        18.75,
                        updated.getPrice(),
                        0.001
                );

                assertEquals(
                        "Fries & Sides",
                        updated.getCategory()
                );

                // 5. Clear the form.
                table.getSelectionModel().selectFirst();

                clearButton.fire();

                assertTrue(nameField.getText().isEmpty());
                assertTrue(priceField.getText().isEmpty());
                assertTrue(updateButton.isDisabled());
                assertTrue(deleteButton.isDisabled());

                // 6. Select the meal and cancel deletion.
                table.getSelectionModel().selectFirst();

                fireAndDismiss(deleteButton, "Cancel", 1);

                assertEquals(
                        1,
                        ManagerDashboard.customMenuItems.size()
                );

                // 7. Confirm deletion.
                table.getSelectionModel().selectFirst();

                fireAndDismiss(deleteButton, "OK", 2);

                assertTrue(
                        ManagerDashboard.customMenuItems.isEmpty()
                );

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    // Close information and confirmation dialogs.

    private static void fireAndDismiss(Button button) {
        fireAndDismiss(button, "OK", 1);
    }

    private static void fireAndDismiss(
            Button button,
            String dialogButtonText) {

        fireAndDismiss(button, dialogButtonText, 1);
    }

    private static void fireAndDismiss(
            Button button,
            String dialogButtonText,
            int dialogsToClose) {

        dismissDialogWhenReady(
                dialogButtonText,
                dialogsToClose,
                0
        );

        button.fire();
    }

    private static void dismissDialogWhenReady(
            String buttonText,
            int remaining,
            int attempts) {

        if (remaining <= 0 || attempts >= 100) {
            return;
        }

        PauseTransition pause =
                new PauseTransition(Duration.millis(100));

        pause.setOnFinished(event -> {

            boolean closed = false;

            for (Window window :
                    new ArrayList<>(Window.getWindows())) {

                if (!window.isShowing()
                        || window.getScene() == null) {
                    continue;
                }

                Parent root = window.getScene().getRoot();

                DialogPane pane = null;

                if (root instanceof DialogPane) {
                    pane = (DialogPane) root;
                } else {
                    Node dialogNode = root.lookup(".dialog-pane");

                    if (dialogNode instanceof DialogPane) {
                        pane = (DialogPane) dialogNode;
                    }
                }

                if (pane == null) {
                    continue;
                }

                ButtonType type =
                        "Cancel".equalsIgnoreCase(buttonText)
                                ? ButtonType.CANCEL
                                : ButtonType.OK;

                Node dialogButton = pane.lookupButton(type);

                if (dialogButton instanceof Button) {
                    ((Button) dialogButton).fire();
                    closed = true;
                    break;
                }
            }

            if (closed) {
                dismissDialogWhenReady(
                        buttonText,
                        remaining - 1,
                        0
                );
            } else {
                dismissDialogWhenReady(
                        buttonText,
                        remaining,
                        attempts + 1
                );
            }
        });

        pause.play();
    }

    // Run JavaFX operations on the JavaFX application thread.

    private static void runOnFxThread(Runnable action)
            throws Exception {

        if (Platform.isFxApplicationThread()) {
            action.run();
            return;
        }

        CountDownLatch latch = new CountDownLatch(1);

        AtomicReference<Throwable> error =
                new AtomicReference<>();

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
                latch.await(20, TimeUnit.SECONDS),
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
