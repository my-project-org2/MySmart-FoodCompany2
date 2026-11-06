package pk1;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import javafx.util.Duration;

public class ManagerDashboard {

    private static final String DARK = "#3b302a";
    private static final String CREAM = "#d6ccc2";
    private static final String LIGHT = "#eae0d5";
    private static final String WHITE = "#fff8f0";
    private static final String TEXT = "#2c221e";
    private static final String BORDER = "#b5a89e";

    public static boolean isRestaurantOpen = true;

    public static final ObservableList<MealItem> customMenuItems =
            FXCollections.observableArrayList();

    public static class MealItem {
        private String name;
        private double price;
        private String category;

        public MealItem(String name, double price, String category) {
            this.name = name;
            this.price = price;
            this.category = category;
        }

        public String getName() {
            return name;
        }

        public double getPrice() {
            return price;
        }

        public String getCategory() {
            return category;
        }
    }

    private TableView<Order> ordersTable;
    private ToggleButton restaurantStatusToggle;

    private Label activeOrdersCountLabel;
    private Label revenueLabel;
    private Label availableDriversLabel;

    private Timeline statsRefreshTimeline;

    public static Parent createView() {
        ManagerDashboard dashboard = new ManagerDashboard();
        return dashboard.buildDashboard();
    }

    private BorderPane buildDashboard() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + LIGHT + ";");
        root.setPrefSize(920, 560);

        VBox sidebar = createSidebar(root);
        root.setLeft(sidebar);

        ScrollPane scrollPane = new ScrollPane(createMainContent());
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background: " + LIGHT +
                        "; -fx-background-color: " + LIGHT + ";"
        );

        root.setCenter(scrollPane);

        updateStats();

        // تحديث الإحصائيات تلقائياً كل ثانيتين
        startStatsRefresh(root);

        return root;
    }

    private void startStatsRefresh(BorderPane root) {

        statsRefreshTimeline = new Timeline(
                new KeyFrame(Duration.seconds(2), e -> updateStats())
        );

        statsRefreshTimeline.setCycleCount(Timeline.INDEFINITE);
        statsRefreshTimeline.play();

        // إيقاف التحديث عند إغلاق نافذة المدير
        root.sceneProperty().addListener((observable, oldScene, newScene) -> {

            if (newScene != null) {

                newScene.windowProperty().addListener(
                        (windowObservable, oldWindow, newWindow) -> {

                            if (newWindow != null) {

                                newWindow.addEventHandler(
                                        WindowEvent.WINDOW_HIDDEN,
                                        event -> stopStatsRefresh()
                                );
                            }
                        });
            }
        });
    }

    private void stopStatsRefresh() {
        if (statsRefreshTimeline != null) {
            statsRefreshTimeline.stop();
            statsRefreshTimeline = null;
        }
    }

    private VBox createSidebar(BorderPane rootLayout) {

        VBox sidebar = new VBox(8);
        sidebar.setPadding(new Insets(15, 10, 15, 10));
        sidebar.setPrefWidth(165);
        sidebar.setStyle("-fx-background-color: " + DARK + ";");
        sidebar.setAlignment(Pos.TOP_LEFT);

        HBox brandBox = new HBox(8);
        brandBox.setAlignment(Pos.CENTER_LEFT);

        Label logoIcon = new Label("☰");
        logoIcon.setStyle(
                "-fx-font-size: 16px; -fx-text-fill: " + WHITE + ";"
        );

        Label brandLabel = new Label("Midnight Roast");
        brandLabel.setFont(Font.font("Serif", 13));
        brandLabel.setTextFill(Color.web(WHITE));

        brandBox.getChildren().addAll(logoIcon, brandLabel);

        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: " + BORDER + ";");

        Button dashboardBtn = createNavButton("🏠  Dashboard", true);
        Button liveOrdersBtn = createNavButton("📦  Live Orders", false);
        Button menuMgmtBtn = createNavButton("🍽  Menu Management", false);

        dashboardBtn.setOnAction(e -> {
            rootLayout.setCenter(new ScrollPane(createMainContent()));
            updateStats();
        });

        liveOrdersBtn.setOnAction(e ->
                rootLayout.setCenter(createOrdersManagementSection())
        );

        menuMgmtBtn.setOnAction(e ->
                rootLayout.setCenter(createMenuManagementSection())
        );

        VBox navMenu = new VBox(4);
        navMenu.getChildren().addAll(
                dashboardBtn,
                liveOrdersBtn,
                menuMgmtBtn
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = createNavButton("🚪  Log Out", false);

        logoutBtn.setOnAction(e -> {
            try {
                Stage currentStage =
                        (Stage) logoutBtn.getScene().getWindow();

                stopStatsRefresh();
                currentStage.close();

                Stage loginStage = new Stage();
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.start(loginStage);

            } catch (Exception ex) {
                showAlert("Error", "Could not return to Login screen.");
            }
        });

        sidebar.getChildren().addAll(
                brandBox,
                separator,
                navMenu,
                spacer,
                logoutBtn
        );

        return sidebar;
    }

    private Button createNavButton(String text, boolean active) {

        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);

        String bgStyle = active
                ? "-fx-background-color: #55443d;"
                : "-fx-background-color: transparent;";

        btn.setStyle(
                bgStyle +
                        "-fx-text-fill: " + WHITE + ";" +
                        "-fx-font-size: 10px;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 8 10 8 10;"
        );

        return btn;
    }

    private VBox createMainContent() {

        VBox content = new VBox(12);
        content.setPadding(new Insets(15));
        content.setStyle("-fx-background-color: " + LIGHT + ";");

        StackPane banner = createWelcomeBanner();
        HBox statsBar = createStatsBar();

        HBox managementSection = new HBox(12);
        managementSection.setAlignment(Pos.TOP_CENTER);

        VBox ordersSection = createOrdersManagementSection();
        VBox menuSection = createMenuManagementSection();

        HBox.setHgrow(ordersSection, Priority.ALWAYS);
        menuSection.setPrefWidth(260);

        managementSection.getChildren().addAll(
                ordersSection,
                menuSection
        );

        content.getChildren().addAll(
                banner,
                statsBar,
                managementSection
        );

        return content;
    }

    private StackPane createWelcomeBanner() {

        StackPane banner = new StackPane();
        banner.setPrefHeight(90);

        banner.setStyle(
                "-fx-background-color: " + DARK + ";" +
                        "-fx-background-radius: 12;" +
                        "-fx-padding: 12;"
        );

        VBox textVBox = new VBox(3);
        textVBox.setAlignment(Pos.CENTER_LEFT);

        Label welcomeTitle = new Label("Welcome, Manager!");
        welcomeTitle.setFont(Font.font("Serif", 18));
        welcomeTitle.setTextFill(Color.web(WHITE));

        Label welcomeSub = new Label(
                "Manage your restaurant and live orders efficiently."
        );

        welcomeSub.setFont(Font.font(10));
        welcomeSub.setTextFill(Color.web(CREAM));

        textVBox.getChildren().addAll(
                welcomeTitle,
                welcomeSub
        );

        banner.getChildren().add(textVBox);
        StackPane.setAlignment(textVBox, Pos.CENTER_LEFT);

        return banner;
    }

    private HBox createStatsBar() {

        HBox bar = new HBox(10);
        bar.setAlignment(Pos.CENTER_LEFT);

        activeOrdersCountLabel = new Label("0");
        revenueLabel = new Label("$0.00");

        // بطاقة عدد الطلبات النشطة
        VBox c1 = createStatCard(
                "Active Orders",
                activeOrdersCountLabel
        );

        // بطاقة إيرادات اليوم
        VBox c2 = createStatCard(
                "Today's Revenue",
                revenueLabel
        );

        // بطاقة عدد السائقين المتاحين
        availableDriversLabel = new Label("0 Drivers");

        VBox c3 = createStatCard(
                "Available Drivers",
                availableDriversLabel
        );

        // بطاقة حالة المطعم
        VBox c4 = new VBox(2);
        c4.setPadding(new Insets(6, 12, 6, 12));

        c4.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 10;"
        );

        Label t4 = new Label("Restaurant Status");
        t4.setFont(Font.font(9));
        t4.setTextFill(Color.web(TEXT));

        restaurantStatusToggle = new ToggleButton(
                isRestaurantOpen ? "OPEN" : "CLOSED"
        );

        restaurantStatusToggle.setSelected(isRestaurantOpen);

        updateRestaurantToggleStyle();

        restaurantStatusToggle.setOnAction(e -> {

            if (restaurantStatusToggle.isSelected()) {

                isRestaurantOpen = true;

                restaurantStatusToggle.setText("OPEN");
                updateRestaurantToggleStyle();

                showAlert(
                        "Restaurant Status",
                        "Restaurant is now OPEN for new orders."
                );

            } else {

                isRestaurantOpen = false;

                restaurantStatusToggle.setText("CLOSED");
                updateRestaurantToggleStyle();

                showAlert(
                        "Restaurant Status",
                        "Restaurant is now CLOSED. Customers cannot place new orders."
                );
            }
        });

        c4.getChildren().addAll(
                t4,
                restaurantStatusToggle
        );

        bar.getChildren().addAll(c1, c2, c3, c4);

        return bar;
    }

    private void updateRestaurantToggleStyle() {

        if (restaurantStatusToggle == null) {
            return;
        }

        if (isRestaurantOpen) {

            restaurantStatusToggle.setStyle(
                    "-fx-background-color: #4CAF50;" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 9px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-background-radius: 10;" +
                            "-fx-cursor: hand;"
            );

        } else {

            restaurantStatusToggle.setStyle(
                    "-fx-background-color: #D32F2F;" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 9px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-background-radius: 10;" +
                            "-fx-cursor: hand;"
            );
        }
    }

    private VBox createStatCard(String title, Label valueLabel) {

        VBox card = new VBox(2);
        card.setPadding(new Insets(6, 12, 6, 12));

        card.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 10;"
        );

        Label tLabel = new Label(title);
        tLabel.setFont(Font.font(9));
        tLabel.setTextFill(Color.web(TEXT));

        valueLabel.setFont(Font.font("Serif", 13));
        valueLabel.setTextFill(Color.web(DARK));

        card.getChildren().addAll(
                tLabel,
                valueLabel
        );

        return card;
    }

    private VBox createOrdersManagementSection() {

        VBox section = new VBox(8);
        section.setPadding(new Insets(10));

        section.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 12;"
        );

        Label label = new Label("Live Orders Management");
        label.setFont(Font.font("Serif", 13));
        label.setTextFill(Color.web(DARK));

        ordersTable = new TableView<>();
        ordersTable.setPrefHeight(160);

        ordersTable.setStyle(
                "-fx-background-color: " + LIGHT + ";"
        );

        ordersTable.setItems(OrderService.allOrders);

        TableColumn<Order, Integer> idCol =
                new TableColumn<>("Order ID");

        idCol.setCellValueFactory(
                new PropertyValueFactory<>("orderId")
        );

        TableColumn<Order, Object> statusCol =
                new TableColumn<>("Status");

        statusCol.setCellValueFactory(
                new PropertyValueFactory<>("status")
        );

        TableColumn<Order, String> totalCol =
                new TableColumn<>("Total ($)");

        totalCol.setCellValueFactory(cellData -> {

            Order order = cellData.getValue();

            double total = order.calculateTotal();

            return new javafx.beans.property.SimpleStringProperty(
                    String.format(
                            java.util.Locale.US,
                            "$%.2f",
                            total
                    )
            );
        });

        ordersTable.getColumns().addAll(
                idCol,
                statusCol,
                totalCol
        );

        HBox actions = new HBox(6);

        Button acceptBtn = styleButton("Accept & Prepare");
        Button outBtn = styleButton("Out for Delivery");
        Button completeBtn = styleButton("Mark Delivered");

        acceptBtn.setOnAction(e -> {

            Order selected = ordersTable
                    .getSelectionModel()
                    .getSelectedItem();

            if (selected != null) {

                selected.setStatus(Order.OrderStatus.PREPARING);

                ordersTable.refresh();
                updateStats();

                showAlert(
                        "Success",
                        "Order #" + selected.getOrderId() +
                                " status updated to Preparing."
                );

            } else {

                showAlert(
                        "Selection Required",
                        "Please click and select an order from the table first!"
                );
            }
        });

        outBtn.setOnAction(e -> {

            Order selected = ordersTable
                    .getSelectionModel()
                    .getSelectedItem();

            if (selected != null) {

                selected.setStatus(
                        Order.OrderStatus.OUT_FOR_DELIVERY
                );

                ordersTable.refresh();
                updateStats();

                showAlert(
                        "Success",
                        "Order #" + selected.getOrderId() +
                                " is now Out for Delivery."
                );

            } else {

                showAlert(
                        "Selection Required",
                        "Please click and select an order from the table first!"
                );
            }
        });

        completeBtn.setOnAction(e -> {

            Order selected = ordersTable
                    .getSelectionModel()
                    .getSelectedItem();

            if (selected != null) {

                selected.setStatus(Order.OrderStatus.DELIVERED);

                ordersTable.refresh();
                updateStats();

                showAlert(
                        "Success",
                        "Order #" + selected.getOrderId() +
                                " marked as Delivered."
                );

            } else {

                showAlert(
                        "Selection Required",
                        "Please click and select an order from the table first!"
                );
            }
        });

        actions.getChildren().addAll(
                acceptBtn,
                outBtn,
                completeBtn
        );

        section.getChildren().addAll(
                label,
                ordersTable,
                actions
        );

        return section;
    }

    private VBox createMenuManagementSection() {

        VBox section = new VBox(6);
        section.setPadding(new Insets(10));

        section.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 12;"
        );

        Label label = new Label("Menu Management");
        label.setFont(Font.font("Serif", 13));
        label.setTextFill(Color.web(DARK));

        TextField nameField = new TextField();
        nameField.setPromptText("Dish Name (e.g. Pizza)");

        TextField priceField = new TextField();
        priceField.setPromptText("Price ($)");

        ComboBox<String> categoryComboBox = new ComboBox<>();

        categoryComboBox.getItems().addAll(
                "Burgers",
                "Pizza",
                "Pasta",
                "Shawarma",
                "Coffee",
                "Salads",
                "Desserts",
                "Drinks",
                "Fries & Sides",
                "Fried Chicken",
                "Sushi",
                "Falafel",
                "Breakfast",
                "Ice Cream",
                "Sandwiches"
        );

        categoryComboBox.setPromptText("Select Meal Category");
        categoryComboBox.setMaxWidth(Double.MAX_VALUE);

        Button addMealBtn = styleButton("+ Add Item");

        addMealBtn.setOnAction(e -> {

            String name = nameField.getText();
            String priceStr = priceField.getText();
            String selectedCategory = categoryComboBox.getValue();

            if (name != null && !name.trim().isEmpty() &&
                    priceStr != null && !priceStr.trim().isEmpty() &&
                    selectedCategory != null) {

                try {

                    double price = Double.parseDouble(priceStr);

                    if (price > 0) {

                        customMenuItems.add(
                                new MealItem(
                                        name.trim(),
                                        price,
                                        selectedCategory
                                )
                        );

                        showAlert(
                                "Success",
                                "Dish '" + name.trim() +
                                        "' added successfully to [" +
                                        selectedCategory + "] category!"
                        );

                        nameField.clear();
                        priceField.clear();

                        categoryComboBox
                                .getSelectionModel()
                                .clearSelection();

                    } else {

                        showAlert(
                                "Invalid Price",
                                "Please enter a price greater than zero."
                        );
                    }

                } catch (NumberFormatException ex) {

                    showAlert(
                            "Invalid Format",
                            "Please enter a valid numeric value for the price."
                    );
                }

            } else {

                showAlert(
                        "Missing Information",
                        "Please fill in dish name, price, and select a category!"
                );
            }
        });

        section.getChildren().addAll(
                label,
                nameField,
                priceField,
                categoryComboBox,
                addMealBtn
        );

        return section;
    }

    private void updateStats() {

        int activeCount = 0;
        double totalRevenue = 0.0;

        for (Order order : OrderService.allOrders) {

            totalRevenue += order.calculateTotal();

            if (order.getStatus() != Order.OrderStatus.DELIVERED &&
                    order.getStatus() != Order.OrderStatus.CANCELLED) {

                activeCount++;
            }
        }

        if (activeOrdersCountLabel != null) {

            activeOrdersCountLabel.setText(
                    String.valueOf(activeCount)
            );
        }

        if (revenueLabel != null) {

            revenueLabel.setText(
                    String.format(
                            java.util.Locale.US,
                            "$%.2f",
                            totalRevenue
                    )
            );
        }

        // تحديث عدد السائقين المتاحين
        if (availableDriversLabel != null) {

            int count = AuthService.getAvailableDriversCount();

            availableDriversLabel.setText(
                    count + (count == 1 ? " Driver" : " Drivers")
            );
        }
    }

    private Button styleButton(String text) {

        Button btn = new Button(text);

        btn.setStyle(
                "-fx-background-color: " + DARK + ";" +
                        "-fx-text-fill: " + WHITE + ";" +
                        "-fx-font-size: 9px;" +
                        "-fx-background-radius: 12;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 5 10 5 10;"
        );

        return btn;
    }

    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}