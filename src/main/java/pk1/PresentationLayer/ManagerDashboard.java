package pk1.PresentationLayer;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import javafx.util.Duration;

import java.net.URL;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import pk1.DomainLayer.*;
import pk1.ServiceLayer.AuthService;
import pk1.ServiceLayer.DeliveryService;
import pk1.ServiceLayer.NotificationService;
import pk1.ServiceLayer.OrderService;

import java.util.Locale;
import java.util.Map;

public class ManagerDashboard {

    private static final String DARK = "#3b302a";
    private static final String CREAM = "#d6ccc2";
    private static final String LIGHT = "#eae0d5";
    private static final String WHITE = "#fff8f0";
    private static final String TEXT = "#2c221e";
    private static final String BORDER = "#b5a89e";
    private static final String GREEN = "#438b58";
    private static final String RED = "#b64b47";

    // Compatibility with existing customer classes
    public static boolean isRestaurantOpen = true;

    public static final Map<String, Boolean> restaurantStatuses =
            new LinkedHashMap<>();

    static {
        restaurantStatuses.put("Burger House", true);
        restaurantStatuses.put("Pizza Land", true);
        restaurantStatuses.put("Pasta Bella", true);
        restaurantStatuses.put("Green Bowl", true);
        restaurantStatuses.put("The Coffee Spot", true);
        restaurantStatuses.put("Shawarma City", true);
    }

    public static boolean isRestaurantOpen(String restaurantName) {
        return restaurantStatuses.getOrDefault(
                restaurantName, false
        );
    }

    public static void setRestaurantOpen(
            String restaurantName, boolean open) {

        if (restaurantStatuses.containsKey(restaurantName)) {
            restaurantStatuses.put(restaurantName, open);
        }

        isRestaurantOpen = restaurantStatuses.values()
                .stream()
                .anyMatch(Boolean::booleanValue);
    }

    // Keep the original shared list for DashBoard compatibility.
    public static final ObservableList<MealItem> customMenuItems =
            FXCollections.observableArrayList();

    // --------------------------------------------------
    // MEAL ITEM
    // --------------------------------------------------

    public static class MealItem {

        private String name;
        private double price;
        private String category;
        private String restaurantName;

        // Original constructor: kept for compatibility.
        public MealItem(String name, double price, String category) {
            this(name, price, category, "Unassigned");
        }

        // New constructor: associates a meal with a restaurant.
        public MealItem(
                String name,
                double price,
                String category,
                String restaurantName) {

            this.name = name;
            this.price = price;
            this.category = category;
            this.restaurantName = restaurantName;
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

        public String getRestaurantName() {
            return restaurantName;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void setPrice(double price) {
            this.price = price;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public void setRestaurantName(String restaurantName) {
            this.restaurantName = restaurantName;
        }
    }

    // Used by customer pages to get meals for one restaurant.
    public static ObservableList<MealItem> getMealsForRestaurant(
            String restaurantName) {

        ObservableList<MealItem> meals =
                FXCollections.observableArrayList();

        if (restaurantName == null) {
            return meals;
        }

        for (MealItem meal : customMenuItems) {

            if (restaurantName.equals(meal.getRestaurantName())) {
                meals.add(meal);
            }
        }

        return meals;
    }

    private static final ObservableList<ManagedDriver> managedDrivers = FXCollections.observableArrayList();
    private static final javafx.collections.ObservableMap<Integer, Integer> assignedDrivers =
            FXCollections.observableMap(new LinkedHashMap<>());
    private static final ObservableList<String> driverNotifications = FXCollections.observableArrayList();
    private static int nextDriverId = 1;

    public static class ManagedDriver {
        private final int id;
        private String name, phone, vehicle, status;
        private double distanceKm, etaMinutes;
        private double batteryPercentage = 0.0;
        public ManagedDriver(int id, String name, String phone, String vehicle,
                             String status, double distanceKm, double etaMinutes) {
            this.id = id; this.name = name; this.phone = phone;
            this.vehicle = vehicle; this.status = status;
            this.distanceKm = distanceKm; this.etaMinutes = etaMinutes;
        }
        public int getId() { return id; }
        public String getName() { return name; }
        public String getPhone() { return phone; }
        public String getVehicle() { return vehicle; }
        public String getStatus() { return status; }
        public double getDistanceKm() { return distanceKm; }
        public double getEtaMinutes() { return etaMinutes; }
    }

    public static ObservableList<ManagedDriver> getManagedDrivers() {
        return managedDrivers;
    }

    public static Integer getAssignedDriverId(int orderId) {
        return assignedDrivers.get(orderId);
    }

    public static ObservableList<String> getDriverNotifications() {
        return driverNotifications;
    }

    private static void logDriverNotification(String message) {
        driverNotifications.add(0, java.time.LocalTime.now().withNano(0) + "  " + message);
    }

    // Observe assignment changes directly, without polling.
    static {
        assignedDrivers.addListener(
                (javafx.collections.MapChangeListener<Integer, Integer>) change -> {
                    if (change.wasRemoved()) {
                        int releasedId = change.getValueRemoved();
                        if (!assignedDrivers.containsValue(releasedId)) {
                            for (ManagedDriver driver : managedDrivers) {
                                if (driver.id == releasedId) {
                                    driver.status = "AVAILABLE";
                                    logDriverNotification("Driver " + driver.name + " is available again.");
                                    break;
                                }
                            }
                        }
                    }
                    if (change.wasAdded()) {
                        for (ManagedDriver driver : managedDrivers) {
                            if (driver.id == change.getValueAdded()) {
                                logDriverNotification("Driver " + driver.name
                                        + " assigned to order #" + change.getKey() + ".");
                                break;
                            }
                        }
                    }
                });
    }

    // Shared observer for order status notifications in the in-app log.
    private static final OrderObserver orderLogObserver = order -> {
        logDriverNotification("Order #" + order.getOrderId()
                + " status changed to " + order.getStatus() + ".");
    };

    public static void registerOrderObserver(Order order) {
        if (order != null) {
            order.addObserver(orderLogObserver);
        }
    }

    private TableView<Order> ordersTable;

    private Label activeOrdersCountLabel;
    private Label revenueLabel;
    private Label availableDriversLabel;

    private Timeline statsRefreshTimeline;

    // --------------------------------------------------
    // CREATE VIEW
    // --------------------------------------------------

    public static Parent createView() {

        ManagerDashboard dashboard = new ManagerDashboard();
        BorderPane root = dashboard.buildDashboard();

        root.sceneProperty().addListener((obs, oldScene, scene) -> {

            if (scene != null) {

                scene.windowProperty().addListener(
                        (o, oldWindow, window) -> {

                            if (window instanceof Stage) {

                                Stage stage = (Stage) window;

                                Platform.runLater(() -> {
                                    stage.setTitle("Smart Food Delivery");
                                    stage.setMaximized(false);
                                    stage.setResizable(false);
                                    stage.setWidth(1050);
                                    stage.setHeight(650);
                                    stage.centerOnScreen();
                                });
                            }
                        }
                );
            }
        });

        return root;
    }

    private BorderPane buildDashboard() {

        BorderPane root = new BorderPane();

        root.setStyle(
                "-fx-background-color: " + LIGHT + ";"
        );

        root.setPrefSize(1050, 650);

        root.setLeft(createSidebar(root));

        showDashboardContent(root);
        updateStats();
        startStatsRefresh(root);

        return root;
    }

    // --------------------------------------------------
    // SCROLLING
    // --------------------------------------------------

    private ScrollPane createStyledScrollPane(VBox content) {

        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setStyle(
                "-fx-background: " + LIGHT + ";" +
                        "-fx-background-color: " + LIGHT + ";" +
                        "-fx-border-color: transparent;"
        );

        content.minHeightProperty().bind(
                Bindings.createDoubleBinding(
                        () -> scrollPane.getViewportBounds().getHeight(),
                        scrollPane.viewportBoundsProperty()
                )
        );

        return scrollPane;
    }


    private void showDashboardContent(BorderPane root) {

        VBox homeContent = createMainContent();

        ScrollPane homeScroll = new ScrollPane(homeContent);

        // Allow vertical scrolling
        homeScroll.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        // Hide horizontal scrollbar
        homeScroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        // Fit dashboard content to available width
        homeScroll.setFitToWidth(true);

        // Smooth appearance matching the dashboard
        homeScroll.setStyle(
                "-fx-background-color: #f2e5d7;"
                        + "-fx-background: #f2e5d7;"
                        + "-fx-border-color: transparent;"
        );

        // Start at the top of the dashboard
        homeScroll.setVvalue(0);

        root.setCenter(homeScroll);
    }


    private void showSection(BorderPane root, VBox section) {

        VBox wrapper = new VBox(section);

        wrapper.setPadding(new Insets(18));
        wrapper.setFillWidth(true);

        wrapper.setStyle(
                "-fx-background-color: " + LIGHT + ";"
        );

        section.setMaxWidth(Double.MAX_VALUE);

        ScrollPane scrollPane = new ScrollPane(wrapper);

        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);
        scrollPane.setPannable(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.ALWAYS
        );

        scrollPane.setStyle(
                "-fx-background: " + LIGHT + ";" +
                        "-fx-background-color: " + LIGHT + ";" +
                        "-fx-border-color: transparent;"
        );

        root.setCenter(scrollPane);
    }

    // --------------------------------------------------
    // STATISTICS REFRESH
    // --------------------------------------------------

    private void startStatsRefresh(BorderPane root) {

        statsRefreshTimeline = new Timeline(
                new KeyFrame(
                        Duration.seconds(2),
                        e -> updateStats()
                )
        );

        statsRefreshTimeline.setCycleCount(
                Timeline.INDEFINITE
        );

        statsRefreshTimeline.play();

        root.sceneProperty().addListener(
                (observable, oldScene, newScene) -> {

                    if (newScene != null) {

                        newScene.windowProperty().addListener(
                                (windowObservable, oldWindow, newWindow) -> {

                                    if (newWindow != null) {

                                        newWindow.addEventHandler(
                                                WindowEvent.WINDOW_HIDDEN,
                                                event -> stopStatsRefresh()
                                        );
                                    }
                                }
                        );
                    }
                }
        );
    }

    private void stopStatsRefresh() {

        if (statsRefreshTimeline != null) {
            statsRefreshTimeline.stop();
            statsRefreshTimeline = null;
        }
    }

    // --------------------------------------------------
    // SIDEBAR
    // --------------------------------------------------

    private VBox createSidebar(BorderPane rootLayout) {

        VBox sidebar = new VBox(10);

        sidebar.setPadding(
                new Insets(20, 12, 18, 12)
        );

        sidebar.setPrefWidth(190);
        sidebar.setMinWidth(190);

        sidebar.setStyle(
                "-fx-background-color: " + DARK + ";"
        );

        sidebar.setAlignment(Pos.TOP_LEFT);

        HBox brandBox = new HBox(8);
        brandBox.setAlignment(Pos.CENTER_LEFT);

        Label logoIcon = new Label("☰");

        logoIcon.setStyle(
                "-fx-font-size: 19px;" +
                        "-fx-text-fill: " + WHITE + ";"
        );

        Label brandLabel = new Label(
                "Smart Food Delivery"
        );

        brandLabel.setFont(Font.font("Serif", 14));
        brandLabel.setWrapText(true);
        brandLabel.setTextFill(Color.web(WHITE));

        brandBox.getChildren().addAll(
                logoIcon, brandLabel
        );

        Separator separator = new Separator();

        separator.setStyle(
                "-fx-background-color: " + BORDER + ";"
        );

        Button dashboardBtn = createNavButton(
                "⌂  Dashboard", true
        );

        Button liveOrdersBtn = createNavButton(
                "▣  Live Orders", false
        );

        Button menuMgmtBtn = createNavButton(
                "☷  Menu Management", false
        );

        Button restaurantsBtn = createNavButton(
                "♨  Restaurants Management", false
        );

        Button driversBtn = createNavButton(
                "🚗  Driver Management", false
        );

        Button[] navButtons = {
                dashboardBtn,
                liveOrdersBtn,
                menuMgmtBtn,
                restaurantsBtn,
                driversBtn
        };

        dashboardBtn.setOnAction(e -> {

            selectNavButton(navButtons, dashboardBtn);

            showDashboardContent(rootLayout);
            updateStats();
        });

        liveOrdersBtn.setOnAction(e -> {

            selectNavButton(navButtons, liveOrdersBtn);

            showSection(
                    rootLayout,
                    createOrdersManagementSection()
            );
        });

        menuMgmtBtn.setOnAction(e -> {

            selectNavButton(navButtons, menuMgmtBtn);

            showSection(
                    rootLayout,
                    createMenuManagementSection()
            );
        });

        restaurantsBtn.setOnAction(e -> {

            selectNavButton(navButtons, restaurantsBtn);

            showSection(
                    rootLayout,
                    createRestaurantsManagementSection()
            );
        });

        driversBtn.setOnAction(e -> {
            selectNavButton(navButtons, driversBtn);
            showSection(rootLayout, createDriversManagementSection());
        });

        VBox navMenu = new VBox(8);

        navMenu.getChildren().addAll(
                dashboardBtn,
                liveOrdersBtn,
                menuMgmtBtn,
                restaurantsBtn,
                driversBtn
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = createNavButton(
                "↪  Log Out", false
        );

        logoutBtn.setOnAction(e -> {

            try {

                Stage currentStage = (Stage)
                        logoutBtn.getScene().getWindow();

                stopStatsRefresh();
                currentStage.close();

                Stage loginStage = new Stage();
                LoginFrame loginFrame = new LoginFrame();

                loginFrame.start(loginStage);

            } catch (Exception ex) {

                ex.printStackTrace();

                showAlert(
                        "Error",
                        "Could not return to Login screen."
                );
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
        btn.setPrefHeight(48);
        btn.setMinHeight(48);

        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(0, 12, 0, 15));

        applyNavStyle(btn, active);

        return btn;
    }

    private void applyNavStyle(Button btn, boolean active) {

        btn.setStyle(
                "-fx-background-color: " +
                        (active ? "#71594b" : "transparent") + ";" +
                        "-fx-text-fill: " + WHITE + ";" +
                        "-fx-font-size: 13px;" +
                        "-fx-background-radius: 12px;" +
                        "-fx-cursor: hand;"
        );
    }

    private void selectNavButton(
            Button[] buttons, Button selected) {

        for (Button button : buttons) {
            applyNavStyle(button, button == selected);
        }
    }

    // --------------------------------------------------
    // HOME DASHBOARD
    // --------------------------------------------------

    private VBox analyticsHome;

    private VBox createMainContent() {

        VBox content = new VBox(15);

        content.setPadding(new Insets(18));
        content.setStyle(
                "-fx-background-color: " + LIGHT + ";"
        );

        content.setFillWidth(true);
        content.setMaxWidth(Double.MAX_VALUE);

        analyticsHome = new VBox(14);
        analyticsHome.setMaxWidth(Double.MAX_VALUE);

        refreshHomeAnalytics();

        content.getChildren().addAll(
                createWelcomeBanner(),
                createStatsBar(),
                analyticsHome
        );

        return content;
    }

    private void refreshHomeAnalytics() {

        if (analyticsHome == null) {
            return;
        }

        int total = OrderService.allOrders.size();

        int preparing = 0;
        int onRoad = 0;
        int delivered = 0;
        int cancelled = 0;

        double deliveredValue = 0;

        // Read real orders from the application
        for (Order order : OrderService.allOrders) {

            if (order.getStatus() == Order.OrderStatus.DELIVERED) {

                delivered++;
                deliveredValue += order.calculateFinalTotal();

            } else if (order.getStatus()
                    == Order.OrderStatus.CANCELLED) {

                cancelled++;

            } else if (order.getStatus()
                    == Order.OrderStatus.OUT_FOR_DELIVERY) {

                onRoad++;

            } else if (order.getStatus()
                    == Order.OrderStatus.PREPARING) {

                preparing++;
            }
        }

        int other = Math.max(
                0,
                total - preparing - onRoad - delivered - cancelled
        );

        int completed = delivered + cancelled;

        double successRate = completed == 0
                ? 0
                : 100.0 * delivered / completed;

        // Real restaurant availability
        int openRestaurants = 0;

        for (Boolean open : restaurantStatuses.values()) {

            if (Boolean.TRUE.equals(open)) {
                openRestaurants++;
            }
        }

        // Real managed driver statuses
        int availableDrivers = 0;
        int busyDrivers = 0;

        for (ManagedDriver driver : managedDrivers) {

            if ("AVAILABLE".equals(driver.getStatus())) {
                availableDrivers++;
            }

            if ("BUSY".equals(driver.getStatus())) {
                busyDrivers++;
            }
        }

        // ================= ORDER STATUS =================

        VBox ordersPanel = homePanel(
                "Order Status Overview",
                "Live statistics from actual customer orders"
        );

        ordersPanel.getChildren().addAll(
                homeProgress(
                        "Delivered",
                        delivered,
                        total,
                        GREEN
                ),
                homeProgress(
                        "Preparing",
                        preparing,
                        total,
                        "#a67c52"
                ),
                homeProgress(
                        "Out for Delivery",
                        onRoad,
                        total,
                        "#577c9b"
                ),
                homeProgress(
                        "Other Active",
                        other,
                        total,
                        "#8d7b70"
                ),
                homeProgress(
                        "Cancelled",
                        cancelled,
                        total,
                        RED
                )
        );

        // ================= PERFORMANCE =================

        VBox performancePanel = homePanel(
                "Delivery Performance",
                "Calculated from completed orders, not customer reviews"
        );

        Label successLabel = new Label(
                completed == 0
                        ? "No completed orders yet"
                        : String.format(
                        Locale.US,
                        "%.1f%% successful deliveries",
                        successRate
                )
        );

        successLabel.setFont(Font.font("Serif", 21));
        successLabel.setTextFill(Color.web(DARK));

        performancePanel.getChildren().addAll(
                successLabel,
                homeProgress(
                        "Successful Deliveries",
                        delivered,
                        completed,
                        GREEN
                ),
                homeInfo(
                        "Delivered Order Value",
                        String.format(
                                Locale.US,
                                "$%.2f",
                                deliveredValue
                        )
                ),
                homeInfo(
                        "Completed Orders",
                        String.valueOf(completed)
                )
        );

        // ================= RESTAURANT ACTIVITY =================

        VBox activityPanel = homePanel(
                "Restaurant & Driver Activity",
                "Current data from the manager's records"
        );

        activityPanel.getChildren().addAll(
                homeInfo(
                        "Open Restaurants",
                        openRestaurants
                                + " / "
                                + restaurantStatuses.size()
                ),
                homeInfo(
                        "Menu Items",
                        String.valueOf(customMenuItems.size())
                ),
                homeInfo(
                        "Available Drivers",
                        String.valueOf(availableDrivers)
                ),
                homeInfo(
                        "Busy Drivers",
                        String.valueOf(busyDrivers)
                ),
                homeInfo(
                        "Assigned Deliveries",
                        String.valueOf(assignedDrivers.size())
                )
        );

        // ================= LAYOUT =================

        HBox bottomRow = new HBox(
                14,
                performancePanel,
                activityPanel
        );

        HBox.setHgrow(
                performancePanel,
                Priority.ALWAYS
        );

        HBox.setHgrow(
                activityPanel,
                Priority.ALWAYS
        );

        performancePanel.setMaxWidth(Double.MAX_VALUE);
        activityPanel.setMaxWidth(Double.MAX_VALUE);

        analyticsHome.getChildren().setAll(
                ordersPanel,
                bottomRow
        );
    }

    // ================= PANEL DESIGN =================

    private VBox homePanel(
            String title,
            String subtitle) {

        VBox panel = new VBox(11);

        panel.setPadding(new Insets(17));
        panel.setMaxWidth(Double.MAX_VALUE);

        panel.setStyle(
                "-fx-background-color: " + WHITE + ";"
                        + "-fx-background-radius: 14;"
                        + "-fx-border-color: " + BORDER + ";"
                        + "-fx-border-radius: 14;"
        );

        Label heading = new Label(title);

        heading.setFont(Font.font("Serif", 19));
        heading.setTextFill(Color.web(DARK));

        Label description = new Label(subtitle);

        description.setFont(Font.font(11));
        description.setWrapText(true);
        description.setTextFill(Color.web(TEXT));

        panel.getChildren().addAll(
                heading,
                description
        );

        return panel;
    }

    // ================= PROGRESS BAR =================

    private VBox homeProgress(
            String name,
            int count,
            int total,
            String color) {

        Label title = new Label(
                name + "  (" + count + ")"
        );

        title.setTextFill(Color.web(TEXT));

        double progressValue = total == 0
                ? 0
                : (double) count / total;

        ProgressBar progress = new ProgressBar(
                progressValue
        );

        progress.setMaxWidth(Double.MAX_VALUE);
        progress.setPrefHeight(11);

        progress.setStyle(
                "-fx-accent: " + color + ";"
        );

        VBox box = new VBox(
                4,
                title,
                progress
        );

        return box;
    }

    // ================= INFORMATION ROW =================

    private HBox homeInfo(
            String label,
            String value) {

        Label left = new Label(label);

        left.setTextFill(Color.web(TEXT));

        Label right = new Label(value);

        right.setFont(Font.font("Serif", 15));
        right.setTextFill(Color.web(DARK));

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        HBox row = new HBox(
                8,
                left,
                spacer,
                right
        );

        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

    private StackPane createWelcomeBanner() {

        StackPane banner = new StackPane();

        banner.setPrefHeight(115);
        banner.setMinHeight(115);
        banner.setMaxHeight(115);
        banner.setMaxWidth(Double.MAX_VALUE);

        banner.setStyle(
                "-fx-background-color: " + DARK + ";" +
                        "-fx-background-radius: 14;" +
                        "-fx-padding: 22;"
        );

        String username = LoginFrame.currentUsername;

        if (username == null ||
                username.trim().isEmpty() ||
                username.equalsIgnoreCase("Guest")) {

            username = "Manager";
        }

        Label welcomeTitle = new Label(
                "Welcome, " + username + "!"
        );

        welcomeTitle.setFont(Font.font("Serif", 25));
        welcomeTitle.setTextFill(Color.web(WHITE));

        Label welcomeSub = new Label(
                "Here's what's happening with your restaurants today."
        );

        welcomeSub.setFont(Font.font(12));
        welcomeSub.setTextFill(Color.web(CREAM));
        welcomeSub.setWrapText(true);

        VBox textBox = new VBox(
                8,
                welcomeTitle,
                welcomeSub
        );

        textBox.setAlignment(Pos.CENTER_LEFT);

        banner.getChildren().add(textBox);

        StackPane.setAlignment(
                textBox,
                Pos.CENTER_LEFT
        );

        return banner;
    }

    private HBox createStatsBar() {

        HBox bar = new HBox(14);

        bar.setAlignment(Pos.CENTER);
        bar.setMaxWidth(Double.MAX_VALUE);

        activeOrdersCountLabel = new Label("0");
        availableDriversLabel = new Label("0 Drivers");
        revenueLabel = new Label("$0.00");

        VBox ordersCard = createStatCard(
                "Active Orders",
                activeOrdersCountLabel
        );

        VBox driversCard = createStatCard(
                "Available Drivers",
                availableDriversLabel
        );

        VBox revenueCard = createStatCard(
                "Today's Revenue",
                revenueLabel
        );

        VBox[] cards = {
                ordersCard, driversCard, revenueCard
        };

        for (VBox card : cards) {

            card.setMaxWidth(Double.MAX_VALUE);
            card.setMinWidth(0);
            card.setPrefHeight(100);

            HBox.setHgrow(card, Priority.ALWAYS);
        }

        bar.getChildren().addAll(cards);

        bar.widthProperty().addListener(
                (obs, oldWidth, newWidth) -> {

                    double width =
                            (newWidth.doubleValue() - 28) / 3;

                    if (width > 0) {

                        for (VBox card : cards) {
                            card.setPrefWidth(width);
                        }
                    }
                }
        );

        return bar;
    }

    private VBox createStatCard(
            String title, Label valueLabel) {

        VBox card = new VBox(8);

        card.setPadding(new Insets(14));

        card.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 12;"
        );

        Label titleLabel = new Label(title);

        titleLabel.setFont(Font.font(12));
        titleLabel.setTextFill(Color.web(TEXT));
        titleLabel.setWrapText(true);

        valueLabel.setFont(Font.font("Serif", 20));
        valueLabel.setTextFill(Color.web(DARK));

        card.getChildren().addAll(
                titleLabel, valueLabel
        );

        return card;
    }

    // --------------------------------------------------
    // RESTAURANT IMAGES
    // --------------------------------------------------

    private String getRestaurantImage(String restaurantName) {

        switch (restaurantName) {

            case "Burger House":
                return "/Burgers.png";

            case "Pizza Land":
                return "/Pizza.png";

            case "Pasta Bella":
                return "/Pasta.png";

            case "Green Bowl":
                return "/salad.png";

            case "The Coffee Spot":
                return "/Coffee.png";

            case "Shawarma City":
                return "/Shawarma.png";

            default:
                return "/background.png";
        }
    }

    private StackPane createCircularRestaurantImage(
            String restaurantName) {

        double diameter = 72;
        double radius = diameter / 2;

        StackPane imageContainer = new StackPane();

        imageContainer.setPrefSize(diameter, diameter);
        imageContainer.setMinSize(diameter, diameter);
        imageContainer.setMaxSize(diameter, diameter);

        imageContainer.setStyle(
                "-fx-background-color: transparent;"
        );

        String imagePath = getRestaurantImage(restaurantName);

        URL imageUrl = getClass().getResource(imagePath);

        if (imageUrl != null) {

            Image image = new Image(
                    imageUrl.toExternalForm(),
                    300,
                    300,
                    true,
                    true
            );

            if (!image.isError()) {

                ImageView imageView = new ImageView(image);

                double imageWidth = image.getWidth();
                double imageHeight = image.getHeight();

                double squareSize = Math.min(
                        imageWidth, imageHeight
                );

                double x = (imageWidth - squareSize) / 2;
                double y = (imageHeight - squareSize) / 2;

                imageView.setViewport(
                        new Rectangle2D(
                                x,
                                y,
                                squareSize,
                                squareSize
                        )
                );

                imageView.setFitWidth(diameter);
                imageView.setFitHeight(diameter);
                imageView.setPreserveRatio(false);
                imageView.setSmooth(true);

                Circle clip = new Circle(
                        radius,
                        radius,
                        radius
                );

                imageView.setClip(clip);

                Circle border = new Circle(radius - 0.75);

                border.setFill(Color.TRANSPARENT);
                border.setStroke(Color.web(BORDER));
                border.setStrokeWidth(1.5);

                imageContainer.getChildren().addAll(
                        imageView,
                        border
                );

                return imageContainer;
            }
        }

        Circle fallbackCircle = new Circle(radius);

        fallbackCircle.setFill(Color.web(CREAM));

        Label fallbackIcon = new Label("🍽");
        fallbackIcon.setFont(Font.font(26));

        imageContainer.getChildren().addAll(
                fallbackCircle,
                fallbackIcon
        );

        System.out.println(
                "Restaurant image not found: " + imagePath
        );

        return imageContainer;
    }

    // --------------------------------------------------
    // RESTAURANTS MANAGEMENT
    // --------------------------------------------------

    private VBox createRestaurantsManagementSection() {

        VBox page = new VBox(18);

        page.setPadding(new Insets(4));
        page.setFillWidth(true);

        page.setMaxWidth(Double.MAX_VALUE);
        page.setMaxHeight(Double.MAX_VALUE);

        Label title = new Label(
                "Restaurants Management"
        );

        title.setFont(Font.font("Serif", 25));
        title.setTextFill(Color.web(DARK));

        Label subtitle = new Label(
                "View all restaurants and manage their availability."
        );

        subtitle.setFont(Font.font(12));
        subtitle.setTextFill(Color.web(TEXT));

        VBox restaurantsList = new VBox(12);

        restaurantsList.setFillWidth(true);

        for (String restaurantName :
                restaurantStatuses.keySet()) {

            HBox restaurantCard = new HBox(16);

            restaurantCard.setAlignment(Pos.CENTER_LEFT);
            restaurantCard.setPadding(
                    new Insets(14, 17, 14, 17)
            );

            restaurantCard.setMaxWidth(Double.MAX_VALUE);
            restaurantCard.setMinHeight(104);

            restaurantCard.setStyle(
                    "-fx-background-color: " + WHITE + ";" +
                            "-fx-background-radius: 14;" +
                            "-fx-border-color: " + BORDER + ";" +
                            "-fx-border-radius: 14;"
            );

            StackPane restaurantIcon =
                    createCircularRestaurantImage(restaurantName);

            Label nameLabel = new Label(restaurantName);

            nameLabel.setFont(Font.font("Serif", 17));
            nameLabel.setTextFill(Color.web(DARK));

            Label statusLabel = new Label();

            statusLabel.setFont(Font.font(11));

            VBox restaurantInfo = new VBox(
                    7,
                    nameLabel,
                    statusLabel
            );

            Region spacer = new Region();

            HBox.setHgrow(
                    spacer,
                    Priority.ALWAYS
            );

            ToggleButton statusButton = new ToggleButton();

            statusButton.setPrefWidth(110);
            statusButton.setPrefHeight(38);

            statusButton.setSelected(
                    isRestaurantOpen(restaurantName)
            );

            Runnable refreshStatus = () -> {

                boolean open =
                        isRestaurantOpen(restaurantName);

                statusButton.setSelected(open);

                statusButton.setText(
                        open ? "OPEN" : "CLOSED"
                );

                statusButton.setStyle(
                        "-fx-background-color: " +
                                (open ? GREEN : RED) + ";" +
                                "-fx-text-fill: white;" +
                                "-fx-background-radius: 10;" +
                                "-fx-font-size: 12px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-cursor: hand;"
                );

                statusLabel.setText(
                        open
                                ? "● Currently accepting orders"
                                : "● Not accepting new orders"
                );

                statusLabel.setTextFill(
                        Color.web(open ? GREEN : RED)
                );
            };

            refreshStatus.run();

            statusButton.setOnAction(e -> {

                boolean open = statusButton.isSelected();

                setRestaurantOpen(
                        restaurantName,
                        open
                );

                refreshStatus.run();

                showAlert(
                        "Restaurant Status",
                        restaurantName +
                                (open
                                        ? " is now OPEN."
                                        : " is now CLOSED.")
                );
            });

            restaurantCard.getChildren().addAll(
                    restaurantIcon,
                    restaurantInfo,
                    spacer,
                    statusButton
            );

            restaurantsList.getChildren().add(
                    restaurantCard
            );
        }

        page.getChildren().addAll(
                title,
                subtitle,
                restaurantsList
        );

        return page;
    }

    // --------------------------------------------------
    // ORDERS MANAGEMENT
    // --------------------------------------------------

    private VBox createOrdersManagementSection() {

        VBox section = new VBox(12);

        section.setPadding(new Insets(16));
        section.setFillWidth(true);

        section.setMaxWidth(Double.MAX_VALUE);
        section.setMaxHeight(Double.MAX_VALUE);

        section.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 14;"
        );

        Label label = new Label(
                "Live Orders Management"
        );

        label.setFont(Font.font("Serif", 18));
        label.setTextFill(Color.web(DARK));

        ordersTable = new TableView<>();

        ordersTable.setPrefHeight(300);
        ordersTable.setMinHeight(180);
        ordersTable.setMaxHeight(Double.MAX_VALUE);

        ordersTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        VBox.setVgrow(
                ordersTable,
                Priority.ALWAYS
        );

        ordersTable.setStyle(
                "-fx-background-color: " + LIGHT + ";"
        );

        ordersTable.setItems(
                OrderService.allOrders
        );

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

            double total = order.calculateFinalTotal();

            return new javafx.beans.property.SimpleStringProperty(
                    String.format(
                            Locale.US,
                            "$%.2f",
                            total
                    )
            );
        });

        TableColumn<Order, String> typeCol = new TableColumn<>("Order Type");
        typeCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getOrderType()));

        TableColumn<Order, String> scheduleCol = new TableColumn<>("Delivery Date & Time");
        scheduleCol.setCellValueFactory(data -> {
            Order order = data.getValue();
            String delivery = "ASAP";
            if (order instanceof ScheduledOrder) {
                java.time.LocalDateTime scheduled = ((ScheduledOrder) order).getScheduledTime();
                delivery = scheduled == null ? "Not set" : scheduled.format(
                        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            }
            return new SimpleStringProperty(delivery);
        });
        scheduleCol.setMinWidth(165);

        ordersTable.getColumns().addAll(
                idCol,
                typeCol,
                scheduleCol,
                statusCol,
                totalCol
        );

        HBox actions = new HBox(8);

        actions.setAlignment(Pos.CENTER_LEFT);
        actions.setMaxWidth(Double.MAX_VALUE);

        Button acceptBtn = styleButton(
                "Accept & Prepare"
        );

        Button outBtn = styleButton(
                "Out for Delivery"
        );

        Button completeBtn = styleButton(
                "Mark Delivered"
        );

        Button[] actionButtons = {
                acceptBtn,
                outBtn,
                completeBtn
        };

        for (Button button : actionButtons) {

            button.setMaxWidth(Double.MAX_VALUE);

            HBox.setHgrow(
                    button,
                    Priority.ALWAYS
            );
        }

        acceptBtn.setOnAction(e -> {

            Order selected = ordersTable
                    .getSelectionModel()
                    .getSelectedItem();

            if (selected != null) {

                registerOrderObserver(selected);
                selected.setStatus(
                        Order.OrderStatus.PREPARING
                );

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

                if (!assignedDrivers.containsKey(selected.getOrderId())) {
                    showAlert("Driver Required", "Assign an available driver in Driver Management first.");
                    return;
                }
                registerOrderObserver(selected);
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

                registerOrderObserver(selected);
                selected.setStatus(
                        Order.OrderStatus.DELIVERED
                );
                releaseAssignedDriver(selected.getOrderId());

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

    // --------------------------------------------------
    // DRIVER MANAGEMENT
    // --------------------------------------------------

    private static Driver toDomainDriver(ManagedDriver d) {
        Driver driver;
        switch (d.vehicle) {
            case "Bicycle": driver = new BicycleDriver(d.id, d.name, d.phone); break;
            case "Motorcycle": driver = new MotorcycleDriver(d.id, d.name, d.phone); break;
            case "Car": driver = new CarDriver(d.id, d.name, d.phone); break;
            case "Electric Car": driver = new ElectricVehicleDriver(d.id, d.name, d.phone, d.batteryPercentage); break;
            default: throw new IllegalArgumentException("Unknown vehicle type.");
        }
        driver.setAvailable("AVAILABLE".equals(d.status));
        driver.setDistanceKm(d.distanceKm);
        driver.setEtaMinutes(d.etaMinutes);
        return driver;
    }

    private static double readBattery(String vehicle, String value) {
        if (!"Electric Car".equals(vehicle)) return 0.0;
        double battery = Double.parseDouble(value.trim());
        if (!Double.isFinite(battery) || battery < 0 || battery > 100)
            throw new IllegalArgumentException("Battery must be between 0 and 100.");
        return battery;
    }

    private static void releaseAssignedDriver(int orderId) {
        assignedDrivers.remove(orderId);
    }

    private VBox createDriversManagementSection() {
        VBox page = new VBox(13);
        page.setPadding(new Insets(16));
        page.setStyle("-fx-background-color: " + WHITE + ";-fx-background-radius: 14;");
        page.setFillWidth(true);

        Label title = new Label("Driver Management");
        title.setFont(Font.font("Serif", 25));
        title.setTextFill(Color.web(DARK));
        Label subtitle = new Label("Manage drivers, vehicles, availability, assignments and notifications.");
        subtitle.setWrapText(true);
        subtitle.setTextFill(Color.web(TEXT));

        Label summary = new Label();
        summary.setFont(Font.font("Serif", 14));
        summary.setTextFill(Color.web(DARK));

        TableView<ManagedDriver> table = new TableView<>(managedDrivers);
        table.setPrefHeight(225);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No drivers yet. Add a driver below."));
        TableColumn<ManagedDriver, String> id = driverColumn("ID", d -> "" + d.id);
        TableColumn<ManagedDriver, String> name = driverColumn("Name", d -> d.name);
        TableColumn<ManagedDriver, String> phone = driverColumn("Phone", d -> d.phone);
        TableColumn<ManagedDriver, String> vehicle = driverColumn("Vehicle", d -> d.vehicle);
        TableColumn<ManagedDriver, String> status = driverColumn("Status", d -> d.status);
        TableColumn<ManagedDriver, String> distance = driverColumn("Distance (km)", d -> String.format(Locale.US, "%.1f", d.distanceKm));
        TableColumn<ManagedDriver, String> eta = driverColumn("ETA (min)", d -> String.format(Locale.US, "%.1f", d.etaMinutes));
        TableColumn<ManagedDriver, String> batteryCol = driverColumn("Battery %", d -> "Electric Car".equals(d.vehicle) ? String.format(Locale.US, "%.0f", d.batteryPercentage) : "—");
        table.getColumns().addAll(id, name, phone, vehicle, status, distance, eta, batteryCol);

        Runnable refresh = () -> {
            table.refresh();
            long available = managedDrivers.stream().filter(d -> "AVAILABLE".equals(d.status)).count();
            long busy = managedDrivers.stream().filter(d -> "BUSY".equals(d.status)).count();
            summary.setText("Total Drivers: " + managedDrivers.size() + "     Available: " + available + "     Busy: " + busy);
            updateStats();
        };

        Label formTitle = new Label("Driver Details");
        formTitle.setFont(Font.font("Serif", 17));
        TextField nameField = new TextField(); nameField.setPromptText("Driver name");
        TextField phoneField = new TextField(); phoneField.setPromptText("Phone number");
        TextField distanceField = new TextField(); distanceField.setPromptText("Distance to restaurant (km)");
        TextField etaField = new TextField(); etaField.setPromptText("Estimated arrival time (minutes)");
        ComboBox<String> vehicleBox = new ComboBox<>();
        vehicleBox.getItems().addAll("Bicycle", "Motorcycle", "Car", "Electric Car");
        vehicleBox.setPromptText("Vehicle type");
        TextField batteryField = new TextField();
        batteryField.setPromptText("Battery % (Electric Car)");
        batteryField.setDisable(true);
        vehicleBox.valueProperty().addListener((obs, old, value) ->
                batteryField.setDisable(!"Electric Car".equals(value)));
        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("AVAILABLE", "BUSY", "OFFLINE");
        statusBox.setValue("AVAILABLE");
        for (Control c : new Control[]{nameField, phoneField, distanceField, etaField, vehicleBox, statusBox}) {
            c.setPrefHeight(35);
            c.setMaxWidth(Double.MAX_VALUE);
        }
        HBox row1 = new HBox(8, nameField, phoneField, vehicleBox);
        HBox row2 = new HBox(8, distanceField, etaField, statusBox, batteryField);
        for (javafx.scene.Node n : row1.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);
        for (javafx.scene.Node n : row2.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        Runnable clear = () -> {
            table.getSelectionModel().clearSelection();
            nameField.clear(); phoneField.clear(); distanceField.clear(); etaField.clear(); batteryField.clear();
            vehicleBox.getSelectionModel().clearSelection(); statusBox.setValue("AVAILABLE");
        };
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, d) -> {
            if (d != null) {
                nameField.setText(d.name); phoneField.setText(d.phone);
                distanceField.setText("" + d.distanceKm); etaField.setText("" + d.etaMinutes);
                vehicleBox.setValue(d.vehicle); statusBox.setValue(d.status);
                batteryField.setText(String.valueOf(d.batteryPercentage));
            }
        });

        Button add = styleButton("+ Add Driver");
        Button save = styleButton("Save Changes");
        Button delete = styleButton("Delete Driver");
        Button clearBtn = styleButton("Clear");
        add.setOnAction(e -> {
            try {
                String n = nameField.getText().trim(), p = phoneField.getText().trim();
                if (n.isEmpty() || p.isEmpty() || vehicleBox.getValue() == null) throw new IllegalArgumentException("Enter name, phone and vehicle.");
                double km = Double.parseDouble(distanceField.getText().trim());
                double minutes = Double.parseDouble(etaField.getText().trim());
                if (!Double.isFinite(km) || !Double.isFinite(minutes) || km < 0 || minutes < 0) throw new IllegalArgumentException("Distance and ETA must be non-negative.");
                double battery = readBattery(vehicleBox.getValue(), batteryField.getText());
                ManagedDriver added = new ManagedDriver(nextDriverId++, n, p, vehicleBox.getValue(), statusBox.getValue(), km, minutes);
                added.batteryPercentage = battery;
                managedDrivers.add(added);
                clear.run(); refresh.run();
                showAlert("Success", "Driver added successfully.");
            } catch (NumberFormatException ex) { showAlert("Invalid Numbers", "Enter valid numeric distance and ETA."); }
            catch (IllegalArgumentException ex) { showAlert("Missing / Invalid Data", ex.getMessage()); }
        });
        save.setOnAction(e -> {
            ManagedDriver d = table.getSelectionModel().getSelectedItem();
            if (d == null) { showAlert("Select Driver", "Select a driver to update."); return; }
            try {
                String n = nameField.getText().trim(), p = phoneField.getText().trim();
                if (n.isEmpty() || p.isEmpty() || vehicleBox.getValue() == null) throw new IllegalArgumentException("Enter name, phone and vehicle.");
                double km = Double.parseDouble(distanceField.getText().trim());
                double minutes = Double.parseDouble(etaField.getText().trim());
                if (!Double.isFinite(km) || !Double.isFinite(minutes) || km < 0 || minutes < 0) throw new IllegalArgumentException("Distance and ETA must be non-negative.");
                if (assignedDrivers.containsValue(d.id) && !"BUSY".equals(statusBox.getValue())) {
                    showAlert("Assigned Driver", "This driver has an active assignment. Reassign the order first."); return;
                }
                double battery = readBattery(vehicleBox.getValue(), batteryField.getText());
                if (assignedDrivers.containsValue(d.id) && (!d.vehicle.equals(vehicleBox.getValue()) || d.batteryPercentage != battery)) {
                    showAlert("Assigned Driver", "Release the assignment before changing vehicle or battery."); return;
                }
                d.batteryPercentage = battery;
                d.name = n; d.phone = p; d.vehicle = vehicleBox.getValue();
                d.distanceKm = km; d.etaMinutes = minutes; d.status = statusBox.getValue();
                logDriverNotification("Driver " + d.name + " status is " + d.status + ".");
                clear.run(); refresh.run(); showAlert("Saved", "Driver details updated.");
            } catch (NumberFormatException ex) { showAlert("Invalid Numbers", "Enter valid numeric distance and ETA."); }
            catch (IllegalArgumentException ex) { showAlert("Missing / Invalid Data", ex.getMessage()); }
        });
        delete.setOnAction(e -> {
            ManagedDriver d = table.getSelectionModel().getSelectedItem();
            if (d == null) { showAlert("Select Driver", "Select a driver to delete."); return; }
            if (assignedDrivers.containsValue(d.id)) { showAlert("Assigned Driver", "Reassign the driver's order before deleting."); return; }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Delete " + d.name + "?", ButtonType.YES, ButtonType.NO);
            confirm.setTitle("Delete Driver");
            StyledAlert.style(confirm);
            if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                managedDrivers.remove(d); clear.run(); refresh.run();
            }
        });
        clearBtn.setOnAction(e -> clear.run());
        HBox editActions = new HBox(8, add, save, delete, clearBtn);
        for (javafx.scene.Node n : editActions.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);
        for (Button b : new Button[]{add, save, delete, clearBtn}) b.setMaxWidth(Double.MAX_VALUE);

        Label assignmentTitle = new Label("Assign Driver to Order");
        assignmentTitle.setFont(Font.font("Serif", 17));
        ComboBox<Order> orderBox = new ComboBox<>();
        orderBox.setPromptText("Select active order");
        orderBox.setMaxWidth(Double.MAX_VALUE);
        orderBox.setItems(new FilteredList<>(OrderService.allOrders,
                o -> o.getStatus() != Order.OrderStatus.DELIVERED && o.getStatus() != Order.OrderStatus.CANCELLED));
        orderBox.setCellFactory(v -> new ListCell<Order>() {
            @Override protected void updateItem(Order o, boolean empty) {
                super.updateItem(o, empty);
                setText(empty || o == null ? null : "Order #" + o.getOrderId() + " — " + o.getStatus());
            }
        });
        orderBox.setButtonCell(new ListCell<Order>() {
            @Override protected void updateItem(Order o, boolean empty) {
                super.updateItem(o, empty);
                setText(empty || o == null ? null : "Order #" + o.getOrderId());
            }
        });
        ComboBox<String> strategyBox = new ComboBox<>();
        strategyBox.getItems().addAll("Nearest Driver", "Fastest Driver", "Manual Selection");
        strategyBox.setValue("Nearest Driver");
        ComboBox<String> vehicleFilter = new ComboBox<>();
        vehicleFilter.getItems().addAll("All Vehicles", "Bicycle", "Motorcycle", "Car", "Electric Car");
        vehicleFilter.setValue("All Vehicles");
        ComboBox<ManagedDriver> driverBox = new ComboBox<>();
        driverBox.setPromptText("Select available driver");
        driverBox.setMaxWidth(Double.MAX_VALUE);
        driverBox.setCellFactory(v -> new ListCell<ManagedDriver>() {
            @Override protected void updateItem(ManagedDriver d, boolean empty) {
                super.updateItem(d, empty);
                setText(empty || d == null ? null : d.name + " (" + d.vehicle + ")");
            }
        });
        driverBox.setButtonCell(new ListCell<ManagedDriver>() {
            @Override protected void updateItem(ManagedDriver d, boolean empty) {
                super.updateItem(d, empty);
                setText(empty || d == null ? null : d.name + " (" + d.vehicle + ")");
            }
        });
        Runnable updateCandidates = () -> {
            ManagedDriver old = driverBox.getValue();
            driverBox.getItems().clear();
            for (ManagedDriver d : managedDrivers) {
                if ("AVAILABLE".equals(d.status) && ("All Vehicles".equals(vehicleFilter.getValue()) || d.vehicle.equals(vehicleFilter.getValue()))) {
                    driverBox.getItems().add(d);
                }
            }
            if (driverBox.getItems().contains(old)) driverBox.setValue(old);
            else driverBox.getSelectionModel().clearSelection();
        };
        vehicleFilter.setOnAction(e -> updateCandidates.run());
        updateCandidates.run();
        Button recommend = styleButton("Find Best Driver");
        recommend.setOnAction(e -> {
            if (orderBox.getValue() == null) { showAlert("Selection Required", "Select an order first."); return; }
            if ("Manual Selection".equals(strategyBox.getValue())) { showAlert("Manual Selection", "Choose a driver from the list."); return; }
            updateCandidates.run();
            List<Driver> candidates = new ArrayList<>();
            Map<Driver, ManagedDriver> originals = new LinkedHashMap<>();
            for (ManagedDriver d : driverBox.getItems()) {
                Driver candidate = toDomainDriver(d);
                candidates.add(candidate);
                originals.put(candidate, d);
            }
            DriverSelectionStrategy strategy = "Fastest Driver".equals(strategyBox.getValue())
                    ? new FastestDriverStrategy() : new NearestDriverStrategy();

            DeliveryService deliveryService =
                    new DeliveryService(new NotificationService(), strategy);

            Driver selected =
                    deliveryService.selectDriver(orderBox.getValue(), candidates);
            ManagedDriver best = originals.get(selected);
            if (best == null) { showAlert("No Available Drivers", "No eligible drivers match the order and vehicle filter."); return; }
            driverBox.setValue(best);

            showAlert(
                    "Recommended Driver",
                    best.name + " - " + best.vehicle
                            + "\nDistance: " + best.distanceKm + " km"
                            + "\nETA: " + best.etaMinutes + " minutes"
                            + "\n(Using entered estimates, not live GPS.)"
            );

        });
        Button assign = styleButton("Assign Selected Driver");
        assign.setOnAction(e -> {
            Order o = orderBox.getValue(); ManagedDriver d = driverBox.getValue();
            if (o == null || d == null) { showAlert("Selection Required", "Select an active order and an available driver."); return; }
            if (o.getStatus() == Order.OrderStatus.DELIVERED || o.getStatus() == Order.OrderStatus.CANCELLED) { showAlert("Invalid Order", "Order is no longer active."); return; }
            if (!"AVAILABLE".equals(d.status)) { showAlert("Driver Busy", "Select an available driver."); return; }
            DeliveryService service = new DeliveryService(new NotificationService());
            Driver candidate = toDomainDriver(d);
            if (!service.canAssignDriver(o, candidate)) {
                showAlert("Ineligible Driver", "This vehicle cannot deliver the selected order. Check distance and battery."); return;
            }
            if (!service.assignDriverToOrder(o, java.util.Collections.singletonList(candidate))) {
                showAlert("Assignment Failed", "The driver could not be assigned."); return;
            }
            releaseAssignedDriver(o.getOrderId());
            d.status = "BUSY";
            assignedDrivers.put(o.getOrderId(), d.id);
            updateCandidates.run(); refresh.run();
            showAlert("Assigned", d.name + " assigned to order #" + o.getOrderId() + " and marked BUSY.");
        });
        Button unassign = styleButton("Unassign / Release Driver");
        unassign.setOnAction(e -> {
            Order o = orderBox.getValue();
            if (o == null || !assignedDrivers.containsKey(o.getOrderId())) { showAlert("No Assignment", "Select an order with an assigned driver."); return; }
            releaseAssignedDriver(o.getOrderId()); updateCandidates.run(); refresh.run();
            showAlert("Released", "Driver released from order #" + o.getOrderId() + ".");
        });
        HBox assignmentRow = new HBox(8, orderBox, strategyBox, vehicleFilter);
        HBox assignmentButtons = new HBox(8, driverBox, recommend, assign, unassign);
        for (javafx.scene.Node n : assignmentRow.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);
        HBox.setHgrow(driverBox, Priority.ALWAYS);

        Label assignmentInfo = new Label("Nearest / fastest uses the distance and ETA entered above. It is not live GPS.");
        assignmentInfo.setWrapText(true);
        assignmentInfo.setTextFill(Color.web(TEXT));

        Label notificationsTitle = new Label("Order & Driver Notifications (In-App Log)");
        notificationsTitle.setFont(Font.font("Serif", 17));
        ListView<String> notifications = new ListView<>(driverNotifications);
        notifications.setPrefHeight(140);
        notifications.setPlaceholder(new Label("Notifications will appear here after status changes."));
        Button notify = styleButton("Send Manual Notification");
        TextField messageField = new TextField(); messageField.setPromptText("Notification message");
        notify.setOnAction(e -> {
            String msg = messageField.getText().trim();
            if (msg.isEmpty()) { showAlert("Message Required", "Enter a notification message."); return; }
            logDriverNotification("Manager: " + msg); messageField.clear();
        });
        HBox notificationRow = new HBox(8, messageField, notify);
        HBox.setHgrow(messageField, Priority.ALWAYS);
        refresh.run();
        page.getChildren().addAll(title, subtitle, summary, table, new Separator(), formTitle,
                row1, row2, editActions, new Separator(), assignmentTitle,
                assignmentRow, assignmentButtons, assignmentInfo, new Separator(),
                notificationsTitle, notificationRow, notifications);
        return page;
    }

    private TableColumn<ManagedDriver, String> driverColumn(
            String title, java.util.function.Function<ManagedDriver, String> value) {
        TableColumn<ManagedDriver, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new SimpleStringProperty(value.apply(data.getValue())));
        return column;
    }

    // --------------------------------------------------
    // MENU MANAGEMENT - ADD / EDIT / DELETE
    // --------------------------------------------------

    private VBox createMenuManagementSection() {

        VBox section = new VBox(12);

        section.setPadding(new Insets(16));
        section.setFillWidth(true);

        section.setMaxWidth(Double.MAX_VALUE);
        section.setMaxHeight(Double.MAX_VALUE);

        section.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 14;"
        );

        Label label = new Label("Menu Management");

        label.setFont(Font.font("Serif", 18));
        label.setTextFill(Color.web(DARK));

        Label subtitle = new Label(
                "Select a restaurant to manage its dishes."
        );

        subtitle.setFont(Font.font(11));
        subtitle.setTextFill(Color.web(TEXT));
        subtitle.setWrapText(true);

        // Restaurant selection
        ComboBox<String> restaurantComboBox =
                new ComboBox<>();

        restaurantComboBox.getItems().addAll(
                restaurantStatuses.keySet()
        );

        restaurantComboBox.setPromptText(
                "Select Restaurant"
        );

        restaurantComboBox.setPrefHeight(38);
        restaurantComboBox.setMaxWidth(Double.MAX_VALUE);

        // Existing dish inputs
        TextField nameField = new TextField();

        nameField.setPromptText(
                "Dish Name (e.g. Pizza)"
        );

        nameField.setPrefHeight(38);
        nameField.setMaxWidth(Double.MAX_VALUE);

        TextField priceField = new TextField();

        priceField.setPromptText("Price ($)");

        priceField.setPrefHeight(38);
        priceField.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> categoryComboBox =
                new ComboBox<>();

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

        categoryComboBox.setPromptText(
                "Select Meal Category"
        );

        categoryComboBox.setPrefHeight(38);
        categoryComboBox.setMaxWidth(Double.MAX_VALUE);

        String inputStyle =
                "-fx-background-color: #fffdf9;" +
                        "-fx-background-radius: 9;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 9;" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 7 10;";

        restaurantComboBox.setStyle(inputStyle);
        nameField.setStyle(inputStyle);
        priceField.setStyle(inputStyle);
        categoryComboBox.setStyle(inputStyle);

        // Action buttons
        Button addMealBtn = styleButton("+ Add Item");
        Button updateMealBtn = styleButton("Save Changes");
        Button deleteMealBtn = styleButton("Delete");
        Button clearBtn = styleButton("Clear");

        addMealBtn.setPrefHeight(40);
        addMealBtn.setMaxWidth(Double.MAX_VALUE);

        updateMealBtn.setPrefHeight(38);
        deleteMealBtn.setPrefHeight(38);
        clearBtn.setPrefHeight(38);

        updateMealBtn.setDisable(true);
        deleteMealBtn.setDisable(true);

        updateMealBtn.setStyle(
                "-fx-background-color: " + GREEN + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 9;" +
                        "-fx-cursor: hand;"
        );

        deleteMealBtn.setStyle(
                "-fx-background-color: " + RED + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 9;" +
                        "-fx-cursor: hand;"
        );

        HBox editButtons = new HBox(
                7,
                updateMealBtn,
                deleteMealBtn,
                clearBtn
        );

        editButtons.setAlignment(Pos.CENTER);
        editButtons.setMaxWidth(Double.MAX_VALUE);

        for (Button button : new Button[]{
                updateMealBtn, deleteMealBtn, clearBtn
        }) {
            button.setMinWidth(0);
            button.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(button, Priority.ALWAYS);
        }

        Label mealsTitle = new Label(
                "Restaurant Dishes"
        );

        mealsTitle.setFont(Font.font("Serif", 16));
        mealsTitle.setTextFill(Color.web(DARK));

        Label instruction = new Label(
                "Select a dish below to edit or delete it."
        );

        instruction.setFont(Font.font(11));
        instruction.setTextFill(Color.web(TEXT));
        instruction.setWrapText(true);

        // Table with dishes for the selected restaurant
        TableView<MealItem> mealsTable = new TableView<>();

        mealsTable.setPrefHeight(205);
        mealsTable.setMinHeight(145);

        mealsTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        mealsTable.setPlaceholder(
                new Label("No dishes for this restaurant yet.")
        );

        TableColumn<MealItem, String> nameColumn =
                new TableColumn<>("Dish Name");

        nameColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getName()
                )
        );

        TableColumn<MealItem, String> priceColumn =
                new TableColumn<>("Price");

        priceColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        String.format(
                                Locale.US,
                                "$%.2f",
                                data.getValue().getPrice()
                        )
                )
        );

        TableColumn<MealItem, String> categoryColumn =
                new TableColumn<>("Category");

        categoryColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getCategory()
                )
        );

        mealsTable.getColumns().addAll(
                nameColumn,
                priceColumn,
                categoryColumn
        );

        // Filter the shared menu list by restaurant.
        FilteredList<MealItem> filteredMeals =
                new FilteredList<>(
                        customMenuItems,
                        meal -> false
                );

        mealsTable.setItems(filteredMeals);

        Runnable refreshMeals = () -> {

            String selectedRestaurant =
                    restaurantComboBox.getValue();

            filteredMeals.setPredicate(meal ->
                    selectedRestaurant != null &&
                            selectedRestaurant.equals(
                                    meal.getRestaurantName()
                            )
            );

            mealsTable.refresh();
        };

        // Reset form without changing restaurant selection.
        Runnable clearForm = () -> {

            nameField.clear();
            priceField.clear();

            categoryComboBox.getSelectionModel()
                    .clearSelection();

            mealsTable.getSelectionModel()
                    .clearSelection();

            addMealBtn.setDisable(false);
            updateMealBtn.setDisable(true);
            deleteMealBtn.setDisable(true);
        };

        restaurantComboBox.setOnAction(e -> {

            clearForm.run();
            refreshMeals.run();
        });

        // Load selected dish into the form.
        mealsTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldMeal, selectedMeal) -> {

                    if (selectedMeal != null) {

                        nameField.setText(
                                selectedMeal.getName()
                        );

                        priceField.setText(
                                String.format(
                                        Locale.US,
                                        "%.2f",
                                        selectedMeal.getPrice()
                                )
                        );

                        categoryComboBox.setValue(
                                selectedMeal.getCategory()
                        );

                        addMealBtn.setDisable(true);
                        updateMealBtn.setDisable(false);
                        deleteMealBtn.setDisable(false);
                    }
                });

        // ADD MEAL
        addMealBtn.setOnAction(e -> {

            String restaurant =
                    restaurantComboBox.getValue();

            if (restaurant == null) {

                showAlert(
                        "Restaurant Required",
                        "Please select a restaurant first."
                );

                return;
            }

            String name = nameField.getText().trim();
            String priceStr = priceField.getText().trim();

            String category =
                    categoryComboBox.getValue();

            if (name.isEmpty() ||
                    priceStr.isEmpty() ||
                    category == null) {

                showAlert(
                        "Missing Information",
                        "Please enter dish name, price, and category."
                );

                return;
            }

            double price;

            try {
                price = Double.parseDouble(priceStr);
            } catch (NumberFormatException ex) {

                showAlert(
                        "Invalid Price",
                        "Please enter a valid numeric price."
                );

                return;
            }

            if (!Double.isFinite(price) || price <= 0) {

                showAlert(
                        "Invalid Price",
                        "Price must be greater than zero."
                );

                return;
            }

            for (MealItem meal : customMenuItems) {

                if (restaurant.equals(meal.getRestaurantName()) &&
                        name.equalsIgnoreCase(meal.getName())) {

                    showAlert(
                            "Duplicate Dish",
                            "This dish already exists in " +
                                    restaurant + ". You can edit it instead."
                    );

                    return;
                }
            }

            customMenuItems.add(
                    new MealItem(
                            name,
                            price,
                            category,
                            restaurant
                    )
            );

            refreshMeals.run();
            clearForm.run();

            showAlert(
                    "Success",
                    "'" + name + "' added to " +
                            restaurant + " successfully!"
            );
        });

        // UPDATE MEAL
        updateMealBtn.setOnAction(e -> {

            MealItem selectedMeal = mealsTable
                    .getSelectionModel()
                    .getSelectedItem();

            if (selectedMeal == null) {

                showAlert(
                        "Selection Required",
                        "Please select a dish to edit."
                );

                return;
            }

            String name = nameField.getText().trim();
            String priceStr = priceField.getText().trim();

            String category =
                    categoryComboBox.getValue();

            if (name.isEmpty() ||
                    priceStr.isEmpty() ||
                    category == null) {

                showAlert(
                        "Missing Information",
                        "Please fill in all dish details."
                );

                return;
            }

            double price;

            try {
                price = Double.parseDouble(priceStr);
            } catch (NumberFormatException ex) {

                showAlert(
                        "Invalid Price",
                        "Please enter a valid numeric price."
                );

                return;
            }

            if (!Double.isFinite(price) || price <= 0) {

                showAlert(
                        "Invalid Price",
                        "Price must be greater than zero."
                );

                return;
            }

            String restaurant =
                    restaurantComboBox.getValue();

            for (MealItem meal : customMenuItems) {

                if (meal != selectedMeal &&
                        restaurant.equals(meal.getRestaurantName()) &&
                        name.equalsIgnoreCase(meal.getName())) {

                    showAlert(
                            "Duplicate Dish",
                            "Another dish with this name already exists."
                    );

                    return;
                }
            }

            // Update the same object to preserve references.
            selectedMeal.setName(name);
            selectedMeal.setPrice(price);
            selectedMeal.setCategory(category);

            // Notify ObservableList listeners about changed values.
            int index = customMenuItems.indexOf(selectedMeal);

            if (index >= 0) {
                customMenuItems.set(index, selectedMeal);
            }

            refreshMeals.run();
            clearForm.run();

            showAlert(
                    "Updated",
                    "Dish updated successfully!"
            );
        });

        // DELETE MEAL
        deleteMealBtn.setOnAction(e -> {

            MealItem selectedMeal = mealsTable
                    .getSelectionModel()
                    .getSelectedItem();

            if (selectedMeal == null) {

                showAlert(
                        "Selection Required",
                        "Please select a dish to delete."
                );

                return;
            }

            Alert confirmation = new Alert(
                    Alert.AlertType.CONFIRMATION
            );

            confirmation.setTitle("Delete Dish");
            confirmation.setHeaderText(
                    "Delete " + selectedMeal.getName() + "?"
            );

            confirmation.setContentText(
                    "This dish will be removed from the menu."
            );

            StyledAlert.style(confirmation);
            java.util.Optional<ButtonType> result =
                    confirmation.showAndWait();

            if (result.isPresent() &&
                    result.get() == ButtonType.OK) {

                customMenuItems.remove(selectedMeal);

                refreshMeals.run();
                clearForm.run();

                showAlert(
                        "Deleted",
                        "Dish deleted successfully."
                );
            }
        });

        clearBtn.setOnAction(e -> clearForm.run());

        // Select first restaurant automatically.
        if (!restaurantComboBox.getItems().isEmpty()) {
            restaurantComboBox.getSelectionModel()
                    .selectFirst();

            refreshMeals.run();
        }

        section.getChildren().addAll(
                label,
                subtitle,
                restaurantComboBox,
                nameField,
                priceField,
                categoryComboBox,
                addMealBtn,
                editButtons,
                new Separator(),
                mealsTitle,
                instruction,
                mealsTable
        );

        return section;
    }

    // --------------------------------------------------
    // STATISTICS
    // --------------------------------------------------

    private void updateStats() {
        refreshHomeAnalytics();
        int activeCount = 0;
        double totalRevenue = 0.0;

        for (Order order : OrderService.allOrders) {

            totalRevenue += order.calculateFinalTotal();

            if (order.getStatus() !=
                    Order.OrderStatus.DELIVERED &&
                    order.getStatus() !=
                            Order.OrderStatus.CANCELLED) {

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
                            Locale.US,
                            "$%.2f",
                            totalRevenue
                    )
            );
        }

        if (availableDriversLabel != null) {

            int count =
                    managedDrivers.isEmpty()
                            ? AuthService.getAvailableDriversCount()
                            : (int) managedDrivers.stream().filter(d -> "AVAILABLE".equals(d.status)).count();

            availableDriversLabel.setText(
                    count +
                            (count == 1 ? " Driver" : " Drivers")
            );
        }
    }

    // --------------------------------------------------
    // BUTTONS AND ALERTS
    // --------------------------------------------------

    private Button styleButton(String text) {

        Button btn = new Button(text);

        btn.setStyle(
                "-fx-background-color: " + DARK + ";" +
                        "-fx-text-fill: " + WHITE + ";" +
                        "-fx-font-size: 11px;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 10 12;"
        );

        return btn;
    }

    private void showAlert(String title, String message) {
        StyledAlert.show(title, message);
    }


    public static boolean changeDriverAvailability(
            String username, String newStatus) {

        if (username == null || newStatus == null) {
            return false;
        }

        if (!newStatus.equals("AVAILABLE")
                && !newStatus.equals("BUSY")
                && !newStatus.equals("OFFLINE")) {
            return false;
        }

        for (ManagedDriver driver : managedDrivers) {

            if (driver.getName().equalsIgnoreCase(username.trim())) {

                // A driver with an active delivery must remain BUSY.
                if (assignedDrivers.containsValue(driver.getId())
                        && !newStatus.equals("BUSY")) {
                    return false;
                }

                driver.status = newStatus;

                logDriverNotification(
                        "Driver " + driver.getName()
                                + " changed status to " + newStatus
                );

                return true;
            }
        }

        return false;
    }

    public static boolean completeDriverDelivery(
            String username, int orderId) {

        if (username == null) {
            return false;
        }

        ManagedDriver driver = null;

        for (ManagedDriver d : managedDrivers) {
            if (d.getName().equalsIgnoreCase(username.trim())) {
                driver = d;
                break;
            }
        }

        if (driver == null) {
            return false;
        }

        Integer assignedId = assignedDrivers.get(orderId);

        if (assignedId == null || assignedId != driver.getId()) {
            return false;
        }

        for (Order order : OrderService.allOrders) {

            if (order.getOrderId() == orderId) {

                if (order.getStatus() == Order.OrderStatus.DELIVERED
                        || order.getStatus() == Order.OrderStatus.CANCELLED) {
                    return false;
                }

                registerOrderObserver(order);
                order.setStatus(Order.OrderStatus.DELIVERED);

                releaseAssignedDriver(orderId);


                return true;
            }
        }

        return false;
    }


}
