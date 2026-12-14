package pk1.PresentationLayer;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import pk1.ServiceLayer.AuthService;
import java.util.prefs.Preferences;
import java.util.prefs.BackingStoreException;

public class LoginFrame extends Application {

    private static final String DARK = "#3b302a";
    private static final String CREAM = "#d6ccc2";
    private static final String LIGHT = "#eae0d5";
    private static final String TEXT = "#2c221e";
    private static final String MUTED = "#6e615b";
    private static final String BORDER = "#b5a89e";
    public static String currentUsername = "";
    public static String currentEmail = "";
    public static String currentAccountType = "Customer";
    private String selectedAccountType = "Customer";

    @Override
    public void start(Stage primaryStage) {
        showLoginPage(primaryStage);
    }

    // ================= LOGIN PAGE =================

    private void showLoginPage(Stage stage) {

        VBox form = new VBox(14);
        form.setAlignment(Pos.CENTER);
        form.setPadding(new Insets(25, 30, 25, 30));
        form.setMaxWidth(420);
        form.setMaxHeight(490);

        Label title = new Label("Welcome Back");
        title.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 31px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        Label subtitle = new Label("Sign in to Smart Food Delivery");
        subtitle.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        HBox accountTypes = createAccountTypes();

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username (optional)");
        usernameField.setPrefHeight(43);
        usernameField.setStyle(fieldStyle());

        TextField emailField = new TextField();
        emailField.setPromptText("Email or Phone Number");
        emailField.setPrefHeight(43);
        emailField.setStyle(fieldStyle());

        // ================= PASSWORD FIELD =================

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setPrefHeight(43);
        passwordField.setStyle(
                fieldStyle() +
                        "-fx-padding: 10px 40px 10px 10px;"
        );

        TextField visiblePassword = new TextField();
        visiblePassword.setPromptText("Password");
        visiblePassword.setPrefHeight(43);
        visiblePassword.setStyle(
                fieldStyle() +
                        "-fx-padding: 10px 40px 10px 10px;"
        );

        visiblePassword.textProperty().bindBidirectional(
                passwordField.textProperty()
        );

        Button eyeButton = new Button();
        eyeButton.setFocusTraversable(false);
        eyeButton.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 4px;"
        );

        StackPane passwordStack = new StackPane(
                passwordField,
                visiblePassword,
                eyeButton
        );

        StackPane.setAlignment(eyeButton, Pos.CENTER_RIGHT);
        StackPane.setMargin(
                eyeButton,
                new Insets(0, 10, 0, 0)
        );

        visiblePassword.setVisible(false);
        visiblePassword.setManaged(false);

        eyeButton.setGraphic(createEyeIcon(false));

        eyeButton.setOnAction(e -> {

            boolean show = passwordField.isVisible();

            passwordField.setVisible(!show);
            passwordField.setManaged(!show);

            visiblePassword.setVisible(show);
            visiblePassword.setManaged(show);

            eyeButton.setGraphic(createEyeIcon(show));
        });

        HBox passwordBox = new HBox(passwordStack);
        HBox.setHgrow(passwordStack, Priority.ALWAYS);

        // ================= END PASSWORD FIELD =================

        CheckBox rememberMe = new CheckBox("Remember me");
        rememberMe.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 11px;"
        );

        // Restore only remembered account details, never the password.
        try {
            Preferences prefs = Preferences.userNodeForPackage(LoginFrame.class)
                    .node("rememberMe");
            if (prefs.getBoolean("enabled", false)) {
                rememberMe.setSelected(true);
                usernameField.setText(prefs.get("username", ""));
                emailField.setText(prefs.get("identifier", ""));
                String role = prefs.get("role", "Customer");
                int index = "Manager".equals(role) ? 1
                        : "Delivery Driver".equals(role) ? 2 : 0;
                ((ToggleButton) accountTypes.getChildren().get(index)).setSelected(true);
            }
        } catch (SecurityException ex) {
            // Login remains available if preferences cannot be accessed.
        }

        Button signInButton = new Button("Sign In    →");
        signInButton.setMaxWidth(Double.MAX_VALUE);
        signInButton.setPrefHeight(43);
        signInButton.setStyle(buttonStyle());

        // ================= SIGN IN ACTION =================

        signInButton.setOnAction(event -> {

            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText();

            if (email.isEmpty() ||
                    password.isEmpty()) {

                showMessage(
                        "Missing Information",
                        "Please enter your email or phone number and password."
                );
                return;
            }

            try {
                if (!AuthService.accountExists(selectedAccountType, email)) {
                    showMessage("Account not found", "No account was found. Please sign up first.");
                    return;
                }
                if (AuthService.authenticate(selectedAccountType, email, password) == null) {
                    showMessage("Incorrect password", "The password you entered is incorrect. Please try again.");
                    passwordField.requestFocus();
                    return;
                }
                currentUsername = AuthService.getDisplayName(selectedAccountType, email);
            } catch (RuntimeException ex) {
                showMessage("Storage Error", "Could not read your account. Please check local account storage.");
                return;
            }

            currentEmail = email;
            currentAccountType = selectedAccountType;

            // Save preferences only after successful authentication.
            try {
                Preferences prefs = Preferences.userNodeForPackage(LoginFrame.class)
                        .node("rememberMe");
                if (rememberMe.isSelected()) {
                    prefs.putBoolean("enabled", true);
                    prefs.put("username", currentUsername);
                    prefs.put("identifier", email);
                    prefs.put("role", selectedAccountType);
                } else {
                    prefs.clear();
                }
                prefs.flush();
            } catch (SecurityException | BackingStoreException | IllegalArgumentException ex) {
                showMessage("Remember me", "Could not save your login preferences.");
            }


            try {

                // ================= MANAGER =================

                if ("Manager".equals(selectedAccountType)) {

                    stage.hide();

                    Stage managerStage = new Stage();

                    managerStage.setTitle(
                            "Smart Food Delivery - Manager Dashboard"
                    );

                    managerStage.setScene(
                            new Scene(
                                    ManagerDashboard.createView(),
                                    760,
                                    445
                            )
                    );

                    managerStage.show();

                }

                // ================= DELIVERY DRIVER =================

                else if ("Delivery Driver".equals(selectedAccountType)) {

                    stage.hide();

                    DeliveryDriverDashboard dashboard =
                            new DeliveryDriverDashboard();

                    dashboard.showDashboard(stage);

                }

                // ================= CUSTOMER =================

                else {

                    stage.hide();

                    DashBoard dashboard = new DashBoard();

                    dashboard.showDashboard(new Stage());
                }

            } catch (Exception ex) {

                stage.show();

                // Handled via user-facing navigation message below.

                showMessage(
                        "Navigation Error",
                        "Could not open the dashboard window. " +
                                "Please check the dashboard implementation.\nDetails: " +
                                ex.getMessage()
                );
            }
        });

        // ================= CREATE ACCOUNT LINK =================

        Label noAccount = new Label("Don't have an account?");
        noAccount.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 11px;"
        );

        Hyperlink createAccountLink = new Hyperlink("Create Account");
        createAccountLink.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 11px;"
        );

        createAccountLink.setOnAction(event ->
                showRegisterPage(stage)
        );

        HBox createAccountRow = new HBox(
                5, noAccount, createAccountLink
        );

        createAccountRow.setAlignment(Pos.CENTER);

        form.getChildren().addAll(
                title,
                subtitle,
                accountTypes,
                usernameField,
                emailField,
                passwordBox,
                rememberMe,
                signInButton,
                createAccountRow
        );

        stage.setTitle("Smart Food Delivery - Login");
        stage.setScene(createAuthScene(form));
        stage.setMinWidth(760);
        stage.setMinHeight(540);
        stage.show();
    }

    // ================= EYE ICON =================

    private StackPane createEyeIcon(boolean crossed) {

        SVGPath eye = new SVGPath();

        eye.setContent(
                "M2,12 " +
                        "C5,5 9,3 12,3 " +
                        "C15,3 19,5 22,12 " +
                        "C19,19 15,21 12,21 " +
                        "C9,21 5,19 2,12 Z"
        );

        eye.setFill(Color.TRANSPARENT);
        eye.setStroke(Color.web(DARK));
        eye.setStrokeWidth(1.7);

        javafx.scene.shape.Circle pupil =
                new javafx.scene.shape.Circle(3.5);

        pupil.setFill(Color.TRANSPARENT);
        pupil.setStroke(Color.web(DARK));
        pupil.setStrokeWidth(1.7);

        StackPane icon = new StackPane(eye, pupil);
        icon.setPrefSize(24, 24);
        icon.setMinSize(24, 24);
        icon.setMaxSize(24, 24);

        if (crossed) {

            Line slash = new Line(4, 20, 20, 4);
            slash.setStroke(Color.web(DARK));
            slash.setStrokeWidth(1.8);

            icon.getChildren().add(slash);
        }

        return icon;
    }

    // ================= REGISTER PAGE =================

    private void showRegisterPage(Stage stage) {

        VBox form = new VBox(11);
        form.setAlignment(Pos.CENTER);
        form.setPadding(new Insets(18, 30, 18, 30));
        form.setMaxWidth(420);
        form.setMaxHeight(570);

        Label title = new Label("Create Your Account");
        title.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 29px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        Label subtitle = new Label(
                "Join us and enjoy a better food experience"
        );

        subtitle.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        HBox accountTypes = createAccountTypes();

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");
        nameField.setPrefHeight(42);
        nameField.setStyle(fieldStyle());

        TextField emailField = new TextField();
        emailField.setPromptText("Email or Phone Number");
        emailField.setPrefHeight(42);
        emailField.setStyle(fieldStyle());

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setPrefHeight(42);
        passwordField.setStyle(fieldStyle());

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm Password");
        confirmPasswordField.setPrefHeight(42);
        passwordField.setStyle(fieldStyle());

        CheckBox agreeTerms = new CheckBox();
        agreeTerms.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 11px;"
        );

        Label termsText = new Label("I agree to the");
        termsText.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 11px;"
        );

        Hyperlink termsLink = new Hyperlink("Terms & Conditions");
        termsLink.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 11px;"
        );

        termsLink.setOnAction(event ->
                showMessage(
                        "Terms & Conditions",
                        "Please read and accept the Terms & Conditions."
                )
        );

        HBox termsRow = new HBox(
                5, agreeTerms, termsText, termsLink
        );

        termsRow.setAlignment(Pos.CENTER_LEFT);

        Button createButton = new Button("Create Account    →");
        createButton.setMaxWidth(Double.MAX_VALUE);
        createButton.setPrefHeight(43);
        createButton.setStyle(buttonStyle());

        createButton.setOnAction(event -> {

            String fullName = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();

            if (fullName.isEmpty() ||
                    email.isEmpty() ||
                    password.isEmpty() ||
                    confirmPassword.isEmpty()) {

                showMessage(
                        "Missing Information",
                        "Please fill in all the fields."
                );
                return;
            }

            if (!password.equals(confirmPassword)) {

                showMessage(
                        "Password Error",
                        "Passwords do not match."
                );
                return;
            }

            if (!agreeTerms.isSelected()) {

                showMessage(
                        "Terms & Conditions",
                        "Please agree to the Terms & Conditions."
                );
                return;
            }

            if (password.length() < 8) {
                showMessage("Password Error", "Password must contain at least 8 characters.");
                return;
            }
            if (!AuthService.isValidIdentifier(selectedAccountType, email)) {
                showMessage("Invalid Information", "Use a valid email for Customer/Manager or phone number for Delivery Driver.");
                return;
            }
            try {
                if (AuthService.accountExists(selectedAccountType, email)) {
                    showMessage("Account already exists", "Please sign in using your existing account.");
                    return;
                }
                if (!AuthService.register(selectedAccountType, fullName, email, password)) {
                    showMessage("Registration Failed", "Please check your information and try again.");
                    return;
                }
            } catch (RuntimeException ex) {
                showMessage("Storage Error", "Your account could not be saved. Please try again.");
                return;
            }
            showRegistrationSuccess(stage, fullName, email);
        });

        Button backButton = new Button("← Back to Login");
        backButton.setMaxWidth(Double.MAX_VALUE);
        backButton.setPrefHeight(38);

        backButton.setStyle(
                "-fx-background-color: #8c7d75;" +
                        "-fx-text-fill: #ffffff;" +
                        "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 13px;" +
                        "-fx-background-radius: 20px;" +
                        "-fx-cursor: hand;"
        );

        backButton.setOnAction(event ->
                showLoginPage(stage)
        );

        form.getChildren().addAll(
                title,
                subtitle,
                accountTypes,
                nameField,
                emailField,
                passwordField,
                confirmPasswordField,
                termsRow,
                createButton,
                backButton
        );

        stage.setTitle("Smart Food Delivery - Create Account");
        stage.setScene(createAuthScene(form));
        stage.show();
    }

    // ================= REGISTRATION SUCCESS WINDOW =================

    private void showRegistrationSuccess(
            Stage loginStage,
            String fullName,
            String email
    ) {

        Stage successStage = new Stage();

        successStage.initOwner(loginStage);
        successStage.initModality(
                javafx.stage.Modality.WINDOW_MODAL
        );

        VBox layout = new VBox(16);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30, 35, 30, 35));

        layout.setStyle(
                "-fx-background-color: " + CREAM + ";" +
                        "-fx-background-radius: 25px;"
        );

        StackPane iconCircle = new StackPane();
        iconCircle.setPrefSize(75, 75);
        iconCircle.setMaxSize(75, 75);

        iconCircle.setStyle(
                "-fx-background-color: " + LIGHT + ";" +
                        "-fx-background-radius: 50%;"
        );

        Label successIcon = new Label("✓");
        successIcon.setStyle(
                "-fx-font-size: 43px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + DARK + ";"
        );

        iconCircle.getChildren().add(successIcon);

        Label title = new Label("Account Created Successfully!");
        title.setWrapText(true);
        title.setAlignment(Pos.CENTER);

        title.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        Label message = new Label("Welcome to Smart Food Delivery!");
        message.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        Label nameTitle = new Label("Name:");
        nameTitle.setStyle(
                "-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";"
        );

        Label nameValue = new Label(fullName);
        nameValue.setStyle(
                "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";"
        );

        VBox nameBox = new VBox(4, nameTitle, nameValue);
        nameBox.setAlignment(Pos.CENTER_LEFT);

        Label emailTitle = new Label("Email:");
        emailTitle.setStyle(
                "-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";"
        );

        Label emailValue = new Label(email);
        emailValue.setStyle(
                "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";"
        );

        VBox emailBox = new VBox(4, emailTitle, emailValue);
        emailBox.setAlignment(Pos.CENTER_LEFT);

        VBox informationBox = new VBox(13);
        informationBox.setPadding(new Insets(15, 20, 15, 20));
        informationBox.setMaxWidth(Double.MAX_VALUE);

        informationBox.setStyle(
                "-fx-background-color: " + LIGHT + ";" +
                        "-fx-background-radius: 15px;"
        );

        informationBox.getChildren().addAll(nameBox, emailBox);

        Button loginButton = new Button("Continue to Login    →");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(46);

        loginButton.setStyle(
                "-fx-background-color: " + DARK + ";" +
                        "-fx-text-fill: " + LIGHT + ";" +
                        "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 15px;" +
                        "-fx-background-radius: 25px;" +
                        "-fx-cursor: hand;"
        );

        loginButton.setOnAction(event -> {
            successStage.close();
            showLoginPage(loginStage);
        });

        layout.getChildren().addAll(
                iconCircle,
                title,
                message,
                informationBox,
                loginButton
        );

        Scene scene = new Scene(layout, 430, 370);

        successStage.setTitle("Registration Successful");
        successStage.setScene(scene);
        successStage.setResizable(false);
        successStage.showAndWait();
    }

    // ================= ACCOUNT TYPES =================


    private HBox createAccountTypes() {

        ToggleGroup group = new ToggleGroup();

        ToggleButton customerButton =
                createAccountButton("♙", "Customer");

        ToggleButton managerButton =
                createAccountButton("♧", "Manager");

        ToggleButton driverButton =
                createAccountButton("♧", "Delivery Driver");

        // Put all three buttons in one group
        customerButton.setToggleGroup(group);
        managerButton.setToggleGroup(group);
        driverButton.setToggleGroup(group);

        // Select Customer by default
        group.selectToggle(customerButton);
        selectedAccountType = "Customer";

        // Prevent deselecting the last selected button
        group.selectedToggleProperty().addListener(
                (observable, oldToggle, newToggle) -> {

                    if (newToggle == null) {
                        if (oldToggle != null) {
                            group.selectToggle(oldToggle);
                        }
                        return;
                    }

                    if (newToggle == customerButton) {
                        selectedAccountType = "Customer";

                    } else if (newToggle == managerButton) {
                        selectedAccountType = "Manager";

                    } else if (newToggle == driverButton) {
                        selectedAccountType = "Delivery Driver";
                    }

                    updateAccountButtonStyle(
                            customerButton,
                            managerButton,
                            driverButton
                    );
                }
        );

        HBox accountTypes = new HBox(10);
        accountTypes.setAlignment(Pos.CENTER);

        HBox.setHgrow(customerButton, Priority.ALWAYS);
        HBox.setHgrow(managerButton, Priority.ALWAYS);
        HBox.setHgrow(driverButton, Priority.ALWAYS);

        accountTypes.getChildren().addAll(
                customerButton,
                managerButton,
                driverButton
        );

        // Apply the initial selected style
        updateAccountButtonStyle(
                customerButton,
                managerButton,
                driverButton
        );

        return accountTypes;
    }


    // ================= COMMON PAGE DESIGN =================

    private Scene createAuthScene(VBox form) {

        StackPane root = new StackPane();
        root.setPrefSize(1000, 600);
        root.setMinSize(760, 540);

        ImageView backgroundView = new ImageView();

        if (getClass().getResource("/background.jpeg") != null) {

            Image backgroundImage = new Image(
                    getClass().getResource("/background.jpeg").toExternalForm()
            );

            backgroundView.setImage(backgroundImage);
        }

        backgroundView.fitWidthProperty().bind(root.widthProperty());
        backgroundView.fitHeightProperty().bind(root.heightProperty());
        backgroundView.setPreserveRatio(false);

        HBox content = new HBox(0);

        VBox leftPane = new VBox(20);
        leftPane.setAlignment(Pos.CENTER);
        leftPane.setPadding(new Insets(35));
        leftPane.setPrefWidth(440);

        HBox.setHgrow(leftPane, Priority.ALWAYS);

        leftPane.setTranslateY(-100);
        leftPane.setSpacing(12);

        Label logoIcon = new Label("♨");
        logoIcon.setStyle(
                "-fx-font-size: 54px; -fx-text-fill: #e6dfd5;"
        );

        Label brandTitle = new Label("Smart Food Delivery");
        brandTitle.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 29px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #e6dfd5;"
        );

        Line line1 = new Line(0, 0, 65, 0);
        Line line2 = new Line(0, 0, 65, 0);

        line1.setStroke(Color.web(BORDER));
        line2.setStroke(Color.web(BORDER));

        Label leaf = new Label("❧");
        leaf.setStyle(
                "-fx-font-size: 19px; -fx-text-fill: #c5bba8;"
        );

        HBox decorativeLine = new HBox(12, line1, leaf, line2);
        decorativeLine.setAlignment(Pos.CENTER);

        Label slogan = new Label("Good Food. Closer to You.");
        slogan.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 15px;" +
                        "-fx-text-fill: #e6dfd5;"
        );

        leftPane.getChildren().addAll(
                logoIcon,
                brandTitle,
                decorativeLine,
                slogan
        );

        StackPane rightContainer = new StackPane();
        rightContainer.setPadding(new Insets(25));
        rightContainer.setStyle("-fx-background-color: transparent;");

        HBox.setHgrow(rightContainer, Priority.ALWAYS);
        rightContainer.setMinWidth(400);

        form.setMaxWidth(540);

        form.setStyle(
                "-fx-background-color: #f8f4ed;" +
                        "-fx-background-radius: 28px;"
        );

        rightContainer.getChildren().add(form);

        content.getChildren().addAll(leftPane, rightContainer);

        root.getChildren().addAll(backgroundView, content);

        return new Scene(root, 1000, 600);
    }

    // ================= STYLES & HELPERS =================

    private String fieldStyle() {

        return
                "-fx-background-color: " + LIGHT + ";" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 8px;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + TEXT + ";";
    }

    private String buttonStyle() {

        return
                "-fx-background-color: " + DARK + ";" +
                        "-fx-text-fill: " + CREAM + ";" +
                        "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 20px;" +
                        "-fx-cursor: hand;";
    }

    private void updateAccountButtonStyle(
            ToggleButton customer,
            ToggleButton manager,
            ToggleButton driver
    ) {

        String baseStyle =
                "-fx-background-radius: 12px; -fx-cursor: hand; -fx-background-color: ";

        if (customer.isSelected()) {

            customer.setStyle(baseStyle + DARK + ";");
            setToggleTextColor(customer, CREAM);

        } else {

            customer.setStyle(
                    baseStyle + LIGHT +
                            "; -fx-border-color: " + BORDER +
                            "; -fx-border-radius: 12px;"
            );

            setToggleTextColor(customer, TEXT);
        }

        if (manager.isSelected()) {

            manager.setStyle(baseStyle + DARK + ";");
            setToggleTextColor(manager, CREAM);

        } else {

            manager.setStyle(
                    baseStyle + LIGHT +
                            "; -fx-border-color: " + BORDER +
                            "; -fx-border-radius: 12px;"
            );

            setToggleTextColor(manager, TEXT);
        }

        if (driver.isSelected()) {

            driver.setStyle(baseStyle + DARK + ";");
            setToggleTextColor(driver, CREAM);

        } else {

            driver.setStyle(
                    baseStyle + LIGHT +
                            "; -fx-border-color: " + BORDER +
                            "; -fx-border-radius: 12px;"
            );

            setToggleTextColor(driver, TEXT);
        }
    }

    private void setToggleTextColor(
            ToggleButton btn,
            String colorHex
    ) {

        Node content = btn.getGraphic();

        if (content instanceof VBox) {

            for (Node node : ((VBox) content).getChildren()) {

                if (node instanceof Label) {

                    Label label = (Label) node;

                    label.setStyle(
                            label.getStyle().replaceAll(
                                    "-fx-text-fill: [^;]+;",
                                    ""
                            ) +
                                    "-fx-text-fill: " + colorHex + ";"
                    );
                }
            }
        }
    }

    private ToggleButton createAccountButton(
            String symbol,
            String title
    ) {

        Label icon = new Label(symbol);
        icon.setStyle("-fx-font-size: 25px;");

        Label titleLabel = new Label(title);
        titleLabel.setStyle(
                "-fx-font-family: 'Serif'; -fx-font-size: 12px;"
        );

        VBox content = new VBox(5, icon, titleLabel);
        content.setAlignment(Pos.CENTER);

        ToggleButton button = new ToggleButton();

        button.setGraphic(content);
        button.setText("");
        button.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        button.setAlignment(Pos.CENTER);
        button.setPrefHeight(108);
        button.setMinWidth(0);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPadding(new Insets(8, 3, 8, 3));
        button.setCursor(javafx.scene.Cursor.HAND);

        return button;
    }

    private void showMessage(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        javafx.stage.Window.getWindows().stream()
                .filter(w -> w.isShowing() && w.isFocused()).findFirst().ifPresent(alert::initOwner);
        alert.initStyle(javafx.stage.StageStyle.UNDECORATED);
        DialogPane pane = alert.getDialogPane();
        pane.setGraphic(null);
        pane.setPrefWidth(440);
        pane.setStyle("-fx-background-color: #fff8f0; -fx-border-color: " + BORDER + "; -fx-padding: 22;");
        Label brand = new Label("SMART FOOD DELIVERY");
        brand.setStyle("-fx-text-fill: #806655; -fx-font-weight: bold;");
        Label icon = new Label("!");
        icon.setAlignment(Pos.CENTER);
        icon.setMinSize(46, 46);
        icon.setStyle("-fx-background-color: #b77932; -fx-background-radius: 50; -fx-text-fill: white; -fx-font-size: 25px; -fx-font-weight: bold;");
        Label heading = new Label(title);
        heading.setWrapText(true);
        heading.setStyle("-fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");
        HBox top = new HBox(14, icon, heading);
        top.setAlignment(Pos.CENTER_LEFT);
        Label body = new Label(message);
        body.setWrapText(true);
        body.setMaxWidth(390);
        body.setStyle("-fx-font-size: 14px; -fx-text-fill: " + TEXT + ";");
        pane.setContent(new VBox(15, brand, top, new Separator(), body));
        Button ok = (Button) pane.lookupButton(ButtonType.OK);
        ok.setStyle(buttonStyle() + "-fx-padding: 10 24;");
        alert.showAndWait();
    }

    private void showGmailError() {

        Stage errorStage = new Stage();

        errorStage.initModality(
                javafx.stage.Modality.APPLICATION_MODAL
        );

        errorStage.setTitle("Invalid Email");
        errorStage.setResizable(false);

        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(25, 30, 25, 30));

        layout.setStyle(
                "-fx-background-color: " + CREAM + ";" +
                        "-fx-background-radius: 20;"
        );

        Label icon = new Label("@");
        icon.setStyle(
                "-fx-font-size: 35px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + DARK + ";"
        );

        Label title = new Label("Invalid Email Address");
        title.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 21px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        Label message = new Label(
                "Please enter a valid Gmail address."
        );

        message.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        Label example = new Label("Example: name@gmail.com");

        example.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + DARK + ";" +
                        "-fx-background-color: " + LIGHT + ";" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 12 20 12 20;"
        );

        Button okButton = new Button("Got it");
        okButton.setPrefWidth(150);
        okButton.setPrefHeight(38);

        okButton.setStyle(
                "-fx-background-color: " + DARK + ";" +
                        "-fx-text-fill: " + CREAM + ";" +
                        "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 14px;" +
                        "-fx-background-radius: 20px;" +
                        "-fx-cursor: hand;"
        );

        okButton.setOnAction(e -> errorStage.close());

        layout.getChildren().addAll(
                icon,
                title,
                message,
                example,
                okButton
        );

        Scene scene = new Scene(layout, 350, 270);

        errorStage.setScene(scene);
        errorStage.showAndWait();
    }

}