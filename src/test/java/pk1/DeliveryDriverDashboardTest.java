package pk1;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import pk1.PresentationLayer.DeliveryDriverDashboard;
import pk1.PresentationLayer.LoginFrame;
import pk1.PresentationLayer.ManagerDashboard;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(value = 40, unit = TimeUnit.SECONDS)
public class DeliveryDriverDashboardTest {

    private Stage stage;
    private DeliveryDriverDashboard dashboard;

    private String oldUsername;
    private List<ManagerDashboard.ManagedDriver> oldDrivers;

    private static final String TEST_DRIVER =
            "CoverageTestDriver";

    @BeforeAll
    static void startJavaFX() throws Exception {
        Platform.setImplicitExit(false);
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException ignored) {
            // JavaFX already started
        }

        fx(() -> null);
    }

    @BeforeEach
    void setUp() throws Exception {
        fx(() -> {
            oldUsername = LoginFrame.currentUsername;

            oldDrivers = new ArrayList<>(
                    ManagerDashboard.getManagedDrivers()
            );

            ManagerDashboard.getManagedDrivers().clear();

            LoginFrame.currentUsername = TEST_DRIVER;

            dashboard = new DeliveryDriverDashboard();
            stage = new Stage();

            dashboard.showDashboard(stage);

            return null;
        });
    }

    @AfterEach
    void tearDown() throws Exception {
        fx(() -> {
            if (stage != null) {
                stage.close();
            }

            ManagerDashboard.getManagedDrivers().clear();
            ManagerDashboard.getManagedDrivers()
                    .addAll(oldDrivers);

            LoginFrame.currentUsername = oldUsername;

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

    private static <T extends Node> List<T> findNodes(
            Node root,
            Class<T> type
    ) {
        List<T> result = new ArrayList<>();
        collect(root, type, result);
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

        if (node instanceof javafx.scene.control.ScrollPane scrollPane) {
            collect(scrollPane.getContent(), type, result);
        }

        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                collect(child, type, result);
            }
        }
    }

    private List<Button> buttons() {
        return findNodes(
                stage.getScene().getRoot(),
                Button.class
        );
    }

    private Button button(String text) {
        return buttons().stream()
                .filter(b -> b.getText() != null)
                .filter(b -> b.getText().contains(text))
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError(
                                "Button not found: " + text
                        )
                );
    }

    private boolean hasLabel(String text) {
        return findNodes(
                stage.getScene().getRoot(),
                Label.class
        ).stream().anyMatch(label ->
                label.getText() != null &&
                        label.getText().contains(text)
        );
    }

    private ManagerDashboard.ManagedDriver testDriver() {
        return ManagerDashboard.getManagedDrivers()
                .stream()
                .filter(d -> d.getName()
                        .equals(TEST_DRIVER))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void dashboardShouldOpenSuccessfully()
            throws Exception {

        fx(() -> {
            assertNotNull(stage.getScene());
            assertTrue(stage.isShowing());

            assertEquals(
                    "Midnight Roast - Delivery Driver Dashboard",
                    stage.getTitle()
            );

            return null;
        });
    }

    @Test
    void driverShouldBeRegisteredAutomatically()
            throws Exception {

        fx(() -> {
            assertEquals(
                    TEST_DRIVER,
                    testDriver().getName()
            );

            assertEquals(
                    "AVAILABLE",
                    testDriver().getStatus()
            );

            return null;
        });
    }

    @Test
    void homeShouldShowDriverInformation()
            throws Exception {

        fx(() -> {
            assertTrue(
                    hasLabel("Welcome Back, " + TEST_DRIVER)
            );

            assertTrue(
                    hasLabel("My Active Deliveries")
            );

            assertTrue(
                    hasLabel("Completed Deliveries")
            );

            assertTrue(
                    hasLabel("Assigned Vehicle")
            );

            return null;
        });
    }

    @Test
    void deliveriesPageShouldOpen()
            throws Exception {

        fx(() -> {
            button("My Deliveries").fire();

            assertTrue(
                    hasLabel("Track and complete your assigned orders")
            );

            assertTrue(
                    hasLabel("No delivery tasks currently assigned")
            );

            return null;
        });
    }

    @Test
    void statusPageShouldOpen()
            throws Exception {

        fx(() -> {
            button("Update Status").fire();

            assertTrue(
                    hasLabel("Driver Availability")
            );

            assertNotNull(button("Set Available"));
            assertNotNull(button("Set Busy"));
            assertNotNull(button("Set Offline"));

            return null;
        });
    }

    @Test
    void driverShouldChangeToBusy()
            throws Exception {

        fx(() -> {
            button("Update Status").fire();
            button("Set Busy").fire();

            assertEquals(
                    "BUSY",
                    testDriver().getStatus()
            );

            assertTrue(
                    hasLabel("Status: BUSY")
            );

            return null;
        });
    }

    @Test
    void driverShouldChangeToOffline()
            throws Exception {

        fx(() -> {
            button("Update Status").fire();
            button("Set Offline").fire();

            assertEquals(
                    "OFFLINE",
                    testDriver().getStatus()
            );

            assertTrue(
                    hasLabel("Status: OFFLINE")
            );

            return null;
        });
    }

    @Test
    void driverShouldReturnToAvailable()
            throws Exception {

        fx(() -> {
            button("Update Status").fire();

            button("Set Busy").fire();
            assertEquals("BUSY", testDriver().getStatus());

            button("Set Available").fire();

            assertEquals(
                    "AVAILABLE",
                    testDriver().getStatus()
            );

            return null;
        });
    }

    @Test
    void notificationsShouldInitiallyBeEmpty()
            throws Exception {

        fx(() -> {
            button("Notifications").fire();

            assertTrue(
                    hasLabel("Driver Notifications Log")
            );

            assertTrue(
                    hasLabel("No recent alerts or notifications")
            );

            return null;
        });
    }

    @Test
    void statusChangeShouldCreateNotification()
            throws Exception {

        fx(() -> {
            button("Update Status").fire();
            button("Set Busy").fire();

            button("Notifications").fire();

            assertTrue(
                    hasLabel("Availability status updated to BUSY")
            );

            return null;
        });
    }

    @Test
    void profileShouldDisplayDriverDetails()
            throws Exception {

        fx(() -> {
            button("Profile").fire();

            assertTrue(
                    hasLabel("Driver Name: " + TEST_DRIVER)
            );

            assertTrue(
                    hasLabel("Phone Contact: 0590000000")
            );

            assertTrue(
                    hasLabel("Vehicle Type: Car")
            );

            assertTrue(
                    hasLabel("Current State: AVAILABLE")
            );

            return null;
        });
    }

    @Test
    void settingsPageShouldDisplayPreferences()
            throws Exception {

        fx(() -> {
            button("Settings").fire();

            assertTrue(
                    hasLabel("Preferences & System Settings")
            );

            List<CheckBox> checkBoxes = findNodes(
                    stage.getScene().getRoot(),
                    CheckBox.class
            );

            assertEquals(1, checkBoxes.size());
            assertTrue(checkBoxes.get(0).isSelected());

            return null;
        });
    }

    @Test
    void settingsCheckboxShouldToggle()
            throws Exception {

        fx(() -> {
            button("Settings").fire();

            CheckBox checkbox = findNodes(
                    stage.getScene().getRoot(),
                    CheckBox.class
            ).get(0);

            assertTrue(checkbox.isSelected());

            checkbox.fire();

            assertFalse(checkbox.isSelected());

            checkbox.fire();

            assertTrue(checkbox.isSelected());

            return null;
        });
    }

    @Test
    void dashboardNavigationShouldReturnHome()
            throws Exception {

        fx(() -> {
            button("Profile").fire();

            assertTrue(
                    hasLabel("Driver Profile Details")
            );

            button("Dashboard").fire();

            assertTrue(
                    hasLabel("Welcome Back, " + TEST_DRIVER)
            );

            return null;
        });
    }

    @Test
    void deliveryFeeShouldBeCalculatedCorrectly()
            throws Exception {

        fx(() -> {
            TextField distance = findNodes(
                    stage.getScene().getRoot(),
                    TextField.class
            ).stream().findFirst().orElseThrow();

            distance.setText("5");

            button("Calculate").fire();

            assertTrue(
                    hasLabel("Total: $7.50")
            );

            assertTrue(
                    hasLabel("Distance: $5.00")
            );

            return null;
        });
    }

    @Test
    void deliveryFeeForZeroDistanceShouldBeBaseFee()
            throws Exception {

        fx(() -> {
            TextField distance = findNodes(
                    stage.getScene().getRoot(),
                    TextField.class
            ).stream().findFirst().orElseThrow();

            distance.setText("0");

            button("Calculate").fire();

            assertTrue(
                    hasLabel("Total: $2.50")
            );

            return null;
        });
    }

    @Test
    void syncOrdersShouldKeepEmptyState()
            throws Exception {

        fx(() -> {
            button("Sync Orders").fire();

            assertTrue(
                    hasLabel("No delivery tasks currently assigned")
            );

            return null;
        });
    }
}