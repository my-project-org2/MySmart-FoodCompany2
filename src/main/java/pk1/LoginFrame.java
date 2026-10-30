package pk1;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;


public class LoginFrame extends Application {

    private static final String DARK = "#3b302a";
    private static final String CREAM = "#d6ccc2";
    private static final String LIGHT = "#eae0d5";
    private static final String TEXT = "#2c221e";
    private static final String MUTED = "#6e615b";
    private static final String BORDER = "#b5a89e";

    @Override
    public void start(Stage primaryStage) {

        // Main layout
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
        content.setPrefSize(1000, 600);
        root.setStyle("-fx-background-color: " + DARK + ";");

        // ================= LEFT SIDE =================

        VBox leftPane = new VBox(20);
        leftPane.setAlignment(Pos.CENTER);
        leftPane.setPadding(new Insets(35));
        leftPane.setPrefWidth(440);
        leftPane.setMinWidth(300);
        HBox.setHgrow(leftPane, Priority.ALWAYS);

        Label logoIcon = new Label("♨");
        logoIcon.setStyle(
                "-fx-font-size: 54px;" +
                        "-fx-text-fill: #e6dfd5;"
        );

        Label brandTitle = new Label("MIDNIGHT ROAST");
        brandTitle.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 29px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #e6dfd5;"
        );

        Label brandSubtitle =
                new Label("S M A R T   F O O D   D E L I V E R Y");

        brandSubtitle.setStyle(
                "-fx-font-size: 9px;" +
                        "-fx-text-fill: #b5a89e;"
        );

        HBox decorativeLine = new HBox(12);
        decorativeLine.setAlignment(Pos.CENTER);

        Line line1 = new Line(0, 0, 65, 0);
        Line line2 = new Line(0, 0, 65, 0);

        line1.setStroke(Color.web(BORDER));
        line2.setStroke(Color.web(BORDER));

        Label leaf = new Label("❧");
        leaf.setStyle(
                "-fx-font-size: 19px;" +
                        "-fx-text-fill: #c5bba8;"
        );

        decorativeLine.getChildren().addAll(
                line1, leaf, line2
        );

        Label slogan = new Label("Good Food. Closer to You.");
        slogan.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 15px;" +
                        "-fx-text-fill: #e6dfd5;"
        );

        // Features
        VBox features = new VBox(22);
        features.setPadding(new Insets(12, 0, 0, 5));

        HBox exploreFeature = createFeature(
                "♧",
                "Explore",
                "Your favorite restaurants"
        );

        HBox deliveryFeature = createFeature(
                "♧",
                "Fast Delivery",
                "On time, every time"
        );

        HBox qualityFeature = createFeature(
                "☆",
                "Quality Food",
                "From trusted partners"
        );

        features.getChildren().addAll(
                exploreFeature,
                deliveryFeature,
                qualityFeature
        );

        leftPane.getChildren().addAll(
                logoIcon,
                brandTitle,
                brandSubtitle,
                decorativeLine,
                slogan,
                features
        );

        // ================= RIGHT SIDE =================

        StackPane rightContainer = new StackPane();
        rightContainer.setPadding(new Insets(30));
        rightContainer.setStyle(
                "-fx-background-color: " + CREAM + ";"
        );

        HBox.setHgrow(rightContainer, Priority.ALWAYS);
        rightContainer.setMinWidth(400);

        VBox rightPane = new VBox(15);
        rightPane.setAlignment(Pos.CENTER);
        rightPane.setPadding(new Insets(28, 24, 24, 24));
        rightPane.setMaxWidth(460);
        rightPane.setMaxHeight(550);
        rightPane.setStyle(
                "-fx-background-color: " + CREAM + ";" +
                        "-fx-background-radius: 20px;"
        );

        Label welcomeLabel = new Label("Welcome Back");
        welcomeLabel.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 31px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        Label instructionLabel =
                new Label("Sign in to continue to Midnight Roast");

        instructionLabel.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        // Account type selection
        ToggleGroup accountTypeGroup = new ToggleGroup();

        ToggleButton customerButton =
                createAccountButton("♙", "Customer",
                        "Order delicious food");

        ToggleButton managerButton =
                createAccountButton("♧", "Manager",
                        "Manage restaurants");

        ToggleButton driverButton =
                createAccountButton("♧", "Delivery Driver",
                        "Deliver happiness");

        customerButton.setToggleGroup(accountTypeGroup);
        managerButton.setToggleGroup(accountTypeGroup);
        driverButton.setToggleGroup(accountTypeGroup);

        customerButton.setSelected(true);

        HBox accountTypes = new HBox(10);
        accountTypes.setAlignment(Pos.CENTER);
        accountTypes.setFillHeight(true);

        HBox.setHgrow(customerButton, Priority.ALWAYS);
        HBox.setHgrow(managerButton, Priority.ALWAYS);
        HBox.setHgrow(driverButton, Priority.ALWAYS);

        accountTypes.getChildren().addAll(
                customerButton,
                managerButton,
                driverButton
        );

        updateAccountButtonStyle(
                customerButton, managerButton, driverButton
        );

        accountTypeGroup.selectedToggleProperty().addListener(
                (observable, oldToggle, newToggle) ->
                        updateAccountButtonStyle(
                                customerButton,
                                managerButton,
                                driverButton
                        )
        );

        // Email or phone field
        TextField emailField = new TextField();
        emailField.setPromptText("Email or Phone Number");
        emailField.setPrefHeight(45);
        emailField.setStyle(fieldStyle());

        // Password field
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setPrefHeight(45);
        passwordField.setStyle(fieldStyle());

        // Remember me and forgot password
        CheckBox rememberMe = new CheckBox("Remember me");
        rememberMe.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 11px;"
        );

        Hyperlink forgotPassword =
                new Hyperlink("Forgot password?");

        forgotPassword.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 11px;" +
                        "-fx-underline: false;"
        );

        forgotPassword.setOnAction(event ->
                showMessage(
                        "Forgot Password",
                        "Password recovery has not been implemented yet."
                )
        );

        Region optionsSpacer = new Region();
        HBox.setHgrow(optionsSpacer, Priority.ALWAYS);

        HBox optionsRow = new HBox(
                5, rememberMe, optionsSpacer, forgotPassword
        );
        optionsRow.setAlignment(Pos.CENTER_LEFT);

        // Sign in button
        Button loginButton = new Button("Sign In    →");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(43);
        loginButton.setStyle(
                "-fx-background-color: " + DARK + ";" +
                        "-fx-text-fill: #e6dfd5;" +
                        "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 15px;" +
                        "-fx-background-radius: 22px;" +
                        "-fx-cursor: hand;"
        );

        // ربط حدث تسجيل الدخول (معدل ليقبل أي إيميل طالما كلمة المرور 12345)
        loginButton.setOnAction(event -> {
            String identifier = emailField.getText().trim();
            String password = passwordField.getText();

            if (identifier.isEmpty() || password.isEmpty()) {
                showMessage(
                        "Missing Information",
                        "Please enter your email or phone number and password."
                );
                return;
            }

            Toggle selectedToggle = accountTypeGroup.getSelectedToggle();
            if (selectedToggle == null) {
                showMessage("Account Type", "Please select an account type.");
                return;
            }

            String accountType = "Customer";
            if (selectedToggle == managerButton) {
                accountType = "Manager";
            } else if (selectedToggle == driverButton) {
                accountType = "Delivery Driver";
            }

            if ("12345".equals(password)) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText(null);
                alert.setContentText("Login successful! Welcome to Midnight Roast.");
                alert.showAndWait();

                primaryStage.close();
                openDashboard(accountType, new Object());
            } else {
                showMessage("Login Failed", "Invalid password. (Hint: use '12345')");
            }
        });

        // OR separator
        Label orLabel = new Label("OR");
        orLabel.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 10px;"
        );

        Line separator1 = new Line(0, 0, 130, 0);
        Line separator2 = new Line(0, 0, 130, 0);

        separator1.setStroke(Color.web(BORDER));
        separator2.setStroke(Color.web(BORDER));

        HBox separatorBox = new HBox(
                12, separator1, orLabel, separator2
        );
        separatorBox.setAlignment(Pos.CENTER);

        // Create account
        Label noAccount =
                new Label("Don't have an account?");

        noAccount.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 11px;"
        );

        Hyperlink createAccountLink =
                new Hyperlink("Create Account");

        createAccountLink.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 11px;" +
                        "-fx-underline: true;"
        );

        createAccountLink.setOnAction(event ->
                showMessage(
                        "Create Account",
                        "Account registration has not been implemented yet."
                )
        );

        HBox signupBox = new HBox(
                5, noAccount, createAccountLink
        );
        signupBox.setAlignment(Pos.CENTER);

        rightPane.getChildren().addAll(
                welcomeLabel,
                instructionLabel,
                accountTypes,
                emailField,
                passwordField,
                optionsRow,
                loginButton,
                separatorBox,
                signupBox
        );

        rightContainer.getChildren().add(rightPane);

        content.getChildren().addAll(leftPane, rightContainer);
        root.getChildren().addAll(backgroundView, content);

        Scene scene = new Scene(root);
        primaryStage.setTitle("Midnight Roast - Login");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(760);
        primaryStage.setMinHeight(540);
        primaryStage.show();
    }

    // دالة لفتح الشاشة الرئيسية (Dashboard) المخصصة حسب نوع الحساب
    private void openDashboard(String accountType, Object user) {
        Stage dashboardStage = new Stage();
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));
        layout.setStyle("-fx-background-color: " + CREAM + ";");

        Label title = new Label("Welcome to Midnight Roast Dashboard");
        title.setStyle("-fx-font-family: 'Serif'; -fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");

        Label roleLabel = new Label("Logged in as: " + accountType);
        roleLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: " + MUTED + ";");

        layout.getChildren().addAll(title, roleLabel);

        // تخصيص الأزرار حسب نوع الحساب
        if ("Manager".equalsIgnoreCase(accountType)) {
            Button manageMenuButton = new Button("Manage Restaurant Menu");
            manageMenuButton.setStyle("-fx-background-color: " + DARK + "; -fx-text-fill: #e6dfd5; -fx-background-radius: 10px; -fx-padding: 10px 20px; -fx-cursor: hand;");
            manageMenuButton.setOnAction(e -> showMessage("Manager Control", "Here you can add, edit, or remove menu items."));

            Button viewReportsButton = new Button("View Sales & Orders");
            viewReportsButton.setStyle("-fx-background-color: " + DARK + "; -fx-text-fill: #e6dfd5; -fx-background-radius: 10px; -fx-padding: 10px 20px; -fx-cursor: hand;");
            viewReportsButton.setOnAction(e -> showMessage("Sales Report", "Total daily sales and incoming restaurant orders."));

            layout.getChildren().addAll(manageMenuButton, viewReportsButton);

        } else if ("Delivery Driver".equalsIgnoreCase(accountType)) {
            Button activeDeliveriesButton = new Button("Available Deliveries");
            activeDeliveriesButton.setStyle("-fx-background-color: " + DARK + "; -fx-text-fill: #e6dfd5; -fx-background-radius: 10px; -fx-padding: 10px 20px; -fx-cursor: hand;");
            activeDeliveriesButton.setOnAction(e -> showMessage("Driver Task", "Select an order to pick up and deliver."));

            Button updateStatusButton = new Button("Update Delivery Status");
            updateStatusButton.setStyle("-fx-background-color: " + DARK + "; -fx-text-fill: #e6dfd5; -fx-background-radius: 10px; -fx-padding: 10px 20px; -fx-cursor: hand;");
            updateStatusButton.setOnAction(e -> showMessage("Status Update", "Mark active delivery as Completed."));

            layout.getChildren().addAll(activeDeliveriesButton, updateStatusButton);

        } else {
            // Customer Dashboard
            Button browseButton = new Button("Browse Restaurants");
            browseButton.setStyle("-fx-background-color: " + DARK + "; -fx-text-fill: #e6dfd5; -fx-background-radius: 10px; -fx-padding: 10px 20px; -fx-cursor: hand;");
            browseButton.setOnAction(e -> openRestaurantsWindow());

            Button ordersButton = new Button("My Orders");
            ordersButton.setStyle("-fx-background-color: " + DARK + "; -fx-text-fill: #e6dfd5; -fx-background-radius: 10px; -fx-padding: 10px 20px; -fx-cursor: hand;");
            ordersButton.setOnAction(e -> openMyOrdersWindow());

            layout.getChildren().addAll(browseButton, ordersButton);
        }

        Button logoutButton = new Button("Log Out");
        logoutButton.setStyle("-fx-background-color: #8c7d75; -fx-text-fill: #e6dfd5; -fx-background-radius: 10px; -fx-padding: 8px 15px; -fx-cursor: hand;");
        logoutButton.setOnAction(e -> {
            dashboardStage.close();
            try {
                new LoginFrame().start(new Stage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        layout.getChildren().add(logoutButton);

        Scene scene = new Scene(layout, 650, 450);
        dashboardStage.setTitle("Midnight Roast - " + accountType + " Dashboard");
        dashboardStage.setScene(scene);
        dashboardStage.show();
    }

    private void openRestaurantsWindow() {
        Stage restaurantStage = new Stage();
        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: " + CREAM + ";");

        Label title = new Label("Available Restaurants");
        title.setStyle("-fx-font-family: 'Serif'; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");

        ListView<String> restaurantList = new ListView<>();
        restaurantList.getItems().addAll(
                "Midnight Roast - Coffee & Bakery",
                "Golden Crust Pizza",
                "Spice Route Express"
        );
        restaurantList.setPrefHeight(200);

        Button selectButton = new Button("View Menu");
        selectButton.setStyle("-fx-background-color: " + DARK + "; -fx-text-fill: #e6dfd5; -fx-background-radius: 10px; -fx-padding: 8px 15px; -fx-cursor: hand;");
        selectButton.setOnAction(e -> {
            String selected = restaurantList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                restaurantStage.close();
                openMenuWindow(selected);
            } else {
                showMessage("Selection Error", "Please select a restaurant first.");
            }
        });

        Button backButton = new Button("Back to Dashboard");
        backButton.setStyle("-fx-background-color: #8c7d75; -fx-text-fill: #e6dfd5; -fx-background-radius: 10px; -fx-padding: 8px 15px; -fx-cursor: hand;");
        backButton.setOnAction(e -> restaurantStage.close());

        layout.getChildren().addAll(title, restaurantList, selectButton, backButton);

        Scene scene = new Scene(layout, 450, 380);
        restaurantStage.setTitle("Midnight Roast - Restaurants");
        restaurantStage.setScene(scene);
        restaurantStage.show();
    }

    private void openMenuWindow(String restaurantName) {
        Stage menuStage = new Stage();
        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: " + CREAM + ";");

        Label title = new Label("Menu: " + restaurantName);
        title.setStyle("-fx-font-family: 'Serif'; -fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");

        ListView<String> menuList = new ListView<>();
        menuList.getItems().addAll(
                "Signature Espresso - $4.00",
                "Artisan Croissant - $3.50",
                "Chocolate Lava Cake - $6.00",
                "Iced Caramel Macchiato - $5.00"
        );
        menuList.setPrefHeight(200);

        Button orderButton = new Button("Add to Cart & Order");
        orderButton.setStyle("-fx-background-color: " + DARK + "; -fx-text-fill: #e6dfd5; -fx-background-radius: 10px; -fx-padding: 8px 15px; -fx-cursor: hand;");
        orderButton.setOnAction(e -> {
            String selectedItem = menuList.getSelectionModel().getSelectedItem();
            if (selectedItem != null) {
                showMessage("Order Placed", "Successfully added:\n" + selectedItem + "\nto your cart!");
            } else {
                showMessage("Selection Error", "Please select an item from the menu.");
            }
        });

        Button backButton = new Button("Back to Restaurants");
        backButton.setStyle("-fx-background-color: #8c7d75; -fx-text-fill: #e6dfd5; -fx-background-radius: 10px; -fx-padding: 8px 15px; -fx-cursor: hand;");
        backButton.setOnAction(e -> {
            menuStage.close();
            openRestaurantsWindow();
        });

        layout.getChildren().addAll(title, menuList, orderButton, backButton);

        Scene scene = new Scene(layout, 480, 400);
        menuStage.setTitle("Midnight Roast - Menu");
        menuStage.setScene(scene);
        menuStage.show();
    }

    private void openMyOrdersWindow() {
        Stage ordersStage = new Stage();
        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: " + CREAM + ";");

        Label title = new Label("My Orders & Tracking");
        title.setStyle("-fx-font-family: 'Serif'; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");

        ListView<String> ordersList = new ListView<>();
        ordersList.getItems().addAll(
                "Order #101 | Midnight Roast | Status: Out for Delivery",
                "Order #100 | Golden Crust Pizza | Status: Delivered",
                "Order #98 | Spice Route Express | Status: Preparing"
        );
        ordersList.setPrefHeight(200);

        Button detailsButton = new Button("View Order Details");
        detailsButton.setStyle("-fx-background-color: " + DARK + "; -fx-text-fill: #e6dfd5; -fx-background-radius: 10px; -fx-padding: 8px 15px; -fx-cursor: hand;");
        detailsButton.setOnAction(e -> {
            String selectedOrder = ordersList.getSelectionModel().getSelectedItem();
            if (selectedOrder != null) {
                showMessage("Order Details", "Details for:\n" + selectedOrder + "\nEstimated delivery time: 20 mins.");
            } else {
                showMessage("Selection Error", "Please select an order to view details.");
            }
        });

        Button backButton = new Button("Back to Dashboard");
        backButton.setStyle("-fx-background-color: #8c7d75; -fx-text-fill: #e6dfd5; -fx-background-radius: 10px; -fx-padding: 8px 15px; -fx-cursor: hand;");
        backButton.setOnAction(e -> ordersStage.close());

        layout.getChildren().addAll(title, ordersList, detailsButton, backButton);

        Scene scene = new Scene(layout, 500, 380);
        ordersStage.setTitle("Midnight Roast - My Orders");
        ordersStage.setScene(scene);
        ordersStage.show();
    }

    private HBox createFeature(String symbol, String title, String description) {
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

        VBox textBox = new VBox(4, featureTitle, featureDescription);
        textBox.setAlignment(Pos.CENTER_LEFT);

        return new HBox(15, icon, textBox);
    }

    private ToggleButton createAccountButton(String symbol, String title, String description) {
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

        VBox content = new VBox(5, icon, titleLabel, descriptionLabel);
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

    private void updateAccountButtonStyle(
            ToggleButton customer,
            ToggleButton manager,
            ToggleButton driver
    ) {
        ToggleButton[] buttons = { customer, manager, driver };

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
                        ((Label) node).setTextFill(Color.web(foreground));
                    }
                }
            }
        }
    }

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