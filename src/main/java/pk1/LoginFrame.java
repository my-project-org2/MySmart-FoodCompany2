package pk1;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class LoginFrame extends Application {

    private static final String DARK = "#3b302a";
    private static final String CREAM = "#d6ccc2";
    private static final String LIGHT = "#eae0d5";
    private static final String TEXT = "#2c221e";
    private static final String MUTED = "#6e615b";
    private static final String BORDER = "#b5a89e";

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

        Label subtitle = new Label("Sign in to Midnight Roast");
        subtitle.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        HBox accountTypes = createAccountTypes();

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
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

        Button signInButton = new Button("Sign In    →");
        signInButton.setMaxWidth(Double.MAX_VALUE);
        signInButton.setPrefHeight(43);
        signInButton.setStyle(buttonStyle());

        signInButton.setOnAction(event -> {

            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText();

            if (username.isEmpty() ||
                    email.isEmpty() ||
                    password.isEmpty()) {

                showMessage(
                        "Missing Information",
                        "Please enter your username, email and password."
                );
                return;
            }

            stage.hide();

            DashBoard dashboard = new DashBoard();
            dashboard.showDashboard(new Stage());
        });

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

        stage.setTitle("Midnight Roast - Login");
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
        confirmPasswordField.setStyle(fieldStyle());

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

        stage.setTitle("Midnight Roast - Create Account");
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

        // Success icon circle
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

        // Title
        Label title = new Label(
                "Account Created Successfully!"
        );

        title.setWrapText(true);
        title.setAlignment(Pos.CENTER);

        title.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        // Subtitle
        Label message = new Label(
                "Welcome to Midnight Roast!"
        );

        message.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        // Name information
        Label nameTitle = new Label("Name:");
        nameTitle.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        Label nameValue = new Label(fullName);
        nameValue.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        VBox nameBox = new VBox(4, nameTitle, nameValue);
        nameBox.setAlignment(Pos.CENTER_LEFT);

        // Email information
        Label emailTitle = new Label("Email:");
        emailTitle.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        Label emailValue = new Label(email);
        emailValue.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        VBox emailBox = new VBox(4, emailTitle, emailValue);
        emailBox.setAlignment(Pos.CENTER_LEFT);

        // Information card
        VBox informationBox = new VBox(13);
        informationBox.setPadding(new Insets(15, 20, 15, 20));
        informationBox.setMaxWidth(Double.MAX_VALUE);

        informationBox.setStyle(
                "-fx-background-color: " + LIGHT + ";" +
                        "-fx-background-radius: 15px;"
        );

        informationBox.getChildren().addAll(
                nameBox,
                emailBox
        );

        // Continue to Login button
        Button loginButton = new Button(
                "Continue to Login    →"
        );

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

        ToggleButton customerButton = createAccountButton(
                "♙", "Customer", ""
        );

        ToggleButton managerButton = createAccountButton(
                "♧", "Manager", ""
        );

        ToggleButton driverButton = createAccountButton(
                "♧", "Delivery Driver", ""
        );

        customerButton.setToggleGroup(group);
        managerButton.setToggleGroup(group);
        driverButton.setToggleGroup(group);

        customerButton.setSelected(true);
        selectedAccountType = "Customer";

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

        updateAccountButtonStyle(
                customerButton,
                managerButton,
                driverButton
        );

        group.selectedToggleProperty().addListener(
                (observable, oldToggle, newToggle) -> {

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

        return accountTypes;
    }

    // ================= COMMON PAGE DESIGN =================

    private Scene createAuthScene(VBox form) {

        StackPane root = new StackPane();
        root.setPrefSize(1000, 600);
        root.setMinSize(760, 540);

        Image backgroundImage = new Image(
                getClass().getResource("/background.jpeg").toExternalForm()
        );

        ImageView backgroundView = new ImageView(backgroundImage);
        backgroundView.fitWidthProperty().bind(root.widthProperty());
        backgroundView.fitHeightProperty().bind(root.heightProperty());
        backgroundView.setPreserveRatio(false);

        HBox content = new HBox(0);

        // LEFT SIDE

        VBox leftPane = new VBox(20);
        leftPane.setAlignment(Pos.CENTER);
        leftPane.setPadding(new Insets(35));
        leftPane.setPrefWidth(440);
        HBox.setHgrow(leftPane, Priority.ALWAYS);

        leftPane.setTranslateY(-100);
        leftPane.setSpacing(12);

        Label logoIcon = new Label("♨");
        logoIcon.setStyle(
                "-fx-font-size: 54px;" +
                        "-fx-text-fill: #e6dfd5;"
        );

        Label brandTitle = new Label("Smart Food Delivery");
        brandTitle.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 29px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #e6dfd5;"
        );

        Label brandSubtitle = new Label("");
        brandSubtitle.setStyle(
                "-fx-font-size: 9px;" +
                        "-fx-text-fill: #b5a89e;"
        );

        Line line1 = new Line(0, 0, 65, 0);
        Line line2 = new Line(0, 0, 65, 0);

        line1.setStroke(Color.web(BORDER));
        line2.setStroke(Color.web(BORDER));

        Label leaf = new Label("❧");
        leaf.setStyle(
                "-fx-font-size: 19px;" +
                        "-fx-text-fill: #c5bba8;"
        );

        HBox decorativeLine = new HBox(
                12, line1, leaf, line2
        );
        decorativeLine.setAlignment(Pos.CENTER);

        Label slogan = new Label("Good Food. Closer to You.");
        slogan.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 15px;" +
                        "-fx-text-fill: #e6dfd5;"
        );

        VBox features = new VBox(22);
        features.setPadding(new Insets(12, 0, 0, 0));

        leftPane.getChildren().addAll(
                logoIcon,
                brandTitle,
                decorativeLine,
                slogan
        );

        // RIGHT SIDE

        StackPane rightContainer = new StackPane();
        rightContainer.setPadding(new Insets(25));
        rightContainer.setStyle(
                "-fx-background-color: transparent;"
        );

        HBox.setHgrow(rightContainer, Priority.ALWAYS);
        rightContainer.setMinWidth(400);

        form.setMaxWidth(540);

        form.setStyle(
                "-fx-background-color: #f8f4ed;" +
                        "-fx-background-radius: 28px;"
        );

        rightContainer.getChildren().add(form);

        content.getChildren().addAll(
                leftPane,
                rightContainer
        );

        root.getChildren().addAll(
                backgroundView,
                content
        );

        return new Scene(root, 1000, 600);
    }

    // ================= RESTAURANTS WINDOW =================

    private void openRestaurantsWindow() {

        Stage restaurantStage = new Stage();

        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: " + CREAM + ";");

        Label title = new Label("Available Restaurants");
        title.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        ListView<String> restaurantList = new ListView<>();

        restaurantList.getItems().addAll(
                "Midnight Roast - Coffee & Bakery",
                "Golden Crust Pizza",
                "Spice Route Express"
        );

        restaurantList.setPrefHeight(200);

        Button selectButton = new Button("View Menu");
        selectButton.setStyle(dashboardButtonStyle());

        selectButton.setOnAction(e -> {

            String selected = restaurantList.getSelectionModel()
                    .getSelectedItem();

            if (selected != null) {
                restaurantStage.close();
                openMenuWindow(selected);
            } else {
                showMessage(
                        "Selection Error",
                        "Please select a restaurant first."
                );
            }
        });

        Button backButton = new Button("Back to Dashboard");
        backButton.setStyle(dashboardButtonStyle());
        backButton.setOnAction(e -> restaurantStage.close());

        layout.getChildren().addAll(
                title,
                restaurantList,
                selectButton,
                backButton
        );

        restaurantStage.setTitle("Midnight Roast - Restaurants");
        restaurantStage.setScene(new Scene(layout, 450, 380));
        restaurantStage.show();
    }

    // ================= MENU WINDOW =================

    private void openMenuWindow(String restaurantName) {

        Stage menuStage = new Stage();

        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: " + CREAM + ";");

        Label title = new Label("Menu: " + restaurantName);
        title.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        ListView<String> menuList = new ListView<>();

        menuList.getItems().addAll(
                "Signature Espresso - $4.00",
                "Artisan Croissant - $3.50",
                "Chocolate Lava Cake - $6.00",
                "Iced Caramel Macchiato - $5.00"
        );

        menuList.setPrefHeight(200);

        Button orderButton = new Button("Add to Cart & Order");
        orderButton.setStyle(dashboardButtonStyle());

        orderButton.setOnAction(e -> {

            String selectedItem = menuList.getSelectionModel()
                    .getSelectedItem();

            if (selectedItem != null) {
                showMessage(
                        "Order Placed",
                        "Successfully added:\n" +
                                selectedItem +
                                "\nto your cart!"
                );
            } else {
                showMessage(
                        "Selection Error",
                        "Please select an item from the menu."
                );
            }
        });

        Button backButton = new Button("Back to Restaurants");
        backButton.setStyle(dashboardButtonStyle());

        backButton.setOnAction(e -> {
            menuStage.close();
            openRestaurantsWindow();
        });

        layout.getChildren().addAll(
                title,
                menuList,
                orderButton,
                backButton
        );

        menuStage.setTitle("Midnight Roast - Menu");
        menuStage.setScene(new Scene(layout, 480, 400));
        menuStage.show();
    }

    // ================= MY ORDERS WINDOW =================

    private void openMyOrdersWindow() {

        Stage ordersStage = new Stage();

        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: " + CREAM + ";");

        Label title = new Label("My Orders & Tracking");
        title.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        ListView<String> ordersList = new ListView<>();

        ordersList.getItems().addAll(
                "Order #101 | Midnight Roast | Status: Out for Delivery",
                "Order #100 | Golden Crust Pizza | Status: Delivered",
                "Order #98 | Spice Route Express | Status: Preparing"
        );

        ordersList.setPrefHeight(200);

        Button detailsButton = new Button("View Order Details");
        detailsButton.setStyle(dashboardButtonStyle());

        detailsButton.setOnAction(e -> {

            String selectedOrder = ordersList.getSelectionModel()
                    .getSelectedItem();

            if (selectedOrder != null) {
                showMessage(
                        "Order Details",
                        "Details for:\n" +
                                selectedOrder +
                                "\nEstimated delivery time: 20 mins."
                );
            } else {
                showMessage(
                        "Selection Error",
                        "Please select an order to view details."
                );
            }
        });

        Button backButton = new Button("Back to Dashboard");
        backButton.setStyle(dashboardButtonStyle());
        backButton.setOnAction(e -> ordersStage.close());

        layout.getChildren().addAll(
                title,
                ordersList,
                detailsButton,
                backButton
        );

        ordersStage.setTitle("Midnight Roast - My Orders");
        ordersStage.setScene(new Scene(layout, 500, 380));
        ordersStage.show();
    }

    // ================= CREATE FEATURE =================

    private HBox createFeature(
            String symbol,
            String title,
            String description
    ) {

        Label icon = new Label(symbol);
        icon.setAlignment(Pos.CENTER);
        icon.setMinSize(43, 43);

        icon.setStyle(
                "-fx-border-color: #8c7d75;" +
                        "-fx-border-radius: 25px;" +
                        "-fx-background-radius: 25px;" +
                        "-fx-text-fill: #e6dfd5;" +
                        "-fx-font-size: 23px;"
        );

        Label featureTitle = new Label(title);
        featureTitle.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 14px;" +
                        "-fx-text-fill: #e6dfd5;"
        );

        Label featureDescription = new Label(description);
        featureDescription.setStyle(
                "-fx-font-size: 10px;" +
                        "-fx-text-fill: #b5a89e;"
        );

        VBox textBox = new VBox(
                4, featureTitle, featureDescription
        );

        textBox.setAlignment(Pos.CENTER);
        featureTitle.setAlignment(Pos.CENTER);
        featureDescription.setAlignment(Pos.CENTER);

        HBox featureRow = new HBox(15, icon, textBox);
        featureRow.setAlignment(Pos.CENTER);

        return featureRow;
    }

    // ================= ACCOUNT TYPE BUTTON =================

    private ToggleButton createAccountButton(
            String symbol,
            String title,
            String description
    ) {

        Label icon = new Label(symbol);
        icon.setStyle("-fx-font-size: 25px;");

        Label titleLabel = new Label(title);
        titleLabel.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 12px;"
        );

        Label descriptionLabel = new Label(description);
        descriptionLabel.setWrapText(true);
        descriptionLabel.setMaxWidth(95);
        descriptionLabel.setStyle("-fx-font-size: 9px;");

        VBox content = new VBox(
                5, icon, titleLabel, descriptionLabel
        );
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

    // ================= UPDATE ACCOUNT BUTTON STYLE =================

    private void updateAccountButtonStyle(
            ToggleButton customer,
            ToggleButton manager,
            ToggleButton driver
    ) {

        ToggleButton[] buttons = {
                customer, manager, driver
        };

        for (ToggleButton button : buttons) {

            boolean selected = button.isSelected();

            String background = selected ? DARK : "#d1c3b6";
            String foreground = selected ? "#e6dfd5" : TEXT;
            String border = selected ? "#e6dfd5" : CREAM;

            button.setStyle(
                    "-fx-background-color: " + background + ";" +
                            "-fx-text-fill: " + foreground + ";" +
                            "-fx-border-color: " + border + ";" +
                            "-fx-border-width: " + (selected ? "2" : "1") + ";" +
                            "-fx-border-radius: 12px;" +
                            "-fx-background-radius: 12px;"
            );

            if (button.getGraphic() instanceof VBox) {

                VBox content = (VBox) button.getGraphic();

                for (javafx.scene.Node node : content.getChildren()) {

                    if (node instanceof Label) {
                        ((Label) node).setTextFill(
                                Color.web(foreground)
                        );
                    }
                }
            }
        }
    }

    // ================= FIELD STYLE =================

    private String fieldStyle() {
        return
                "-fx-background-color: " + LIGHT + ";" +
                        "-fx-background-radius: 10px;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 10px;" +
                        "-fx-padding: 10px;" +
                        "-fx-prompt-text-fill: #8c7d75;" +
                        "-fx-text-fill: " + TEXT + ";";
    }

    // ================= BUTTON STYLE =================

    private String buttonStyle() {
        return
                "-fx-background-color: " + DARK + ";" +
                        "-fx-text-fill: #e6dfd5;" +
                        "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 15px;" +
                        "-fx-background-radius: 22px;" +
                        "-fx-cursor: hand;";
    }

    private String dashboardButtonStyle() {
        return
                "-fx-background-color: " + DARK + ";" +
                        "-fx-text-fill: #e6dfd5;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-padding: 10px 20px;" +
                        "-fx-cursor: hand;";
    }

    // ================= SHOW MESSAGE =================

    private void showMessage(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}