package pk1;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import org.junit.jupiter.api.*;
import pk1.PresentationLayer.LoginFrame;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.MethodName.class)
class LoginFrameTest {

    private LoginFrame login;
    private Stage stage;

    @BeforeAll
    static void startJavaFX() throws Exception {
        Platform.setImplicitExit(false);
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException ignored) {
            // JavaFX already started.
        }

        fx(() -> null);
    }

    @BeforeEach
    void setUp() throws Exception {
        fx(() -> {
            login = new LoginFrame();
            stage = new Stage();
            login.start(stage);
            return null;
        });
    }

    @AfterEach
    void tearDown() throws Exception {
        fx(() -> {
            if (stage != null) {
                stage.close();
            }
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
            Node root, Class<T> type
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
        if (node == null) return;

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

    private Parent root() {
        return stage.getScene().getRoot();
    }

    private boolean hasLabel(String text) {
        return nodes(root(), Label.class).stream()
                .anyMatch(label ->
                        label.getText() != null
                                && label.getText().contains(text)
                );
    }

    private Button button(String text) {
        return nodes(root(), Button.class).stream()
                .filter(b -> b.getText() != null)
                .filter(b -> b.getText().contains(text))
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError(
                                "Button not found: " + text
                        )
                );
    }

    private Hyperlink link(String text) {
        return nodes(root(), Hyperlink.class).stream()
                .filter(h -> text.equals(h.getText()))
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError(
                                "Link not found: " + text
                        )
                );
    }

    private TextField field(String prompt) {
        return nodes(root(), TextField.class).stream()
                .filter(f -> prompt.equals(f.getPromptText()))
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError(
                                "Field not found: " + prompt
                        )
                );
    }

    private String selectedAccountType()
            throws Exception {

        Field field = LoginFrame.class
                .getDeclaredField("selectedAccountType");

        field.setAccessible(true);
        return (String) field.get(login);
    }

    private ToggleButton accountButton(String title) {
        return nodes(root(), ToggleButton.class)
                .stream()
                .filter(button ->
                        nodes(button, Label.class).stream()
                                .anyMatch(label ->
                                        title.equals(label.getText())
                                )
                )
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError(
                                "Account type not found: " + title
                        )
                );
    }

    private void goToRegister() {
        link("Create Account").fire();
    }

    @Test
    void test01LoginPageOpens() throws Exception {
        fx(() -> {
            assertTrue(stage.isShowing());
            assertEquals(
                    "Midnight Roast - Login",
                    stage.getTitle()
            );
            assertTrue(hasLabel("Welcome Back"));
            assertTrue(hasLabel("Smart Food Delivery"));
            return null;
        });
    }

    @Test
    void test02LoginFieldsExist() throws Exception {
        fx(() -> {
            assertNotNull(field("Username"));
            assertNotNull(field("Email or Phone Number"));
            assertNotNull(field("Password"));
            assertNotNull(button("Sign In"));
            return null;
        });
    }

    @Test
    void test03CustomerSelectedByDefault()
            throws Exception {

        fx(() -> {
            assertEquals(
                    "Customer",
                    selectedAccountType()
            );
            assertTrue(
                    accountButton("Customer").isSelected()
            );
            return null;
        });
    }

    @Test
    void test04ManagerCanBeSelected()
            throws Exception {

        fx(() -> {
            accountButton("Manager").fire();

            assertEquals(
                    "Manager",
                    selectedAccountType()
            );
            assertTrue(
                    accountButton("Manager").isSelected()
            );
            return null;
        });
    }

    @Test
    void test05DriverCanBeSelected()
            throws Exception {

        fx(() -> {
            accountButton("Delivery Driver").fire();

            assertEquals(
                    "Delivery Driver",
                    selectedAccountType()
            );
            assertTrue(
                    accountButton("Delivery Driver").isSelected()
            );
            return null;
        });
    }

    @Test
    void test06SwitchingAccountTypeWorks()
            throws Exception {

        fx(() -> {
            accountButton("Manager").fire();
            accountButton("Delivery Driver").fire();
            accountButton("Customer").fire();

            assertEquals(
                    "Customer",
                    selectedAccountType()
            );

            assertTrue(
                    accountButton("Customer").isSelected()
            );

            return null;
        });
    }

    @Test
    void test07PasswordVisibilityCanToggle()
            throws Exception {

        fx(() -> {
            PasswordField password =
                    nodes(root(), PasswordField.class)
                            .get(0);

            TextField visible = nodes(root(), TextField.class)
                    .stream()
                    .filter(f ->
                            !(f instanceof PasswordField)
                                    && "Password".equals(
                                    f.getPromptText()
                            )
                    )
                    .findFirst()
                    .orElseThrow();

            password.setText("secret123");

            assertTrue(password.isVisible());
            assertFalse(visible.isVisible());

            Button eye = nodes(root(), Button.class)
                    .stream()
                    .filter(b ->
                            b.getGraphic() != null
                                    && b.getText().isEmpty()
                    )
                    .findFirst()
                    .orElseThrow();

            eye.fire();

            assertFalse(password.isVisible());
            assertTrue(visible.isVisible());
            assertEquals("secret123", visible.getText());

            eye.fire();

            assertTrue(password.isVisible());
            assertFalse(visible.isVisible());

            return null;
        });
    }

    @Test
    void test08RememberMeCanToggle()
            throws Exception {

        fx(() -> {
            CheckBox remember = nodes(
                    root(), CheckBox.class
            ).stream().filter(c ->
                    "Remember me".equals(c.getText())
            ).findFirst().orElseThrow();

            assertFalse(remember.isSelected());

            remember.fire();
            assertTrue(remember.isSelected());

            remember.fire();
            assertFalse(remember.isSelected());

            return null;
        });
    }

    @Test
    void test09CreateAccountOpensRegisterPage()
            throws Exception {

        fx(() -> {
            goToRegister();

            assertEquals(
                    "Midnight Roast - Create Account",
                    stage.getTitle()
            );

            assertTrue(
                    hasLabel("Create Your Account")
            );

            assertNotNull(field("Full Name"));
            assertNotNull(field("Confirm Password"));

            return null;
        });
    }

    @Test
    void test10RegisterPageHasRequiredControls()
            throws Exception {

        fx(() -> {
            goToRegister();

            assertNotNull(button("Create Account"));
            assertNotNull(button("Back to Login"));
            assertNotNull(link("Terms & Conditions"));

            assertEquals(
                    1,
                    nodes(root(), CheckBox.class).size()
            );

            return null;
        });
    }

    @Test
    void test11BackToLoginWorks()
            throws Exception {

        fx(() -> {
            goToRegister();

            button("Back to Login").fire();

            assertEquals(
                    "Midnight Roast - Login",
                    stage.getTitle()
            );

            assertTrue(hasLabel("Welcome Back"));

            return null;
        });
    }

    @Test
    void test12RegisterAccountTypeCanChange()
            throws Exception {

        fx(() -> {
            goToRegister();

            accountButton("Manager").fire();

            assertEquals(
                    "Manager",
                    selectedAccountType()
            );

            accountButton("Delivery Driver").fire();

            assertEquals(
                    "Delivery Driver",
                    selectedAccountType()
            );

            return null;
        });
    }

    @Test
    void test13RegisterPasswordFieldsExist()
            throws Exception {

        fx(() -> {
            goToRegister();

            assertEquals(
                    2,
                    nodes(root(), PasswordField.class).size()
            );

            assertNotNull(field("Password"));
            assertNotNull(field("Confirm Password"));

            return null;
        });
    }

    @Test
    void test14RegistrationTermsCanBeSelected()
            throws Exception {

        fx(() -> {
            goToRegister();

            CheckBox terms =
                    nodes(root(), CheckBox.class).get(0);

            assertFalse(terms.isSelected());

            terms.fire();

            assertTrue(terms.isSelected());

            return null;
        });
    }

    @Test
    void test15RegisterFieldsAcceptInput()
            throws Exception {

        fx(() -> {
            goToRegister();

            field("Full Name").setText("Test User");

            field("Email or Phone Number")
                    .setText("test@example.com");

            field("Password").setText("password123");

            field("Confirm Password")
                    .setText("password123");

            assertEquals(
                    "Test User",
                    field("Full Name").getText()
            );

            assertEquals(
                    "test@example.com",
                    field("Email or Phone Number").getText()
            );

            assertEquals(
                    "password123",
                    field("Confirm Password").getText()
            );

            return null;
        });
    }

    @Test
    void test16LoginSceneHasExpectedSize()
            throws Exception {

        fx(() -> {
            Scene scene = stage.getScene();

            assertNotNull(scene);
            assertEquals(1000, scene.getWidth(), 1);
            assertEquals(600, scene.getHeight(), 1);

            return null;
        });
    }}