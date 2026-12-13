package pk1.PresentationLayer;

import javafx.animation.KeyFrame;
import javafx.collections.ListChangeListener;
import javafx.application.Platform;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;
import pk1.DomainLayer.Order;
import pk1.DomainLayer.OrderObserver;
import pk1.ServiceLayer.OrderService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.Collections;
import java.util.IdentityHashMap;

public class DeliveryDriverDashboard {

    // ================= COLORS & THEME =================
    private static final String DARK = "#3b302a";
    private static final String CREAM = "#f2e5d7";
    private static final String LIGHT = "#fff8f0";
    private static final String BORDER = "#d6c2ae";
    private static final String TEXT = "#30231b";
    private static final String MUTED = "#806e60";

    // الألوان المعتمدة للحالات
    private static final String COLOR_GREEN = "#438b58";
    private static final String COLOR_RED = "#b64b47";
    private static final String COLOR_ORANGE = "#d97706";
    private static final String GOLD = "#bd8950";

    // ================= DRIVER STATE =================
    private String driverName;
    private ManagerDashboard.ManagedDriver currentDriver;

    private Stage mainStage;
    private BorderPane rootLayout;
    private Timeline refreshTimeline;

    private Label statusLabel;
    private Label ordersCountLabel;
    private Label completedCountLabel;
    private Label vehicleDisplayLabel;
    private Label notificationCountLabel;

    private VBox ordersContainer;
    private VBox notificationsContainer;
    private String currentPage = "Dashboard";

    private final Set<Integer> completedOrderIds = new HashSet<>();
    private final Set<Integer> notifiedOrderIds = new HashSet<>();
    private final List<String> personalNotifications = new ArrayList<>();
    private final List<Button> navButtons = new ArrayList<>();
    private final List<Button> vehicleButtonsList = new ArrayList<>();

    // ================= ORDER OBSERVER =================
    private final Set<Order> observedOrders =
            Collections.newSetFromMap(new IdentityHashMap<>());
    private final OrderObserver driverOrderObserver = this::onOrderChanged;
    private final ListChangeListener<Order> orderListListener = change -> {
        syncOrderObservers();
        checkForNewAssignments();
    };
    private boolean observingOrders;

    private void startOrderObservers() {
        if (observingOrders) return;
        observingOrders = true;
        OrderService.allOrders.addListener(orderListListener);
        syncOrderObservers();
        checkForNewAssignments();
    }

    private void syncOrderObservers() {
        for (Order order : new ArrayList<>(observedOrders)) {
            if (!OrderService.allOrders.contains(order)) {
                order.removeObserver(driverOrderObserver);
                observedOrders.remove(order);
            }
        }
        for (Order order : OrderService.allOrders) {
            if (order != null && observedOrders.add(order)) {
                order.addObserver(driverOrderObserver);
            }
        }
    }

    private void stopOrderObservers() {
        if (!observingOrders) return;
        observingOrders = false;
        OrderService.allOrders.removeListener(orderListListener);
        for (Order order : observedOrders) {
            order.removeObserver(driverOrderObserver);
        }
        observedOrders.clear();
    }

    private void onOrderChanged(Order order) {
        if (!observingOrders || order == null) return;
        if (!Platform.isFxApplicationThread()) {
            Platform.runLater(() -> onOrderChanged(order));
            return;
        }
        if (currentDriver == null) return;
        Integer assignedId = ManagerDashboard.getAssignedDriverId(order.getOrderId());
        if (assignedId == null || assignedId != currentDriver.getId()) return;
        if (order.getStatus() == Order.OrderStatus.DELIVERED) {
            recordCompletedDelivery(order.getOrderId());
        } else if (order.getStatus() != Order.OrderStatus.CANCELLED) {
            recordAssignment(order.getOrderId());
        }
        // Defer UI refresh until the manager finishes updating the assignment.
        Platform.runLater(() -> {
            if (observingOrders) refreshDashboard();
        });
    }

    private void recordAssignment(int orderId) {
        if (notifiedOrderIds.add(orderId)) {
            personalNotifications.add(0, "New delivery assigned: Order #" + orderId);
        }
    }

    private void recordCompletedDelivery(int orderId) {
        if (completedOrderIds.add(orderId)) {
            personalNotifications.add(0, "Order #" + orderId + " successfully delivered!");
        }
    }

    // ================= CONSTRUCTOR =================
    public DeliveryDriverDashboard() {
        driverName = LoginFrame.currentUsername;
        if (driverName == null || driverName.trim().isEmpty()) {
            driverName = "Driver";
        } else {
            driverName = driverName.trim();
        }
        findLoggedInDriver();
    }

    // ================= DRIVER IDENTITY SYNC =================
    private void findLoggedInDriver() {
        currentDriver = null;
        if (driverName.isEmpty()) {
            return;
        }

        for (ManagerDashboard.ManagedDriver driver : ManagerDashboard.getManagedDrivers()) {
            if (driver.getName().equalsIgnoreCase(driverName)) {
                currentDriver = driver;
                driverName = driver.getName();
                break;
            }
        }

        if (currentDriver == null) {
            int newId = 100 + ManagerDashboard.getManagedDrivers().size() + 1;
            currentDriver = new ManagerDashboard.ManagedDriver(
                    newId,
                    driverName,
                    "0590000000",
                    "Car",
                    "AVAILABLE",
                    0.0,
                    0.0
            );
            ManagerDashboard.getManagedDrivers().add(currentDriver);
        }
    }

    private boolean isRegistered() {
        findLoggedInDriver();
        return currentDriver != null;
    }

    // ================= MAIN WINDOW =================
    public void showDashboard(Stage stage) {
        mainStage = stage;

        if (!isRegistered()) {
            showNotRegisteredScreen();
            return;
        }

        rootLayout = new BorderPane();
        rootLayout.setStyle("-fx-background-color: " + CREAM + ";");
        rootLayout.setLeft(createSidebar());

        Scene scene = new Scene(rootLayout, 1220, 780);

        stage.setTitle("Midnight Roast - Delivery Driver Dashboard");
        stage.setMinWidth(950);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();

        startOrderObservers();
        showDashboardHome();
        startAutomaticRefresh();
    }

    // ================= NOT REGISTERED SCREEN =================
    private void showNotRegisteredScreen() {
        VBox container = new VBox(20);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(40));
        container.setStyle("-fx-background-color: " + CREAM + ";");

        Label icon = new Label("!");
        icon.setFont(Font.font("Georgia", 60));
        icon.setTextFill(Color.web(COLOR_RED));

        Label title = new Label("Driver Not Registered");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 28));
        title.setTextFill(Color.web(DARK));

        Label message = new Label(
                "Your account is not registered in Driver Management.\n"
                        + "Username: " + driverName + "\n\n"
                        + "Please ensure your account is synchronized with the manager."
        );
        message.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        message.setFont(Font.font("Georgia", 14));
        message.setTextFill(Color.web(TEXT));

        Button retry = createButton("Check Registration Again", DARK);
        retry.setOnAction(e -> {
            if (isRegistered()) {
                showDashboard(mainStage);
            } else {
                showMessage("Not Registered", "Still waiting for manager synchronization.");
            }
        });

        container.getChildren().addAll(icon, title, message, retry);
        Scene scene = new Scene(container, 900, 650);
        mainStage.setScene(scene);
        mainStage.setTitle("Driver Registration Required");
        mainStage.show();
    }

    // ================= SIDEBAR NAVIGATION =================
    private VBox createSidebar() {
        VBox sidebar = new VBox(12);
        sidebar.setPrefWidth(240);
        sidebar.setPadding(new Insets(30, 15, 20, 15));
        sidebar.setStyle("-fx-background-color: " + DARK + ";");

        Label logo = new Label("MIDNIGHT ROAST");
        logo.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        logo.setTextFill(Color.web(LIGHT));

        Label subtitle = new Label("SMART FOOD DELIVERY");
        subtitle.setTextFill(Color.web(CREAM));
        subtitle.setFont(Font.font(10));

        Label slogan = new Label("Good Food. Closer to You.");
        slogan.setStyle("-fx-font-family: 'Serif'; -fx-font-size: 11px; -fx-text-fill: #c5bba8;");

        Separator separator = new Separator();
        separator.setStyle("-fx-background: " + MUTED + ";");

        navButtons.clear();
        Button dashboardBtn = createNavButton("⌂  Dashboard");
        Button deliveriesBtn = createNavButton("📦  My Deliveries");
        Button statusBtn = createNavButton("✓  Update Status");
        Button notificationsBtn = createNavButton("🔔  Notifications"); // زر الإشعارات في القائمة الجانبية
        Button profileBtn = createNavButton("👤  Profile");
        Button settingsBtn = createNavButton("⚙  Settings");

        dashboardBtn.setOnAction(e -> { setActiveNavButton(dashboardBtn); showDashboardHome(); });
        deliveriesBtn.setOnAction(e -> { setActiveNavButton(deliveriesBtn); showDeliveriesView(); });
        statusBtn.setOnAction(e -> { setActiveNavButton(statusBtn); showStatusView(); });
        notificationsBtn.setOnAction(e -> { setActiveNavButton(notificationsBtn); showNotificationsView(); });
        profileBtn.setOnAction(e -> { setActiveNavButton(profileBtn); showProfileView(); });
        settingsBtn.setOnAction(e -> { setActiveNavButton(settingsBtn); showSettingsView(); });

        setActiveNavButton(dashboardBtn);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = createNavButton("↪  Log Out");
        logoutBtn.setStyle(
                "-fx-background-color: transparent;"
                        + "-fx-text-fill: #e06c57;"
                        + "-fx-font-size: 13px;"
                        + "-fx-background-radius: 10;"
                        + "-fx-cursor: hand;"
                        + "-fx-padding: 0 12;"
        );

        logoutBtn.setOnAction(e -> {
            if (refreshTimeline != null) {
                refreshTimeline.stop();
            }
            stopOrderObservers();
            mainStage.close();

            Stage loginStage = new Stage();
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.start(loginStage);
        });

        sidebar.getChildren().addAll(
                logo, subtitle, slogan, separator,
                dashboardBtn, deliveriesBtn, statusBtn, notificationsBtn, profileBtn, settingsBtn,
                spacer, logoutBtn
        );

        return sidebar;
    }

    private Button createNavButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(45);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setStyle(
                "-fx-background-color: transparent;"
                        + "-fx-text-fill: " + LIGHT + ";"
                        + "-fx-font-size: 13px;"
                        + "-fx-background-radius: 10;"
                        + "-fx-cursor: hand;"
                        + "-fx-padding: 0 12;"
        );
        navButtons.add(button);
        return button;
    }

    private void setActiveNavButton(Button activeBtn) {
        for (Button btn : navButtons) {
            if (btn == activeBtn) {
                btn.setStyle(
                        "-fx-background-color: #71594b;"
                                + "-fx-text-fill: " + LIGHT + ";"
                                + "-fx-font-size: 13px;"
                                + "-fx-background-radius: 10;"
                                + "-fx-cursor: hand;"
                                + "-fx-padding: 0 12;"
                );
            } else {
                btn.setStyle(
                        "-fx-background-color: transparent;"
                                + "-fx-text-fill: " + LIGHT + ";"
                                + "-fx-font-size: 13px;"
                                + "-fx-background-radius: 10;"
                                + "-fx-cursor: hand;"
                                + "-fx-padding: 0 12;"
                );
            }
        }
    }

    // ================= DASHBOARD HOME VIEW =================
    private void showDashboardHome() {
        currentPage = "Dashboard";
        VBox content = createPage();

        VBox welcomeCard = createCard();
        Label title = new Label("Welcome Back, " + driverName + "!");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 26));
        title.setTextFill(Color.web(DARK));

        Label subtitle = new Label("Deliver great food, make customers happy.");
        subtitle.setTextFill(Color.web(MUTED));

        statusLabel = new Label();
        updateStatusLabelStyle();
        statusLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 13));

        welcomeCard.getChildren().addAll(title, subtitle, statusLabel);

        HBox stats = createStatisticsCards();

        HBox middleRow = new HBox(15);
        VBox vehicleSection = createVehicleSection();
        VBox feeCalculator = createFeeCalculatorSection();
        VBox peakHoursSection = createPeakHoursSection();

        middleRow.getChildren().addAll(vehicleSection, feeCalculator, peakHoursSection);
        for (javafx.scene.Node node : middleRow.getChildren()) {
            HBox.setHgrow(node, Priority.ALWAYS);
        }

        VBox ordersCard = createOrdersCard();

        content.getChildren().addAll(welcomeCard, stats, middleRow, ordersCard);
        setPage(content);
        refreshDashboard();
    }

    private void updateStatusLabelStyle() {
        if (currentDriver == null || statusLabel == null) return;
        String status = currentDriver.getStatus();
        String colorHex = COLOR_GREEN;
        if ("OFFLINE".equalsIgnoreCase(status)) {
            colorHex = COLOR_RED;
        } else if ("BUSY".equalsIgnoreCase(status)) {
            colorHex = COLOR_ORANGE;
        }
        statusLabel.setText("Status: " + status);
        statusLabel.setTextFill(Color.web(colorHex));
    }

    private HBox createStatisticsCards() {
        int activeOrdersSize = getMyOrders().size();
        ordersCountLabel = new Label(String.valueOf(activeOrdersSize));
        completedCountLabel = new Label(String.valueOf(completedOrderIds.size()));
        vehicleDisplayLabel = new Label(currentDriver != null ? currentDriver.getVehicle() : "Car");

        HBox stats = new HBox(15);
        VBox activeCard = createStatCard(ordersCountLabel, "My Active Deliveries", "❏");
        VBox completedCard = createStatCard(completedCountLabel, "Completed Deliveries", "✓");
        VBox vehicleCard = createStatCardNode(vehicleDisplayLabel, "Assigned Vehicle", "🚗");

        stats.getChildren().addAll(activeCard, completedCard, vehicleCard);
        for (javafx.scene.Node node : stats.getChildren()) {
            HBox.setHgrow(node, Priority.ALWAYS);
        }
        return stats;
    }

    private VBox createStatCard(Label val, String title, String symbol) {
        VBox card = createCard();
        Label icon = new Label(symbol);
        icon.setFont(Font.font(16));
        icon.setTextFill(Color.web(DARK));

        val.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        val.setTextFill(Color.web(DARK));

        Label heading = new Label(title);
        heading.setTextFill(Color.web(MUTED));
        heading.setFont(Font.font(11));

        card.getChildren().addAll(icon, val, heading);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    private VBox createStatCardNode(Label valNode, String title, String symbol) {
        VBox card = createCard();
        Label icon = new Label(symbol);
        icon.setFont(Font.font(16));
        icon.setTextFill(Color.web(DARK));

        valNode.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        valNode.setTextFill(Color.web(DARK));

        Label heading = new Label(title);
        heading.setTextFill(Color.web(MUTED));
        heading.setFont(Font.font(11));

        card.getChildren().addAll(icon, valNode, heading);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    // ================= VEHICLE TYPE SELECTION SECTION =================
    private VBox createVehicleSection() {
        VBox card = createCard();
        Label heading = new Label("Vehicle Type");
        heading.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
        heading.setTextFill(Color.web(DARK));

        HBox vehicleButtons = new HBox(8);
        vehicleButtons.setAlignment(Pos.CENTER_LEFT);

        vehicleButtonsList.clear();
        String[] vehicles = {"Car", "Motorcycle", "Bicycle", "Electric Car"};

        for (String v : vehicles) {
            Button vBtn = new Button(v);
            vBtn.setPrefSize(75, 55);
            vehicleButtonsList.add(vBtn);

            updateVehicleButtonStyles();

            vBtn.setOnAction(e -> {
                if (currentDriver != null) {
                    int index = ManagerDashboard.getManagedDrivers().indexOf(currentDriver);
                    if (index >= 0) {
                        ManagerDashboard.ManagedDriver updated = new ManagerDashboard.ManagedDriver(
                                currentDriver.getId(), currentDriver.getName(), currentDriver.getPhone(),
                                v, currentDriver.getStatus(), currentDriver.getDistanceKm(), currentDriver.getEtaMinutes()
                        );
                        ManagerDashboard.getManagedDrivers().set(index, updated);
                        currentDriver = updated;
                    }
                    personalNotifications.add(0, "Vehicle changed to " + v);
                    refreshDashboard();
                    showMessage("Vehicle Selected", "Your active vehicle is now set to " + v);
                }
            });
            vehicleButtons.getChildren().add(vBtn);
        }

        card.getChildren().addAll(heading, vehicleButtons);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    private void updateVehicleButtonStyles() {
        if (currentDriver == null || vehicleButtonsList.isEmpty()) return;
        String currentVehicle = currentDriver.getVehicle();

        String[] vehicles = {"Car", "Motorcycle", "Bicycle", "Electric Car"};
        for (int i = 0; i < vehicleButtonsList.size(); i++) {
            Button btn = vehicleButtonsList.get(i);
            boolean isSelected = vehicles[i].equalsIgnoreCase(currentVehicle);
            if (isSelected) {
                btn.setStyle(
                        "-fx-background-color: " + DARK + ";"
                                + "-fx-text-fill: white;"
                                + "-fx-border-radius: 8;"
                                + "-fx-background-radius: 8;"
                                + "-fx-font-size: 10px;"
                                + "-fx-font-weight: bold;"
                );
            } else {
                btn.setStyle(
                        "-fx-background-color: " + LIGHT + ";"
                                + "-fx-text-fill: " + TEXT + ";"
                                + "-fx-border-color: " + BORDER + ";"
                                + "-fx-border-radius: 8;"
                                + "-fx-background-radius: 8;"
                                + "-fx-font-size: 10px;"
                                + "-fx-cursor: hand;"
                );
            }
        }
    }

    // ================= DELIVERY FEE & DISTANCE CALCULATOR =================
    private VBox createFeeCalculatorSection() {
        VBox card = createCard();
        Label heading = new Label("Delivery Fee");
        heading.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
        heading.setTextFill(Color.web(DARK));

        Label formula = new Label("$2.50 Base Fee  +  $1.00 / km");
        formula.setFont(Font.font(12));
        formula.setTextFill(Color.web(TEXT));

        HBox inputRow = new HBox(8);
        inputRow.setAlignment(Pos.CENTER_LEFT);
        Label distLabel = new Label("Distance (KM):");
        distLabel.setFont(Font.font(11));

        TextField distanceField = new TextField("3.2");
        distanceField.setPrefWidth(60);
        distanceField.setStyle("-fx-background-color: " + LIGHT + "; -fx-border-color: " + BORDER + "; -fx-border-radius: 5;");

        Button calcBtn = createButton("Calculate", DARK);
        inputRow.getChildren().addAll(distLabel, distanceField, calcBtn);

        Label resultLabel = new Label("Total: $5.70");
        resultLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
        resultLabel.setTextFill(Color.web(DARK));

        Label breakdown = new Label("Base: $2.50 + Distance: $3.20");
        breakdown.setFont(Font.font(10));
        breakdown.setTextFill(Color.web(MUTED));

        calcBtn.setOnAction(e -> {
            try {
                double km = Double.parseDouble(distanceField.getText().trim());
                double total = 2.50 + (km * 1.00);
                resultLabel.setText(String.format(Locale.US, "Total: $%.2f", total));
                breakdown.setText(String.format(Locale.US, "Base: $2.50 + Distance: $%.2f", km * 1.00));
            } catch (Exception ex) {
                showMessage("Invalid Input", "Please enter a valid numeric distance in kilometers.");
            }
        });

        card.getChildren().addAll(heading, formula, inputRow, resultLabel, breakdown);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    // ================= PEAK HOURS SECTION =================
    private VBox createPeakHoursSection() {
        VBox card = createCard();
        Label heading = new Label("Peak Hours");
        heading.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
        heading.setTextFill(Color.web(DARK));

        Label timeLabel = new Label("6 PM - 9 PM");
        timeLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 14));
        timeLabel.setTextFill(Color.web(TEXT));

        Button pricingBadge = new Button("Normal Pricing");
        pricingBadge.setStyle(
                "-fx-background-color: #e3d2c3;"
                        + "-fx-text-fill: #8c5a3c;"
                        + "-fx-background-radius: 12;"
                        + "-fx-font-weight: bold;"
                        + "-fx-font-size: 12px;"
        );
        pricingBadge.setPrefWidth(130);

        Label note = new Label("Higher Prices During Peak Hours");
        note.setFont(Font.font(10));
        note.setTextFill(Color.web(MUTED));

        card.getChildren().addAll(heading, timeLabel, pricingBadge, note);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    // ================= ORDERS HANDLING =================
    private List<Order> getMyOrders() {
        List<Order> result = new ArrayList<>();
        if (!isRegistered()) {
            return result;
        }

        for (Order order : OrderService.allOrders) {
            Integer assignedDriverId = ManagerDashboard.getAssignedDriverId(order.getOrderId());
            if (assignedDriverId == null || assignedDriverId != currentDriver.getId()) {
                continue;
            }

            if (order.getStatus() == Order.OrderStatus.DELIVERED || order.getStatus() == Order.OrderStatus.CANCELLED) {
                continue;
            }

            result.add(order);
        }
        return result;
    }

    private VBox createOrdersCard() {
        VBox card = createCard();
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = createSectionTitle("Assigned Delivery Tasks");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refresh = createButton("Sync Orders", DARK);
        refresh.setOnAction(e -> refreshDashboard());

        header.getChildren().addAll(title, spacer, refresh);
        ordersContainer = new VBox(12);

        card.getChildren().addAll(header, ordersContainer);
        return card;
    }

    private void refreshOrders() {
        if (ordersContainer == null) {
            return;
        }
        ordersContainer.getChildren().clear();

        List<Order> orders = getMyOrders();
        if (ordersCountLabel != null) {
            ordersCountLabel.setText(String.valueOf(orders.size()));
        }

        if (orders.isEmpty()) {
            Label empty = new Label("No delivery tasks currently assigned to you. (Manager can assign orders from Manager Dashboard)");
            empty.setTextFill(Color.web(MUTED));
            empty.setPadding(new Insets(15));
            ordersContainer.getChildren().add(empty);
            return;
        }

        for (Order order : orders) {
            ordersContainer.getChildren().add(createOrderCard(order));
        }
    }

    private HBox createOrderCard(Order order) {
        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(15));
        card.setStyle(
                "-fx-background-color: " + CREAM + ";"
                        + "-fx-background-radius: 12;"
                        + "-fx-border-color: " + BORDER + ";"
                        + "-fx-border-radius: 12;"
        );

        Label orderId = new Label("Order #" + order.getOrderId());
        orderId.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
        orderId.setTextFill(Color.web(DARK));

        Label status = new Label("Status: " + order.getStatus());
        status.setTextFill(Color.web(TEXT));

        Label total = new Label(String.format(Locale.US, "Bill Total: $%.2f", order.calculateTotal()));
        total.setTextFill(Color.web(MUTED));

        VBox details = new VBox(5, orderId, status, total);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button delivered = createButton("Mark Delivered ✓", COLOR_GREEN);
        delivered.setOnAction(e -> {
            boolean success = ManagerDashboard.completeDriverDelivery(driverName, order.getOrderId());
            if (success) {
                recordCompletedDelivery(order.getOrderId());
                refreshDashboard();
                showMessage("Success", "Order #" + order.getOrderId() + " marked as delivered.");
            } else {
                showMessage("Error", "Could not complete delivery. Order status changed or unassigned.");
            }
        });

        card.getChildren().addAll(details, spacer, delivered);
        return card;
    }

    // ================= NAVIGATION SUB-VIEWS =================
    private void showDeliveriesView() {
        currentPage = "Deliveries";
        VBox page = createPage();
        page.getChildren().addAll(
                createTitle("My Deliveries"),
                new Label("Track and complete your assigned orders."),
                createOrdersCard()
        );
        setPage(page);
        refreshDashboard();
    }

    private void showStatusView() {
        currentPage = "Status";
        VBox page = createPage();

        VBox statusCard = createCard();
        Label title = createSectionTitle("Driver Availability");
        statusLabel = new Label();
        updateStatusLabelStyle();
        statusLabel.setFont(Font.font("Georgia", 16));

        Button availableBtn = createButton("Set Available", COLOR_GREEN);
        Button busyBtn = createButton("Set Busy", COLOR_ORANGE);
        Button offlineBtn = createButton("Set Offline", COLOR_RED);

        availableBtn.setOnAction(e -> { changeStatus("AVAILABLE"); updateStatusLabelStyle(); });
        busyBtn.setOnAction(e -> { changeStatus("BUSY"); updateStatusLabelStyle(); });
        offlineBtn.setOnAction(e -> { changeStatus("OFFLINE"); updateStatusLabelStyle(); });

        HBox buttons = new HBox(10, availableBtn, busyBtn, offlineBtn);
        statusCard.getChildren().addAll(title, statusLabel, buttons);

        page.getChildren().addAll(createTitle("Update Driver Status"), new Label("Manage your availability state."), statusCard);
        setPage(page);
    }

    private void changeStatus(String status) {
        if (!isRegistered()) {
            showMessage("Account Error", "Your driver account is not active.");
            return;
        }

        boolean changed = ManagerDashboard.changeDriverAvailability(driverName, status);
        if (!changed) {
            showMessage("Status Blocked", "Cannot change status to Available/Offline while handling an active delivery order.");
            return;
        }

        personalNotifications.add(0, "System Notice: Availability status updated to " + status);
        refreshDashboard();
    }

    private void showNotificationsView() {
        currentPage = "Notifications";
        VBox page = createPage();
        Label title = createTitle("Driver Notifications Log");
        notificationCountLabel = new Label();
        notificationsContainer = new VBox(10);

        VBox card = createCard();
        card.getChildren().addAll(notificationCountLabel, notificationsContainer);
        page.getChildren().addAll(title, card);

        setPage(page);
        refreshNotifications();
    }

    private void refreshNotifications() {
        if (notificationsContainer == null || notificationCountLabel == null) {
            return;
        }
        notificationsContainer.getChildren().clear();

        notificationCountLabel.setText("Total Logged Notifications: " + personalNotifications.size());
        notificationCountLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 14));
        notificationCountLabel.setTextFill(Color.web(DARK));

        if (personalNotifications.isEmpty()) {
            notificationsContainer.getChildren().add(new Label("No recent alerts or notifications."));
            return;
        }

        for (String message : personalNotifications) {
            Label notification = new Label("• " + message);
            notification.setWrapText(true);
            notification.setMaxWidth(Double.MAX_VALUE);
            notification.setPadding(new Insets(10));
            notification.setStyle("-fx-background-color: " + CREAM + "; -fx-background-radius: 8; -fx-text-fill: " + TEXT + ";");
            notificationsContainer.getChildren().add(notification);
        }
    }

    private void showProfileView() {
        currentPage = "Profile";
        if (!isRegistered()) {
            showNotRegisteredScreen();
            return;
        }

        VBox page = createPage();
        VBox card = createCard();

        Label name = new Label("Driver Name: " + currentDriver.getName());
        Label phone = new Label("Phone Contact: " + currentDriver.getPhone());
        Label vehicle = new Label("Vehicle Type: " + currentDriver.getVehicle());
        Label status = new Label("Current State: " + currentDriver.getStatus());
        Label distance = new Label("Registered Distance: " + currentDriver.getDistanceKm() + " km");
        Label eta = new Label("Estimated ETA: " + currentDriver.getEtaMinutes() + " mins");

        for (Label label : new Label[]{name, phone, vehicle, status, distance, eta}) {
            label.setFont(Font.font("Georgia", 14));
            label.setTextFill(Color.web(TEXT));
        }

        card.getChildren().addAll(createSectionTitle("Driver Profile Details"), new Separator(), name, phone, vehicle, status, distance, eta);
        page.getChildren().addAll(createTitle("Profile & Credentials"), card);
        setPage(page);
    }

    private void showSettingsView() {
        currentPage = "Settings";
        VBox page = createPage();
        VBox card = createCard();

        Label title = createSectionTitle("Preferences & System Settings");
        CheckBox notifications = new CheckBox("Enable real-time audio/visual alert notifications");
        notifications.setSelected(true);
        notifications.setTextFill(Color.web(TEXT));

        Label info = new Label("Note: Vehicle specifications and core profile settings are regulated by restaurant management.");
        info.setWrapText(true);
        info.setTextFill(Color.web(MUTED));

        card.getChildren().addAll(title, notifications, new Separator(), info);
        page.getChildren().addAll(createTitle("Settings"), card);
        setPage(page);
    }

    // ================= AUTOMATIC BACKGROUND REFRESH =================
    private void startAutomaticRefresh() {
        if (refreshTimeline != null) {
            refreshTimeline.stop();
        }

        refreshTimeline = new Timeline(
                new KeyFrame(Duration.seconds(2), e -> refreshDashboard())
        );
        refreshTimeline.setCycleCount(Timeline.INDEFINITE);
        refreshTimeline.play();

        mainStage.setOnHidden(e -> {
            stopOrderObservers();
            if (refreshTimeline != null) {
                refreshTimeline.stop();
            }
        });
    }

    private void refreshDashboard() {
        if (!isRegistered()) {
            if (refreshTimeline != null) {
                refreshTimeline.stop();
            }
            stopOrderObservers();
            showNotRegisteredScreen();
            return;
        }

        if (statusLabel != null && currentDriver != null) {
            updateStatusLabelStyle();
        }

        if (ordersCountLabel != null) {
            ordersCountLabel.setText(String.valueOf(getMyOrders().size()));
        }

        if (completedCountLabel != null) {
            completedCountLabel.setText(String.valueOf(completedOrderIds.size()));
        }

        if (vehicleDisplayLabel != null && currentDriver != null) {
            vehicleDisplayLabel.setText(currentDriver.getVehicle());
        }

        updateVehicleButtonStyles();

        // Assignment map is not observable yet; retain synchronization as fallback.
        checkForNewAssignments();

        if ("Dashboard".equals(currentPage) || "Deliveries".equals(currentPage)) {
            refreshOrders();
        }

        if ("Notifications".equals(currentPage)) {
            refreshNotifications();
        }
    }

    private void checkForNewAssignments() {
        for (Order order : getMyOrders()) {
            recordAssignment(order.getOrderId());
        }
    }

    // ================= STYLING HELPERS =================
    private VBox createPage() {
        VBox page = new VBox(20);
        page.setPadding(new Insets(25));
        page.setFillWidth(true);
        page.setStyle("-fx-background-color: " + CREAM + ";");
        return page;
    }

    private void setPage(VBox page) {
        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: " + CREAM + "; -fx-background-color: " + CREAM + "; -fx-border-color: transparent;");
        rootLayout.setCenter(scroll);
    }

    private VBox createCard() {
        VBox card = new VBox(12);
        card.setPadding(new Insets(18));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(
                "-fx-background-color: " + LIGHT + ";"
                        + "-fx-background-radius: 14;"
                        + "-fx-border-color: " + BORDER + ";"
                        + "-fx-border-radius: 14;"
        );
        return card;
    }

    private Label createTitle(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Georgia", FontWeight.BOLD, 24));
        label.setTextFill(Color.web(DARK));
        return label;
    }

    private Label createSectionTitle(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        label.setTextFill(Color.web(DARK));
        return label;
    }

    private Button createButton(String text, String background) {
        Button button = new Button(text);
        button.setPrefHeight(36);
        button.setStyle(
                "-fx-background-color: " + background + ";"
                        + "-fx-text-fill: white;"
                        + "-fx-font-size: 12px;"
                        + "-fx-background-radius: 8;"
                        + "-fx-padding: 8 14;"
                        + "-fx-cursor: hand;"
        );
        return button;
    }

    private void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
