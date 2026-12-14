package pk1;

import javafx.application.Platform;
import javafx.event.Event;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.stage.Window;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import pk1.PresentationLayer.LoginFrame;
import pk1.PresentationLayer.ProfilePage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(value = 30, unit = TimeUnit.SECONDS)
public class ProfilePageTest {

    private Stage stage;
    private Parent root;

    private String oldUsername;
    private String oldEmail;

    @BeforeAll
    static void initializeJavaFX() {
        Platform.setImplicitExit(false);
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException ignored) {
        }
    }

    @BeforeEach
    void setUp() throws Exception {
        fx(() -> {
            oldUsername = LoginFrame.currentUsername;
            oldEmail = LoginFrame.currentEmail;

            LoginFrame.currentUsername = "Test Customer";
            LoginFrame.currentEmail = "test@example.com";

            stage = new Stage();
            root = ProfilePage.createView();

            stage.setScene(new Scene(root, 900, 650));
            stage.show();

            return null;
        });
    }

    @AfterEach
    void tearDown() throws Exception {
        fx(() -> {
            for (Window window :
                    new ArrayList<>(Window.getWindows())) {

                if (window instanceof Stage openStage
                        && openStage != stage) {
                    openStage.close();
                }
            }

            if (stage != null) {
                stage.close();
            }

            LoginFrame.currentUsername = oldUsername;
            LoginFrame.currentEmail = oldEmail;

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

        return task.get(20, TimeUnit.SECONDS);
    }

    private static <T extends Node> List<T> nodes(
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
        return nodes(root, Label.class).stream()
                .anyMatch(label ->
                        label.getText() != null
                                && label.getText().contains(text)
                );
    }

    private HBox settingRow(String title) {
        return nodes(root, HBox.class).stream()
                .filter(row ->
                        nodes(row, Label.class).stream()
                                .anyMatch(label ->
                                        title.equals(label.getText())
                                )
                )
                .filter(row ->
                        row.getOnMouseClicked() != null
                )
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError(
                                "Setting row not found: " + title
                        )
                );
    }

    private void clickSetting(String title) throws Exception {
        fx(() -> {
            HBox row = settingRow(title);

            Event.fireEvent(row, new MouseEvent(
                    MouseEvent.MOUSE_CLICKED,
                    0, 0, 0, 0,
                    MouseButton.PRIMARY,
                    1,
                    false, false, false, false,
                    true, false, false,
                    true, false, false,
                    null
            ));
            return null;
        });
    }

    private boolean openAndCloseDialog(
            String setting,
            String dialogTitle
    ) throws Exception {
        AtomicBoolean opened = new AtomicBoolean(false);
        CountDownLatch latch = new CountDownLatch(1);

        fx(() -> {
            HBox row = settingRow(setting);

            Platform.runLater(() -> {
                for (Window window : new ArrayList<>(Window.getWindows())) {
                    if (window instanceof Stage dialogStage
                            && dialogStage != stage
                            && dialogTitle.equals(dialogStage.getTitle())) {
                        opened.set(true);
                        dialogStage.close();
                        latch.countDown();
                        return;
                    }
                }
                latch.countDown();
            });

            Event.fireEvent(row, new MouseEvent(
                    MouseEvent.MOUSE_CLICKED,
                    0, 0, 0, 0,
                    MouseButton.PRIMARY,
                    1,
                    false, false, false, false,
                    true, false, false,
                    true, false, false,
                    null
            ));
            return null;
        });

        latch.await(5, TimeUnit.SECONDS);
        return opened.get();
    }

    @Test
    void profilePageShouldOpenSuccessfully()
            throws Exception {

        fx(() -> {
            assertNotNull(root);
            assertTrue(stage.isShowing());
            assertTrue(hasLabel("My Profile"));
            assertTrue(hasLabel(
                    "Manage your account information"
            ));
            return null;
        });
    }

    @Test
    void profileShouldDisplayUsernameAndEmail()
            throws Exception {

        fx(() -> {
            assertTrue(hasLabel("Test Customer"));
            assertTrue(hasLabel("test@example.com"));
            return null;
        });
    }

    @Test
    void profileShouldShowStatistics()
            throws Exception {

        fx(() -> {
            assertTrue(hasLabel("Orders"));
            assertTrue(hasLabel("Favorites"));
            assertTrue(hasLabel("Rating"));
            assertTrue(hasLabel("4.7"));
            return null;
        });
    }

    @Test
    void aboutCardShouldDisplayInformation()
            throws Exception {

        fx(() -> {
            assertTrue(hasLabel("About Me"));
            assertTrue(hasLabel("Food lover"));
            return null;
        });
    }

    @Test
    void accountSettingsShouldContainAllOptions()
            throws Exception {

        fx(() -> {
            assertTrue(hasLabel("Account Settings"));
            assertNotNull(settingRow("Edit Profile"));
            assertNotNull(settingRow("Change Password"));
            assertNotNull(settingRow("Delivery Addresses"));
            assertNotNull(settingRow("Payment Methods"));
            assertNotNull(settingRow("Notifications"));
            return null;
        });
    }

    @Test
    void logoutButtonShouldExist()
            throws Exception {

        fx(() -> {
            Button logout = nodes(root, Button.class)
                    .stream()
                    .filter(button ->
                            button.getText() != null
                                    && button.getText()
                                    .contains("Log Out")
                    )
                    .findFirst()
                    .orElseThrow();

            assertFalse(logout.isDisabled());
            return null;
        });
    }

    @Test
    void guestNameShouldAppearWhenUsernameIsNull()
            throws Exception {

        fx(() -> {
            LoginFrame.currentUsername = null;
            Parent guestView = ProfilePage.createView();

            assertTrue(
                    nodes(guestView, Label.class).stream()
                            .anyMatch(label ->
                                    "Guest".equals(
                                            label.getText()
                                    )
                            )
            );

            return null;
        });
    }

    @Test
    void guestNameShouldAppearWhenUsernameIsBlank()
            throws Exception {

        fx(() -> {
            LoginFrame.currentUsername = "   ";
            Parent guestView = ProfilePage.createView();

            assertTrue(
                    nodes(guestView, Label.class).stream()
                            .anyMatch(label ->
                                    "Guest".equals(
                                            label.getText()
                                    )
                            )
            );

            return null;
        });
    }

    @Test
    void missingEmailShouldShowFallback()
            throws Exception {

        fx(() -> {
            LoginFrame.currentEmail = null;
            Parent guestView = ProfilePage.createView();

            assertTrue(
                    nodes(guestView, Label.class).stream()
                            .anyMatch(label ->
                                    label.getText() != null
                                            && label.getText().contains(
                                            "No email available"
                                    )
                            )
            );

            return null;
        });
    }

    @Test
    void blankEmailShouldShowFallback()
            throws Exception {

        fx(() -> {
            LoginFrame.currentEmail = "   ";
            Parent guestView = ProfilePage.createView();

            assertTrue(
                    nodes(guestView, Label.class).stream()
                            .anyMatch(label ->
                                    label.getText() != null
                                            && label.getText().contains(
                                            "No email available"
                                    )
                            )
            );

            return null;
        });
    }

    @Test
    void editProfileDialogShouldOpen()
            throws Exception {

        assertTrue(openAndCloseDialog(
                "Edit Profile",
                "Edit Profile"
        ));
    }

    @Test
    void changePasswordDialogShouldOpen()
            throws Exception {

        assertTrue(openAndCloseDialog(
                "Change Password",
                "Change Password"
        ));
    }

    @Test
    void deliveryAddressesDialogShouldOpen()
            throws Exception {

        assertTrue(openAndCloseDialog(
                "Delivery Addresses",
                "Delivery Addresses"
        ));
    }

    @Test
    void paymentMethodsDialogShouldOpen()
            throws Exception {

        assertTrue(openAndCloseDialog(
                "Payment Methods",
                "Payment Methods"
        ));
    }

    @Test
    void notificationsDialogShouldOpen()
            throws Exception {

        assertTrue(openAndCloseDialog(
                "Notifications",
                "Notification Settings"
        ));
    }

    @Test
    void settingsRowShouldHaveMouseHandler()
            throws Exception {

        fx(() -> {
            HBox row = settingRow("Edit Profile");

            assertNotNull(row.getOnMouseClicked());
            assertNotNull(row.getOnMouseEntered());
            assertNotNull(row.getOnMouseExited());

            return null;
        });
    }

    @Test
    void settingsRowShouldChangeStyleOnHover()
            throws Exception {

        fx(() -> {
            HBox row = settingRow("Edit Profile");

            String originalStyle = row.getStyle();

            Event.fireEvent(row, new MouseEvent(
                    MouseEvent.MOUSE_ENTERED,
                    0, 0, 0, 0,
                    MouseButton.NONE,
                    0,
                    false, false, false, false,
                    false, false, false,
                    false, false, false,
                    null
            ));

            assertNotEquals(originalStyle, row.getStyle());

            Event.fireEvent(row, new MouseEvent(
                    MouseEvent.MOUSE_EXITED,
                    0, 0, 0, 0,
                    MouseButton.NONE,
                    0,
                    false, false, false, false,
                    false, false, false,
                    false, false, false,
                    null
            ));

            assertEquals(originalStyle, row.getStyle());

            return null;
        });
    }
}