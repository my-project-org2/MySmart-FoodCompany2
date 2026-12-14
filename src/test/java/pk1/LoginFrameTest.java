package pk1;

import java.lang.reflect.Field;
import java.util.prefs.Preferences;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import pk1.PresentationLayer.LoginFrame;

@TestMethodOrder(MethodOrderer.MethodName.class)
class LoginFrameTest {
    private LoginFrame login;
    private Stage stage;
    private final Preferences prefs = Preferences.userNodeForPackage(LoginFrame.class).node("rememberMe");
    private final Map<String, String> savedPrefs = new HashMap<>();

    private void isolatePreferences() throws Exception {
        savedPrefs.clear();
        for (String key : prefs.keys()) savedPrefs.put(key, prefs.get(key, ""));
        prefs.clear();
    }

    private void restorePreferences() throws Exception {
        prefs.clear();
        savedPrefs.forEach(prefs::put);
        prefs.flush();
    }

    @BeforeAll
    static void startJavaFX() throws Exception {
        Platform.setImplicitExit(false);

        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException var1) {
        }

        fx(() -> null);
    }

    @BeforeEach
    void setUp() throws Exception {
        isolatePreferences();
        fx(() -> {
            this.login = new LoginFrame();
            this.stage = new Stage();
            this.login.start(this.stage);
            return null;
        });
    }

    @AfterEach
    void tearDown() throws Exception {
        restorePreferences();
        fx(() -> {
            if (this.stage != null) {
                this.stage.close();
            }

            return null;
        });
    }

    private static <T> T fx(Callable<T> action) throws Exception {
        if (Platform.isFxApplicationThread()) {
            return (T)action.call();
        } else {
            FutureTask<T> task = new FutureTask(action);
            Platform.runLater(task);
            return (T)task.get(20L, TimeUnit.SECONDS);
        }
    }

    private static <T extends Node> List<T> nodes(Node root, Class<T> type) {
        List<T> result = new ArrayList();
        collect(root, type, result);
        return result;
    }

    private static <T extends Node> void collect(Node node, Class<T> type, List<T> result) {
        if (node != null) {
            if (type.isInstance(node)) {
                result.add(type.cast(node));
            }

            if (node instanceof ScrollPane) {
                ScrollPane scrollPane = (ScrollPane)node;
                collect(scrollPane.getContent(), type, result);
            }

            if (node instanceof Parent) {
                Parent parent = (Parent)node;

                for(Node child : parent.getChildrenUnmodifiable()) {
                    collect(child, type, result);
                }
            }

        }
    }

    private Parent root() {
        return this.stage.getScene().getRoot();
    }

    private boolean hasLabel(String text) {
        return nodes(this.root(), Label.class).stream().anyMatch((label) -> label.getText() != null && label.getText().contains(text));
    }

    private Button button(String text) {
        return (Button)nodes(this.root(), Button.class).stream().filter((b) -> b.getText() != null).filter((b) -> b.getText().contains(text)).findFirst().orElseThrow(() -> new AssertionError("Button not found: " + text));
    }

    private Hyperlink link(String text) {
        return (Hyperlink)nodes(this.root(), Hyperlink.class).stream().filter((h) -> text.equals(h.getText())).findFirst().orElseThrow(() -> new AssertionError("Link not found: " + text));
    }

    private TextField field(String prompt) {
        return (TextField)nodes(this.root(), TextField.class).stream().filter((f) -> prompt.equals(f.getPromptText())).findFirst().orElseThrow(() -> new AssertionError("Field not found: " + prompt));
    }

    private String selectedAccountType() throws Exception {
        Field field = LoginFrame.class.getDeclaredField("selectedAccountType");
        field.setAccessible(true);
        return (String)field.get(this.login);
    }

    private ToggleButton accountButton(String title) {
        return (ToggleButton)nodes(this.root(), ToggleButton.class).stream().filter((button) -> nodes(button, Label.class).stream().anyMatch((label) -> title.equals(label.getText()))).findFirst().orElseThrow(() -> new AssertionError("Account type not found: " + title));
    }

    private void goToRegister() {
        this.link("Create Account").fire();
    }

    @Test
    void test01LoginPageOpens() throws Exception {
        fx(() -> {
            Assertions.assertTrue(this.stage.isShowing());
            Assertions.assertEquals("Smart Food Delivery - Login", this.stage.getTitle());
            Assertions.assertTrue(this.hasLabel("Welcome Back"));
            Assertions.assertTrue(this.hasLabel("Smart Food Delivery"));
            return null;
        });
    }

    @Test
    void test02LoginFieldsExist() throws Exception {
        fx(() -> {
            Assertions.assertNotNull(this.field("Username (optional)"));
            Assertions.assertNotNull(this.field("Email or Phone Number"));
            Assertions.assertNotNull(this.field("Password"));
            Assertions.assertNotNull(this.button("Sign In"));
            return null;
        });
    }

    @Test
    void test03CustomerSelectedByDefault() throws Exception {
        fx(() -> {
            Assertions.assertEquals("Customer", this.selectedAccountType());
            Assertions.assertTrue(this.accountButton("Customer").isSelected());
            return null;
        });
    }

    @Test
    void test04ManagerCanBeSelected() throws Exception {
        fx(() -> {
            this.accountButton("Manager").fire();
            Assertions.assertEquals("Manager", this.selectedAccountType());
            Assertions.assertTrue(this.accountButton("Manager").isSelected());
            return null;
        });
    }

    @Test
    void test05DriverCanBeSelected() throws Exception {
        fx(() -> {
            this.accountButton("Delivery Driver").fire();
            Assertions.assertEquals("Delivery Driver", this.selectedAccountType());
            Assertions.assertTrue(this.accountButton("Delivery Driver").isSelected());
            return null;
        });
    }

    @Test
    void test06SwitchingAccountTypeWorks() throws Exception {
        fx(() -> {
            this.accountButton("Manager").fire();
            this.accountButton("Delivery Driver").fire();
            this.accountButton("Customer").fire();
            Assertions.assertEquals("Customer", this.selectedAccountType());
            Assertions.assertTrue(this.accountButton("Customer").isSelected());
            return null;
        });
    }

    @Test
    void test07PasswordVisibilityCanToggle() throws Exception {
        fx(() -> {
            PasswordField password = (PasswordField)nodes(this.root(), PasswordField.class).get(0);
            TextField visible = (TextField)nodes(this.root(), TextField.class).stream().filter((f) -> !(f instanceof PasswordField) && "Password".equals(f.getPromptText())).findFirst().orElseThrow();
            password.setText("secret123");
            Assertions.assertTrue(password.isVisible());
            Assertions.assertFalse(visible.isVisible());
            Button eye = (Button)nodes(this.root(), Button.class).stream().filter((b) -> b.getGraphic() != null && b.getText().isEmpty()).findFirst().orElseThrow();
            eye.fire();
            Assertions.assertFalse(password.isVisible());
            Assertions.assertTrue(visible.isVisible());
            Assertions.assertEquals("secret123", visible.getText());
            eye.fire();
            Assertions.assertTrue(password.isVisible());
            Assertions.assertFalse(visible.isVisible());
            return null;
        });
    }

    @Test
    void test08RememberMeCanToggle() throws Exception {
        fx(() -> {
            CheckBox remember = (CheckBox)nodes(this.root(), CheckBox.class).stream().filter((c) -> "Remember me".equals(c.getText())).findFirst().orElseThrow();
            Assertions.assertFalse(remember.isSelected());
            remember.fire();
            Assertions.assertTrue(remember.isSelected());
            remember.fire();
            Assertions.assertFalse(remember.isSelected());
            return null;
        });
    }

    @Test
    void test09CreateAccountOpensRegisterPage() throws Exception {
        fx(() -> {
            this.goToRegister();
            Assertions.assertEquals("Smart Food Delivery - Create Account", this.stage.getTitle());
            Assertions.assertTrue(this.hasLabel("Create Your Account"));
            Assertions.assertNotNull(this.field("Full Name"));
            Assertions.assertNotNull(this.field("Confirm Password"));
            return null;
        });
    }

    @Test
    void test10RegisterPageHasRequiredControls() throws Exception {
        fx(() -> {
            this.goToRegister();
            Assertions.assertNotNull(this.button("Create Account"));
            Assertions.assertNotNull(this.button("Back to Login"));
            Assertions.assertNotNull(this.link("Terms & Conditions"));
            Assertions.assertEquals(1, nodes(this.root(), CheckBox.class).size());
            return null;
        });
    }

    @Test
    void test11BackToLoginWorks() throws Exception {
        fx(() -> {
            this.goToRegister();
            this.button("Back to Login").fire();
            Assertions.assertEquals("Smart Food Delivery - Login", this.stage.getTitle());
            Assertions.assertTrue(this.hasLabel("Welcome Back"));
            return null;
        });
    }

    @Test
    void test12RegisterAccountTypeCanChange() throws Exception {
        fx(() -> {
            this.goToRegister();
            this.accountButton("Manager").fire();
            Assertions.assertEquals("Manager", this.selectedAccountType());
            this.accountButton("Delivery Driver").fire();
            Assertions.assertEquals("Delivery Driver", this.selectedAccountType());
            return null;
        });
    }

    @Test
    void test13RegisterPasswordFieldsExist() throws Exception {
        fx(() -> {
            this.goToRegister();
            Assertions.assertEquals(2, nodes(this.root(), PasswordField.class).size());
            Assertions.assertNotNull(this.field("Password"));
            Assertions.assertNotNull(this.field("Confirm Password"));
            return null;
        });
    }

    @Test
    void test14RegistrationTermsCanBeSelected() throws Exception {
        fx(() -> {
            this.goToRegister();
            CheckBox terms = (CheckBox)nodes(this.root(), CheckBox.class).get(0);
            Assertions.assertFalse(terms.isSelected());
            terms.fire();
            Assertions.assertTrue(terms.isSelected());
            return null;
        });
    }

    @Test
    void test15RegisterFieldsAcceptInput() throws Exception {
        fx(() -> {
            this.goToRegister();
            this.field("Full Name").setText("Test User");
            this.field("Email or Phone Number").setText("test@example.com");
            this.field("Password").setText("password123");
            this.field("Confirm Password").setText("password123");
            Assertions.assertEquals("Test User", this.field("Full Name").getText());
            Assertions.assertEquals("test@example.com", this.field("Email or Phone Number").getText());
            Assertions.assertEquals("password123", this.field("Confirm Password").getText());
            return null;
        });
    }

    @Test
    void test16LoginSceneHasExpectedSize() throws Exception {
        fx(() -> {
            Scene scene = this.stage.getScene();
            Assertions.assertNotNull(scene);
            Assertions.assertEquals((double)1000.0F, scene.getWidth(), (double)1.0F);
            Assertions.assertEquals((double)600.0F, scene.getHeight(), (double)1.0F);
            return null;
        });
    }
    @Test
    void test17RememberedDetailsRestoredWithoutPassword() throws Exception {
        for (String role : List.of("Customer", "Manager", "Delivery Driver")) {
            prefs.putBoolean("enabled", true);
            prefs.put("username", "Remembered User");
            prefs.put("identifier", "remember@example.com");
            prefs.put("role", role);
            fx(() -> {
                login.start(stage);
                Assertions.assertEquals("Remembered User", field("Username (optional)").getText());
                Assertions.assertEquals("remember@example.com", field("Email or Phone Number").getText());
                Assertions.assertEquals(role, selectedAccountType());
                Assertions.assertTrue(accountButton(role).isSelected());
                Assertions.assertTrue(nodes(root(), PasswordField.class).get(0).getText().isEmpty());
                Assertions.assertTrue(nodes(root(), CheckBox.class).stream().anyMatch(c -> "Remember me".equals(c.getText()) && c.isSelected()));
                return null;
            });
        }
    }
}
