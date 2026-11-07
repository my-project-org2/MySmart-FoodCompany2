
package pk1;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DeliveryDriverDashboard {

    // ================= COLORS =================

    private static final String DARK = "#3b302a";
    private static final String CREAM = "#f2e5d7";
    private static final String LIGHT = "#fff8f0";
    private static final String BORDER = "#d6c2ae";
    private static final String TEXT = "#30231b";
    private static final String MUTED = "#806e60";
    private static final String GREEN = "#557044";
    private static final String RED = "#a64c3c";
    private static final String GOLD = "#bd8950";

    // ================= DRIVER DATA =================

    private String driverName;
    private ManagerDashboard.ManagedDriver currentDriver;

    private Stage mainStage;
    private BorderPane rootLayout;
    private Timeline refreshTimeline;

    private Label statusLabel;
    private Label ordersCountLabel;
    private Label completedCountLabel;
    private Label vehicleLabel;
    private Label notificationCountLabel;

    private VBox ordersContainer;
    private VBox notificationsContainer;

    private String currentPage = "Dashboard";

    private final Set<Integer> completedOrderIds = new HashSet<>();
    private final Set<Integer> notifiedOrderIds = new HashSet<>();

    private final List<String> personalNotifications =
            new ArrayList<>();

    // ================= CONSTRUCTOR =================

    public DeliveryDriverDashboard() {

        driverName = LoginFrame.currentUsername;

        if (driverName == null) {
            driverName = "";
        }

        driverName = driverName.trim();

        findLoggedInDriver();
    }

    // ================= DRIVER IDENTITY =================

    private void findLoggedInDriver() {

        currentDriver = null;

        if (driverName.isEmpty()) {
            return;
        }

        for (ManagerDashboard.ManagedDriver driver :
                ManagerDashboard.getManagedDrivers()) {

            if (driver.getName().equalsIgnoreCase(driverName)) {

                currentDriver = driver;
                driverName = driver.getName();
                break;
            }
        }
    }

    private boolean isRegistered() {
        findLoggedInDriver();
        return currentDriver != null;
    }

    // ================= OPEN DASHBOARD =================

    public void showDashboard(Stage stage) {

        mainStage = stage;

        if (!isRegistered()) {
            showNotRegisteredScreen();
            return;
        }

        rootLayout = new BorderPane();

        rootLayout.setStyle(
                "-fx-background-color: " + CREAM + ";"
        );

        rootLayout.setLeft(createSidebar());

        Scene scene = new Scene(rootLayout, 1200, 780);

        stage.setTitle("Smart Food Delivery - Driver Dashboard");
        stage.setMinWidth(950);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();

        showDashboardHome();
        startAutomaticRefresh();
    }

    // ================= NOT REGISTERED =================

    private void showNotRegisteredScreen() {

        VBox container = new VBox(18);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(40));

        container.setStyle(
                "-fx-background-color: " + CREAM + ";"
        );

        Label icon = new Label("!");
        icon.setFont(Font.font("Georgia", 55));
        icon.setTextFill(Color.web(RED));

        Label title = new Label("Driver Not Registered");

        title.setFont(
                Font.font("Georgia", FontWeight.BOLD, 26)
        );

        title.setTextFill(Color.web(DARK));

        Label message = new Label(
                "Your account is not registered in Driver Management.\n"
                        + "Username: " + driverName + "\n\n"
                        + "Please ask the manager to add your account\n"
                        + "using exactly the same username."
        );

        message.setTextAlignment(
                javafx.scene.text.TextAlignment.CENTER
        );

        message.setFont(Font.font("Georgia", 15));
        message.setTextFill(Color.web(TEXT));

        Button retry = createButton(
                "Check Registration Again", DARK
        );

        retry.setOnAction(e -> {

            if (isRegistered()) {
                showDashboard(mainStage);
            } else {
                showMessage(
                        "Not Registered",
                        "The manager has not registered this username yet."
                );
            }
        });

        container.getChildren().addAll(
                icon, title, message, retry
        );

        Scene scene = new Scene(container, 900, 650);

        mainStage.setScene(scene);
        mainStage.setTitle("Driver Registration Required");
        mainStage.show();
    }

    // ================= SIDEBAR =================

    private VBox createSidebar() {

        VBox sidebar = new VBox(14);

        sidebar.setPrefWidth(230);
        sidebar.setPadding(new Insets(28, 15, 22, 15));

        sidebar.setStyle(
                "-fx-background-color: " + DARK + ";"
        );

        Label logo = new Label("SMART FOOD");
        logo.setFont(
                Font.font("Georgia", FontWeight.BOLD, 22)
        );
        logo.setTextFill(Color.web(LIGHT));

        Label subtitle = new Label("DELIVERY DRIVER");
        subtitle.setTextFill(Color.web(CREAM));
        subtitle.setFont(Font.font(11));

        Label username = new Label(driverName);
        username.setTextFill(Color.web(GOLD));
        username.setFont(Font.font("Georgia", 15));

        Separator separator = new Separator();

        Button dashboardBtn = createNavButton("Dashboard");
        Button deliveriesBtn = createNavButton("My Deliveries");
        Button statusBtn = createNavButton("Update Status");
        Button profileBtn = createNavButton("Profile");
        Button notificationsBtn = createNavButton("Notifications");
        Button settingsBtn = createNavButton("Settings");

        dashboardBtn.setOnAction(e -> showDashboardHome());
        deliveriesBtn.setOnAction(e -> showDeliveriesView());
        statusBtn.setOnAction(e -> showStatusView());
        profileBtn.setOnAction(e -> showProfileView());
        notificationsBtn.setOnAction(e -> showNotificationsView());
        settingsBtn.setOnAction(e -> showSettingsView());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebar.getChildren().addAll(
                logo,
                subtitle,
                username,
                separator,
                dashboardBtn,
                deliveriesBtn,
                statusBtn,
                profileBtn,
                notificationsBtn,
                settingsBtn,
                spacer
        );

        return sidebar;
    }

    private Button createNavButton(String text) {

        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(46);
        button.setAlignment(Pos.CENTER_LEFT);

        button.setStyle(
                "-fx-background-color: transparent;"
                        + "-fx-text-fill: " + LIGHT + ";"
                        + "-fx-font-size: 14px;"
                        + "-fx-background-radius: 10;"
                        + "-fx-cursor: hand;"
        );

        return button;
    }

    // ================= DASHBOARD =================

    private void showDashboardHome() {

        currentPage = "Dashboard";

        VBox content = createPage();

        Label title = createTitle(
                "Welcome, " + driverName + "!"
        );

        Label subtitle = new Label(
                "Manage your deliveries and availability."
        );

        subtitle.setTextFill(Color.web(MUTED));

        HBox stats = createStatistics();

        VBox statusCard = createStatusCard();
        VBox ordersCard = createOrdersCard();

        content.getChildren().addAll(
                title,
                subtitle,
                stats,
                statusCard,
                ordersCard
        );

        setPage(content);
        refreshDashboard();
    }

    private HBox createStatistics() {

        ordersCountLabel = new Label("0");
        completedCountLabel = new Label(
                String.valueOf(completedOrderIds.size())
        );
        vehicleLabel = new Label(currentDriver.getVehicle());

        HBox stats = new HBox(15);

        VBox activeCard = createStatCard(
                "My Active Orders",
                ordersCountLabel
        );

        VBox completedCard = createStatCard(
                "Completed Deliveries",
                completedCountLabel
        );

        VBox vehicleCard = createStatCard(
                "Vehicle Type",
                vehicleLabel
        );

        stats.getChildren().addAll(
                activeCard,
                completedCard,
                vehicleCard
        );

        for (javafx.scene.Node node : stats.getChildren()) {
            HBox.setHgrow(node, Priority.ALWAYS);
        }

        return stats;
    }

    private VBox createStatCard(String title, Label value) {

        VBox card = createCard();

        Label heading = new Label(title);
        heading.setTextFill(Color.web(MUTED));
        heading.setFont(Font.font(13));

        value.setFont(
                Font.font("Georgia", FontWeight.BOLD, 22)
        );
        value.setTextFill(Color.web(DARK));

        card.getChildren().addAll(heading, value);

        card.setMaxWidth(Double.MAX_VALUE);

        return card;
    }

    // ================= DRIVER STATUS =================

    private VBox createStatusCard() {

        VBox card = createCard();

        Label title = createSectionTitle("Driver Availability");

        statusLabel = new Label();
        statusLabel.setFont(Font.font("Georgia", 18));

        Button availableBtn = createButton(
                "Set Available", GREEN
        );

        Button busyBtn = createButton(
                "Set Busy", RED
        );

        Button offlineBtn = createButton(
                "Set Offline", DARK
        );

        availableBtn.setOnAction(
                e -> changeStatus("AVAILABLE")
        );

        busyBtn.setOnAction(
                e -> changeStatus("BUSY")
        );

        offlineBtn.setOnAction(
                e -> changeStatus("OFFLINE")
        );

        HBox buttons = new HBox(
                10, availableBtn, busyBtn, offlineBtn
        );

        card.getChildren().addAll(
                title, statusLabel, buttons
        );

        return card;
    }

    private void changeStatus(String status) {

        if (!isRegistered()) {
            showMessage(
                    "Account Error",
                    "Your driver account was removed by the manager."
            );
            return;
        }

        boolean changed =
                ManagerDashboard.changeDriverAvailability(
                        driverName,
                        status
                );

        if (!changed) {

            showMessage(
                    "Status Cannot Be Changed",
                    "You cannot become Available or Offline "
                            + "while you have an active assigned delivery."
            );

            return;
        }

        personalNotifications.add(
                0,
                "Your status changed to " + status
        );

        refreshDashboard();
    }

    // ================= ORDERS =================

    private List<Order> getMyOrders() {

        List<Order> result = new ArrayList<>();

        if (!isRegistered()) {
            return result;
        }

        for (Order order : OrderService.allOrders) {

            Integer assignedDriverId =
                    ManagerDashboard.getAssignedDriverId(
                            order.getOrderId()
                    );

            if (assignedDriverId == null) {
                continue;
            }

            if (assignedDriverId != currentDriver.getId()) {
                continue;
            }

            if (order.getStatus() == Order.OrderStatus.DELIVERED
                    || order.getStatus() == Order.OrderStatus.CANCELLED) {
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

        Label title = createSectionTitle(
                "My Assigned Deliveries"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refresh = createButton(
                "Refresh", DARK
        );

        refresh.setOnAction(e -> refreshDashboard());

        header.getChildren().addAll(
                title, spacer, refresh
        );

        ordersContainer = new VBox(12);

        card.getChildren().addAll(
                header,
                ordersContainer
        );

        return card;
    }

    private void refreshOrders() {

        if (ordersContainer == null) {
            return;
        }

        ordersContainer.getChildren().clear();

        List<Order> orders = getMyOrders();

        if (ordersCountLabel != null) {
            ordersCountLabel.setText(
                    String.valueOf(orders.size())
            );
        }

        if (orders.isEmpty()) {

            Label empty = new Label(
                    "No deliveries assigned to you yet."
            );

            empty.setTextFill(Color.web(MUTED));
            empty.setPadding(new Insets(18));

            ordersContainer.getChildren().add(empty);
            return;
        }

        for (Order order : orders) {
            ordersContainer.getChildren().add(
                    createOrderCard(order)
            );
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

        Label orderId = new Label(
                "Order #" + order.getOrderId()
        );

        orderId.setFont(
                Font.font("Georgia", FontWeight.BOLD, 16)
        );

        Label status = new Label(
                "Status: " + order.getStatus()
        );

        Label total = new Label(
                String.format(
                        java.util.Locale.US,
                        "Order Total: $%.2f",
                        order.calculateTotal()
                )
        );

        VBox details = new VBox(
                7, orderId, status, total
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button delivered = createButton(
                "Mark Delivered", GREEN
        );

        delivered.setOnAction(e -> {

            boolean success =
                    ManagerDashboard.completeDriverDelivery(
                            driverName,
                            order.getOrderId()
                    );

            if (success) {

                completedOrderIds.add(order.getOrderId());

                personalNotifications.add(
                        0,
                        "Order #" + order.getOrderId()
                                + " delivered successfully."
                );

                refreshDashboard();

                showMessage(
                        "Delivery Completed",
                        "Order #" + order.getOrderId()
                                + " has been delivered."
                );

            } else {

                showMessage(
                        "Delivery Error",
                        "This order is no longer assigned "
                                + "to your account."
                );
            }
        });

        card.getChildren().addAll(
                details, spacer, delivered
        );

        return card;
    }

    // ================= MY DELIVERIES =================

    private void showDeliveriesView() {

        currentPage = "Deliveries";

        VBox page = createPage();

        page.getChildren().addAll(
                createTitle("My Deliveries"),
                new Label(
                        "Orders assigned to your account by the manager."
                ),
                createOrdersCard()
        );

        setPage(page);
        refreshDashboard();
    }

    // ================= STATUS PAGE =================

    private void showStatusView() {

        currentPage = "Status";

        VBox page = createPage();

        page.getChildren().addAll(
                createTitle("Update Driver Status"),
                new Label(
                        "Your availability is shared with Driver Management."
                ),
                createStatusCard()
        );

        setPage(page);
        refreshDashboard();
    }

    // ================= PROFILE =================

    private void showProfileView() {

        currentPage = "Profile";

        if (!isRegistered()) {
            showNotRegisteredScreen();
            return;
        }

        VBox page = createPage();
        VBox card = createCard();

        Label name = new Label(
                "Name: " + currentDriver.getName()
        );

        Label phone = new Label(
                "Phone: " + currentDriver.getPhone()
        );

        Label vehicle = new Label(
                "Vehicle: " + currentDriver.getVehicle()
        );

        Label status = new Label(
                "Status: " + currentDriver.getStatus()
        );

        Label distance = new Label(
                "Distance: " + currentDriver.getDistanceKm() + " km"
        );

        Label eta = new Label(
                "Estimated Arrival: "
                        + currentDriver.getEtaMinutes() + " minutes"
        );

        for (Label label : new Label[]{
                name, phone, vehicle, status, distance, eta
        }) {
            label.setFont(Font.font("Georgia", 15));
            label.setTextFill(Color.web(TEXT));
        }

        card.getChildren().addAll(
                name, phone, vehicle, status, distance, eta
        );

        page.getChildren().addAll(
                createTitle("Driver Profile"),
                card
        );

        setPage(page);
    }

    // ================= NOTIFICATIONS =================

    private void showNotificationsView() {

        currentPage = "Notifications";

        VBox page = createPage();

        Label title = createTitle("My Notifications");

        notificationCountLabel = new Label();

        notificationsContainer = new VBox(10);

        VBox card = createCard();

        card.getChildren().addAll(
                notificationCountLabel,
                notificationsContainer
        );

        page.getChildren().addAll(title, card);

        setPage(page);
        refreshNotifications();
    }

    private void refreshNotifications() {

        if (notificationsContainer == null
                || notificationCountLabel == null) {
            return;
        }

        notificationsContainer.getChildren().clear();

        notificationCountLabel.setText(
                "Total Notifications: "
                        + personalNotifications.size()
        );

        if (personalNotifications.isEmpty()) {

            notificationsContainer.getChildren().add(
                    new Label("No notifications yet.")
            );

            return;
        }

        for (String message : personalNotifications) {

            Label notification = new Label(message);

            notification.setWrapText(true);
            notification.setMaxWidth(Double.MAX_VALUE);
            notification.setPadding(new Insets(12));

            notification.setStyle(
                    "-fx-background-color: " + CREAM + ";"
                            + "-fx-background-radius: 10;"
            );

            notificationsContainer.getChildren().add(
                    notification
            );
        }
    }

    // ================= SETTINGS =================

    private void showSettingsView() {

        currentPage = "Settings";

        VBox page = createPage();

        VBox card = createCard();

        Label title = createSectionTitle(
                "Driver Preferences"
        );

        CheckBox notifications = new CheckBox(
                "Enable in-app notifications"
        );

        notifications.setSelected(true);

        Label info = new Label(
                "Your vehicle type and account details "
                        + "are managed by the restaurant manager."
        );

        info.setWrapText(true);
        info.setTextFill(Color.web(MUTED));

        card.getChildren().addAll(
                title, notifications, info
        );

        page.getChildren().addAll(
                createTitle("Settings"), card
        );

        setPage(page);
    }

    // ================= AUTOMATIC SYNC =================

    private void startAutomaticRefresh() {

        if (refreshTimeline != null) {
            refreshTimeline.stop();
        }

        refreshTimeline = new Timeline(
                new KeyFrame(
                        Duration.seconds(2),
                        e -> refreshDashboard()
                )
        );

        refreshTimeline.setCycleCount(
                Timeline.INDEFINITE
        );

        refreshTimeline.play();

        mainStage.setOnHidden(e -> {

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

            showNotRegisteredScreen();
            return;
        }

        if (statusLabel != null) {

            statusLabel.setText(
                    "Current Status: " + currentDriver.getStatus()
            );

            statusLabel.setTextFill(
                    Color.web(
                            "AVAILABLE".equals(currentDriver.getStatus())
                                    ? GREEN : RED
                    )
            );
        }

        if (vehicleLabel != null) {
            vehicleLabel.setText(currentDriver.getVehicle());
        }

        if (completedCountLabel != null) {
            completedCountLabel.setText(
                    String.valueOf(completedOrderIds.size())
            );
        }

        checkForNewAssignments();

        if ("Dashboard".equals(currentPage)
                || "Deliveries".equals(currentPage)) {
            refreshOrders();
        }

        if ("Notifications".equals(currentPage)) {
            refreshNotifications();
        }
    }

    private void checkForNewAssignments() {

        for (Order order : getMyOrders()) {

            if (notifiedOrderIds.add(order.getOrderId())) {

                personalNotifications.add(
                        0,
                        "New order assigned: #"
                                + order.getOrderId()
                );
            }
        }
    }

    // ================= UI HELPERS =================

    private VBox createPage() {

        VBox page = new VBox(20);

        page.setPadding(new Insets(28));
        page.setFillWidth(true);

        page.setStyle(
                "-fx-background-color: " + CREAM + ";"
        );

        return page;
    }

    private void setPage(VBox page) {

        ScrollPane scroll = new ScrollPane(page);

        scroll.setFitToWidth(true);

        scroll.setStyle(
                "-fx-background: " + CREAM + ";"
                        + "-fx-background-color: " + CREAM + ";"
                        + "-fx-border-color: transparent;"
        );

        rootLayout.setCenter(scroll);
    }

    private VBox createCard() {

        VBox card = new VBox(14);

        card.setPadding(new Insets(20));
        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(
                "-fx-background-color: " + LIGHT + ";"
                        + "-fx-background-radius: 15;"
                        + "-fx-border-color: " + BORDER + ";"
                        + "-fx-border-radius: 15;"
        );

        return card;
    }

    private Label createTitle(String text) {

        Label label = new Label(text);

        label.setFont(
                Font.font("Georgia", FontWeight.BOLD, 26)
        );

        label.setTextFill(Color.web(DARK));

        return label;
    }

    private Label createSectionTitle(String text) {

        Label label = new Label(text);

        label.setFont(
                Font.font("Georgia", FontWeight.BOLD, 18)
        );

        label.setTextFill(Color.web(DARK));

        return label;
    }

    private Button createButton(
            String text, String background) {

        Button button = new Button(text);

        button.setPrefHeight(38);

        button.setStyle(
                "-fx-background-color: " + background + ";"
                        + "-fx-text-fill: white;"
                        + "-fx-background-radius: 9;"
                        + "-fx-padding: 9 16;"
                        + "-fx-cursor: hand;"
        );

        return button;
    }

    private void showMessage(
            String title, String message) {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
