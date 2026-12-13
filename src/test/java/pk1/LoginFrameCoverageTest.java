
package pk1;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;

import org.junit.jupiter.api.*;
import pk1.PresentationLayer.LoginFrame;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class LoginFrameCoverageTest {

    private LoginFrame login;
    private Stage stage;

    private String originalUsername;
    private String originalEmail;
    private String originalAccountType;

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
            originalUsername = LoginFrame.currentUsername;
            originalEmail = LoginFrame.currentEmail;
            originalAccountType = LoginFrame.currentAccountType;

            login = new LoginFrame();
            stage = new Stage();

            invoke(login, "showLoginPage",
                    new Class[]{Stage.class}, stage);
        });
    }

    @AfterEach
    void tearDown() throws Exception {
        runOnFxThread(() -> {
            closeOtherWindows();

            if (stage != null) {
                stage.close();
            }

            LoginFrame.currentUsername = originalUsername;
            LoginFrame.currentEmail = originalEmail;
            LoginFrame.currentAccountType = originalAccountType;
        });
    }

    @Test
    void testLoginPageAndPasswordVisibility() throws Exception {
        runOnFxThread(() -> {
            assertNotNull(stage.getScene());
            assertEquals("Midnight Roast - Login", stage.getTitle());

            TextField username = findTextField("Username");
            TextField email = findTextField("Email or Phone Number");
            PasswordField password = findPasswordField("Password");

            assertNotNull(username);
            assertNotNull(email);
            assertNotNull(password);

            assertTrue(password.isVisible());

            Button eyeButton = findEyeButton();
            assertNotNull(eyeButton);

            TextField visiblePassword = findVisiblePasswordField();
            assertNotNull(visiblePassword);

            assertFalse(visiblePassword.isVisible());

            password.setText("test12345");

            eyeButton.fire();

            assertFalse(password.isVisible());
            assertTrue(visiblePassword.isVisible());
            assertEquals("test12345", visiblePassword.getText());

            eyeButton.fire();

            assertTrue(password.isVisible());
            assertFalse(visiblePassword.isVisible());
            assertEquals("test12345", password.getText());

            CheckBox remember = findCheckBox("Remember me");
            assertNotNull(remember);

            remember.setSelected(true);
            assertTrue(remember.isSelected());
        });
    }

    @Test
    void testAccountTypeSelection() throws Exception {
        runOnFxThread(() -> {
            assertEquals("Customer", getSelectedAccountType());

            ToggleButton customer = findAccountButton("Customer");
            ToggleButton manager = findAccountButton("Manager");
            ToggleButton driver = findAccountButton("Delivery Driver");

            assertNotNull(customer);
            assertNotNull(manager);
            assertNotNull(driver);

            assertTrue(customer.isSelected());

            manager.fire();

            assertTrue(manager.isSelected());
            assertEquals("Manager", getSelectedAccountType());

            driver.fire();

            assertTrue(driver.isSelected());
            assertEquals("Delivery Driver", getSelectedAccountType());

            customer.fire();

            assertTrue(customer.isSelected());
            assertEquals("Customer", getSelectedAccountType());

            customer.setSelected(false);

            assertTrue(customer.isSelected());
            assertEquals("Customer", getSelectedAccountType());
        });
    }

    @Test
    void testLoginMissingInformation() throws Exception {
        runOnFxThread(() -> {
            Button signIn = findButton("Sign In");

            assertNotNull(signIn);

            clickWithDialog(signIn);

            assertTrue(stage.isShowing());
        });
    }

    @Test
    void testRegisterPageAndValidation() throws Exception {
        runOnFxThread(() -> {
            Hyperlink createAccount = findHyperlink("Create Account");

            assertNotNull(createAccount);
            createAccount.fire();

            assertEquals(
                    "Midnight Roast - Create Account",
                    stage.getTitle()
            );

            assertNotNull(findTextField("Full Name"));
            assertNotNull(findTextField("Email or Phone Number"));
            assertNotNull(findPasswordField("Password"));
            assertNotNull(findPasswordField("Confirm Password"));

            Button createButton = findButton("Create Account");
            assertNotNull(createButton);

            // Empty fields.
            clickWithDialog(createButton);

            TextField name = findTextField("Full Name");
            TextField email = findTextField("Email or Phone Number");
            PasswordField password = findPasswordField("Password");
            PasswordField confirm =
                    findPasswordField("Confirm Password");

            assertNotNull(name);
            assertNotNull(email);
            assertNotNull(password);
            assertNotNull(confirm);

            name.setText("Test User");
            email.setText("test@example.com");
            password.setText("password123");
            confirm.setText("different123");

            // Password mismatch.
            clickWithDialog(createButton);

            confirm.setText("password123");

            CheckBox terms = findFirstCheckBox();
            assertNotNull(terms);

            // Terms not accepted.
            clickWithDialog(createButton);

            terms.setSelected(true);

            // Password shorter than eight characters.
            password.setText("1234567");
            confirm.setText("1234567");

            clickWithDialog(createButton);

            // Prepare valid-looking values without submitting registration.
            password.setText("password123");
            confirm.setText("password123");

            assertTrue(terms.isSelected());
        });
    }

    @Test
    void testTermsLinkAndBackToLogin() throws Exception {
        runOnFxThread(() -> {
            Hyperlink createAccount = findHyperlink("Create Account");
            assertNotNull(createAccount);

            createAccount.fire();

            Hyperlink terms = findHyperlink("Terms & Conditions");
            assertNotNull(terms);

            clickWithDialog(terms);

            // The arrow before the button text is handled by findButton().
            Button back = findButton("Back to Login");
            assertNotNull(back);

            back.fire();

            assertEquals(
                    "Midnight Roast - Login",
                    stage.getTitle()
            );

            assertNotNull(findTextField("Username"));
        });
    }

    @Test
    void testLoginPageHelpers() throws Exception {
        runOnFxThread(() -> {
            String fieldStyle =
                    (String) invoke(login, "fieldStyle", new Class[]{});

            String buttonStyle =
                    (String) invoke(login, "buttonStyle", new Class[]{});

            assertNotNull(fieldStyle);
            assertNotNull(buttonStyle);

            assertTrue(fieldStyle.contains("-fx-background-color"));
            assertTrue(buttonStyle.contains("-fx-background-color"));

            StackPane normalEye =
                    (StackPane) invoke(
                            login,
                            "createEyeIcon",
                            new Class[]{boolean.class},
                            false
                    );

            StackPane crossedEye =
                    (StackPane) invoke(
                            login,
                            "createEyeIcon",
                            new Class[]{boolean.class},
                            true
                    );

            assertNotNull(normalEye);
            assertNotNull(crossedEye);

            assertEquals(2, normalEye.getChildren().size());
            assertEquals(3, crossedEye.getChildren().size());
        });
    }

    @Test
    void testCreateAuthScene() throws Exception {
        runOnFxThread(() -> {
            VBox form = new VBox();

            Scene scene = (Scene) invoke(
                    login,
                    "createAuthScene",
                    new Class[]{VBox.class},
                    form
            );

            assertNotNull(scene);
            assertInstanceOf(StackPane.class, scene.getRoot());

            StackPane root = (StackPane) scene.getRoot();

            assertEquals(2, root.getChildren().size());

            assertInstanceOf(
                    javafx.scene.image.ImageView.class,
                    root.getChildren().get(0)
            );
        });
    }

    private String getSelectedAccountType() {
        try {
            Field field = LoginFrame.class.getDeclaredField(
                    "selectedAccountType"
            );

            field.setAccessible(true);
            return (String) field.get(login);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private TextField findTextField(String prompt) {
        for (Node node : allNodes(stage.getScene().getRoot())) {
            if (node instanceof TextField field
                    && !(node instanceof PasswordField)) {

                if (prompt.equals(field.getPromptText())) {
                    return field;
                }
            }
        }

        return null;
    }

    private PasswordField findPasswordField(String prompt) {
        for (Node node : allNodes(stage.getScene().getRoot())) {
            if (node instanceof PasswordField field) {
                if (prompt.equals(field.getPromptText())) {
                    return field;
                }
            }
        }

        return null;
    }

    private TextField findVisiblePasswordField() {
        for (Node node : allNodes(stage.getScene().getRoot())) {
            if (node instanceof TextField field
                    && !(node instanceof PasswordField)) {

                if ("Password".equals(field.getPromptText())) {
                    return field;
                }
            }
        }

        return null;
    }

    private Button findEyeButton() {
        for (Node node : allNodes(stage.getScene().getRoot())) {
            if (node instanceof Button button
                    && button.getGraphic() instanceof StackPane graphic) {

                if (!graphic.getChildren().isEmpty()
                        && graphic.getChildren().get(0)
                        instanceof javafx.scene.shape.SVGPath) {
                    return button;
                }
            }
        }

        return null;
    }

    private ToggleButton findAccountButton(String title) {
        for (Node node : allNodes(stage.getScene().getRoot())) {
            if (node instanceof ToggleButton button
                    && button.getGraphic() instanceof VBox graphic) {

                for (Node child : graphic.getChildren()) {
                    if (child instanceof Label label
                            && title.equals(label.getText())) {
                        return button;
                    }
                }
            }
        }

        return null;
    }

    private Button findButton(String text) {
        for (Node node : allNodes(stage.getScene().getRoot())) {
            if (node instanceof Button button) {
                if (button.getText() != null
                        && button.getText().contains(text)) {
                    return button;
                }
            }
        }

        return null;
    }

    private Hyperlink findHyperlink(String text) {
        for (Node node : allNodes(stage.getScene().getRoot())) {
            if (node instanceof Hyperlink link) {
                if (text.equals(link.getText())) {
                    return link;
                }
            }
        }

        return null;
    }

    private CheckBox findCheckBox(String text) {
        for (Node node : allNodes(stage.getScene().getRoot())) {
            if (node instanceof CheckBox checkBox) {
                if (text.equals(checkBox.getText())) {
                    return checkBox;
                }
            }
        }

        return null;
    }

    private CheckBox findFirstCheckBox() {
        for (Node node : allNodes(stage.getScene().getRoot())) {
            if (node instanceof CheckBox checkBox) {
                return checkBox;
            }
        }

        return null;
    }

    private List<Node> allNodes(Node root) {
        List<Node> result = new ArrayList<>();
        result.add(root);

        if (root instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                result.addAll(allNodes(child));
            }
        }

        return result;
    }

    private void clickWithDialog(Button button) {
        PauseTransition pause =
                new PauseTransition(Duration.millis(350));

        pause.setOnFinished(event -> closeOtherWindows());
        pause.play();

        button.fire();
    }

    private void clickWithDialog(Hyperlink link) {
        PauseTransition pause =
                new PauseTransition(Duration.millis(350));

        pause.setOnFinished(event -> closeOtherWindows());
        pause.play();

        link.fire();
    }

    private void closeOtherWindows() {
        for (Window window : new ArrayList<>(Window.getWindows())) {
            if (window != stage && window.isShowing()) {
                window.hide();
            }
        }
    }

    private Object invoke(
            Object target,
            String methodName,
            Class<?>[] parameterTypes,
            Object... args) {

        try {
            Method method = LoginFrame.class.getDeclaredMethod(
                    methodName,
                    parameterTypes
            );

            method.setAccessible(true);

            return method.invoke(target, args);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Could not invoke method: " + methodName,
                    e
            );
        }
    }

    private void runOnFxThread(Runnable action) throws Exception {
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
