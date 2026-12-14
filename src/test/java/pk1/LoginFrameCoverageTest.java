package pk1;

import java.lang.reflect.Field;
import java.util.prefs.Preferences;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pk1.PresentationLayer.LoginFrame;

class LoginFrameCoverageTest {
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
    private String originalUsername;
    private String originalEmail;
    private String originalAccountType;

    @BeforeAll
    static void startJavaFX() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        try {
            Objects.requireNonNull(latch);
            Platform.startup(latch::countDown);
        } catch (IllegalStateException var2) {
            latch.countDown();
        }

        Assertions.assertTrue(latch.await(10L, TimeUnit.SECONDS));
        Platform.setImplicitExit(false);
    }

    @BeforeEach
    void setUp() throws Exception {
        isolatePreferences();
        this.runOnFxThread(() -> {
            this.originalUsername = LoginFrame.currentUsername;
            this.originalEmail = LoginFrame.currentEmail;
            this.originalAccountType = LoginFrame.currentAccountType;
            this.login = new LoginFrame();
            this.stage = new Stage();
            this.invoke(this.login, "showLoginPage", new Class[]{Stage.class}, this.stage);
        });
    }

    @AfterEach
    void tearDown() throws Exception {
        restorePreferences();
        this.runOnFxThread(() -> {
            this.closeOtherWindows();
            if (this.stage != null) {
                this.stage.close();
            }

            LoginFrame.currentUsername = this.originalUsername;
            LoginFrame.currentEmail = this.originalEmail;
            LoginFrame.currentAccountType = this.originalAccountType;
        });
    }

    @Test
    void testLoginPageAndPasswordVisibility() throws Exception {
        this.runOnFxThread(() -> {
            Assertions.assertNotNull(this.stage.getScene());
            Assertions.assertEquals("Smart Food Delivery - Login", this.stage.getTitle());
            TextField username = this.findTextField("Username (optional)");
            TextField email = this.findTextField("Email or Phone Number");
            PasswordField password = this.findPasswordField("Password");
            Assertions.assertNotNull(username);
            Assertions.assertNotNull(email);
            Assertions.assertNotNull(password);
            Assertions.assertTrue(password.isVisible());
            Button eyeButton = this.findEyeButton();
            Assertions.assertNotNull(eyeButton);
            TextField visiblePassword = this.findVisiblePasswordField();
            Assertions.assertNotNull(visiblePassword);
            Assertions.assertFalse(visiblePassword.isVisible());
            password.setText("test12345");
            eyeButton.fire();
            Assertions.assertFalse(password.isVisible());
            Assertions.assertTrue(visiblePassword.isVisible());
            Assertions.assertEquals("test12345", visiblePassword.getText());
            eyeButton.fire();
            Assertions.assertTrue(password.isVisible());
            Assertions.assertFalse(visiblePassword.isVisible());
            Assertions.assertEquals("test12345", password.getText());
            CheckBox remember = this.findCheckBox("Remember me");
            Assertions.assertNotNull(remember);
            remember.setSelected(true);
            Assertions.assertTrue(remember.isSelected());
        });
    }

    @Test
    void testAccountTypeSelection() throws Exception {
        this.runOnFxThread(() -> {
            Assertions.assertEquals("Customer", this.getSelectedAccountType());
            ToggleButton customer = this.findAccountButton("Customer");
            ToggleButton manager = this.findAccountButton("Manager");
            ToggleButton driver = this.findAccountButton("Delivery Driver");
            Assertions.assertNotNull(customer);
            Assertions.assertNotNull(manager);
            Assertions.assertNotNull(driver);
            Assertions.assertTrue(customer.isSelected());
            manager.fire();
            Assertions.assertTrue(manager.isSelected());
            Assertions.assertEquals("Manager", this.getSelectedAccountType());
            driver.fire();
            Assertions.assertTrue(driver.isSelected());
            Assertions.assertEquals("Delivery Driver", this.getSelectedAccountType());
            customer.fire();
            Assertions.assertTrue(customer.isSelected());
            Assertions.assertEquals("Customer", this.getSelectedAccountType());
            customer.setSelected(false);
            Assertions.assertTrue(customer.isSelected());
            Assertions.assertEquals("Customer", this.getSelectedAccountType());
        });
    }

    @Test
    void testLoginMissingInformation() throws Exception {
        this.runOnFxThread(() -> {
            Button signIn = this.findButton("Sign In");
            Assertions.assertNotNull(signIn);
            this.clickWithDialog(signIn);
            Assertions.assertTrue(this.stage.isShowing());
        });
    }

    @Test
    void testRegisterPageAndValidation() throws Exception {
        this.runOnFxThread(() -> {
            Hyperlink createAccount = this.findHyperlink("Create Account");
            Assertions.assertNotNull(createAccount);
            createAccount.fire();
            Assertions.assertEquals("Smart Food Delivery - Create Account", this.stage.getTitle());
            Assertions.assertNotNull(this.findTextField("Full Name"));
            Assertions.assertNotNull(this.findTextField("Email or Phone Number"));
            Assertions.assertNotNull(this.findPasswordField("Password"));
            Assertions.assertNotNull(this.findPasswordField("Confirm Password"));
            Button createButton = this.findButton("Create Account");
            Assertions.assertNotNull(createButton);
            this.clickWithDialog(createButton);
            TextField name = this.findTextField("Full Name");
            TextField email = this.findTextField("Email or Phone Number");
            PasswordField password = this.findPasswordField("Password");
            PasswordField confirm = this.findPasswordField("Confirm Password");
            Assertions.assertNotNull(name);
            Assertions.assertNotNull(email);
            Assertions.assertNotNull(password);
            Assertions.assertNotNull(confirm);
            name.setText("Test User");
            email.setText("test@example.com");
            password.setText("password123");
            confirm.setText("different123");
            this.clickWithDialog(createButton);
            confirm.setText("password123");
            CheckBox terms = this.findFirstCheckBox();
            Assertions.assertNotNull(terms);
            this.clickWithDialog(createButton);
            terms.setSelected(true);
            password.setText("1234567");
            confirm.setText("1234567");
            this.clickWithDialog(createButton);
            password.setText("password123");
            confirm.setText("password123");
            Assertions.assertTrue(terms.isSelected());
        });
    }

    @Test
    void testTermsLinkAndBackToLogin() throws Exception {
        this.runOnFxThread(() -> {
            Hyperlink createAccount = this.findHyperlink("Create Account");
            Assertions.assertNotNull(createAccount);
            createAccount.fire();
            Hyperlink terms = this.findHyperlink("Terms & Conditions");
            Assertions.assertNotNull(terms);
            this.clickWithDialog(terms);
            Button back = this.findButton("Back to Login");
            Assertions.assertNotNull(back);
            back.fire();
            Assertions.assertEquals("Smart Food Delivery - Login", this.stage.getTitle());
            Assertions.assertNotNull(this.findTextField("Username (optional)"));
        });
    }

    @Test
    void testLoginPageHelpers() throws Exception {
        this.runOnFxThread(() -> {
            String fieldStyle = (String)this.invoke(this.login, "fieldStyle", new Class[0]);
            String buttonStyle = (String)this.invoke(this.login, "buttonStyle", new Class[0]);
            Assertions.assertNotNull(fieldStyle);
            Assertions.assertNotNull(buttonStyle);
            Assertions.assertTrue(fieldStyle.contains("-fx-background-color"));
            Assertions.assertTrue(buttonStyle.contains("-fx-background-color"));
            StackPane normalEye = (StackPane)this.invoke(this.login, "createEyeIcon", new Class[]{Boolean.TYPE}, false);
            StackPane crossedEye = (StackPane)this.invoke(this.login, "createEyeIcon", new Class[]{Boolean.TYPE}, true);
            Assertions.assertNotNull(normalEye);
            Assertions.assertNotNull(crossedEye);
            Assertions.assertEquals(2, normalEye.getChildren().size());
            Assertions.assertEquals(3, crossedEye.getChildren().size());
        });
    }

    @Test
    void testCreateAuthScene() throws Exception {
        this.runOnFxThread(() -> {
            VBox form = new VBox();
            Scene scene = (Scene)this.invoke(this.login, "createAuthScene", new Class[]{VBox.class}, form);
            Assertions.assertNotNull(scene);
            Assertions.assertInstanceOf(StackPane.class, scene.getRoot());
            StackPane root = (StackPane)scene.getRoot();
            Assertions.assertEquals(2, root.getChildren().size());
            Assertions.assertInstanceOf(ImageView.class, root.getChildren().get(0));
        });
    }

    private String getSelectedAccountType() {
        try {
            Field field = LoginFrame.class.getDeclaredField("selectedAccountType");
            field.setAccessible(true);
            return (String)field.get(this.login);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private TextField findTextField(String prompt) {
        for(Node node : this.allNodes(this.stage.getScene().getRoot())) {
            if (node instanceof TextField field) {
                if (!(node instanceof PasswordField) && prompt.equals(field.getPromptText())) {
                    return field;
                }
            }
        }

        return null;
    }

    private PasswordField findPasswordField(String prompt) {
        for(Node node : this.allNodes(this.stage.getScene().getRoot())) {
            if (node instanceof PasswordField field) {
                if (prompt.equals(field.getPromptText())) {
                    return field;
                }
            }
        }

        return null;
    }

    private TextField findVisiblePasswordField() {
        for(Node node : this.allNodes(this.stage.getScene().getRoot())) {
            if (node instanceof TextField field) {
                if (!(node instanceof PasswordField) && "Password".equals(field.getPromptText())) {
                    return field;
                }
            }
        }

        return null;
    }

    private Button findEyeButton() {
        for(Node node : this.allNodes(this.stage.getScene().getRoot())) {
            if (node instanceof Button button) {
                Node var5 = button.getGraphic();
                if (var5 instanceof StackPane graphic) {
                    if (!graphic.getChildren().isEmpty() && graphic.getChildren().get(0) instanceof SVGPath) {
                        return button;
                    }
                }
            }
        }

        return null;
    }

    private ToggleButton findAccountButton(String title) {
        for(Node node : this.allNodes(this.stage.getScene().getRoot())) {
            if (node instanceof ToggleButton button) {
                Node var6 = button.getGraphic();
                if (var6 instanceof VBox graphic) {
                    for(Node child : graphic.getChildren()) {
                        if (child instanceof Label label) {
                            if (title.equals(label.getText())) {
                                return button;
                            }
                        }
                    }
                }
            }
        }

        return null;
    }

    private Button findButton(String text) {
        for(Node node : this.allNodes(this.stage.getScene().getRoot())) {
            if (node instanceof Button button) {
                if (button.getText() != null && button.getText().contains(text)) {
                    return button;
                }
            }
        }

        return null;
    }

    private Hyperlink findHyperlink(String text) {
        for(Node node : this.allNodes(this.stage.getScene().getRoot())) {
            if (node instanceof Hyperlink link) {
                if (text.equals(link.getText())) {
                    return link;
                }
            }
        }

        return null;
    }

    private CheckBox findCheckBox(String text) {
        for(Node node : this.allNodes(this.stage.getScene().getRoot())) {
            if (node instanceof CheckBox checkBox) {
                if (text.equals(checkBox.getText())) {
                    return checkBox;
                }
            }
        }

        return null;
    }

    private CheckBox findFirstCheckBox() {
        for(Node node : this.allNodes(this.stage.getScene().getRoot())) {
            if (node instanceof CheckBox checkBox) {
                return checkBox;
            }
        }

        return null;
    }

    private List<Node> allNodes(Node root) {
        List<Node> result = new ArrayList();
        result.add(root);
        if (root instanceof Parent parent) {
            for(Node child : parent.getChildrenUnmodifiable()) {
                result.addAll(this.allNodes(child));
            }
        }

        return result;
    }

    private void clickWithDialog(Button button) {
        PauseTransition pause = new PauseTransition(Duration.millis((double)350.0F));
        pause.setOnFinished((event) -> this.closeOtherWindows());
        pause.play();
        button.fire();
    }

    private void clickWithDialog(Hyperlink link) {
        PauseTransition pause = new PauseTransition(Duration.millis((double)350.0F));
        pause.setOnFinished((event) -> this.closeOtherWindows());
        pause.play();
        link.fire();
    }

    private void closeOtherWindows() {
        for (Window window : new ArrayList<>(Window.getWindows())) {
            if (window != this.stage && window.isShowing()) {
                window.hide();
            }
        }

    }

    private Object invoke(Object target, String methodName, Class<?>[] parameterTypes, Object... args) {
        try {
            Method method = LoginFrame.class.getDeclaredMethod(methodName, parameterTypes);
            method.setAccessible(true);
            return method.invoke(target, args);
        } catch (Exception e) {
            throw new RuntimeException("Could not invoke method: " + methodName, e);
        }
    }

    private void runOnFxThread(Runnable action) throws Exception {
        if (Platform.isFxApplicationThread()) {
            action.run();
        } else {
            CountDownLatch latch = new CountDownLatch(1);
            AtomicReference<Throwable> error = new AtomicReference();
            Platform.runLater(() -> {
                try {
                    action.run();
                } catch (Throwable e) {
                    error.set(e);
                } finally {
                    latch.countDown();
                }

            });
            Assertions.assertTrue(latch.await(30L, TimeUnit.SECONDS), "JavaFX operation timed out");
            if (error.get() != null) {
                throw new AssertionError("JavaFX test failed", (Throwable)error.get());
            }
        }
    }
}
