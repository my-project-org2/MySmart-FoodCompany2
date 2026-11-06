package pk1;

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

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class DeliveryDriverDashboard {

    // ================= COLORS =================

    private final String DARK = "#3b302a";
    private final String CREAM = "#f2e5d7";
    private final String LIGHT = "#fff8f0";
    private final String BORDER = "#d6c2ae";
    private final String TEXT = "#30231b";
    private final String MUTED = "#806e60";
    private final String GREEN = "#557044";
    private final String RED = "#a64c3c";
    private final String GOLD = "#bd8950";

    // ================= DRIVER DATA (Real Connection) =================

    private String driverName = LoginFrame.currentUsername;
    private String vehicleType = "Car";
    private String driverStatus = "Available";

    private int completedDeliveries = 0;

    // جلب كائن السائق الحقيقي المسجل حالياً من AuthService بدلاً من إنشاء كائن وهمي منفصل
    private final Driver currentDriverInstance = AuthService.getCurrentLoggedInDriver() != null ?
            AuthService.getCurrentLoggedInDriver() :
            new Driver(1, driverName != null && !driverName.isEmpty() ? driverName : "Driver", "0590000000");

    private final double BASE_FEE = 2.50;
    private final double PRICE_PER_KM = 1.00;
    private final double PEAK_PERCENTAGE = 0.30;

    private final List<DeliveryOrder> availableOrders = new ArrayList<>();
    private final List<DeliveryOrder> currentOrders = new ArrayList<>();

    // ================= UI ELEMENTS =================

    private Stage mainStage;
    private BorderPane rootLayout;

    private Label statusLabel;
    private Label statusDot;
    private Label totalFeeLabel;
    private Label feeLabel;
    private Label peakLabel;
    private Label availableCountLabel;
    private Label completedCountLabel;
    private Label ratingLabel;

    private VBox availableOrdersBox;
    private VBox currentOrdersBox;

    private TextField distanceField;

    private Button statusButton;
    private Button availableButton;
    private Button busyButton;

    private Button dashboardBtn;
    private Button deliveriesBtn;
    private Button statusSideBtn;
    private Button profileBtn;
    private Button settingsBtn;

    private ToggleGroup vehicleGroup;
    private ToggleGroup orderTypeGroup;

    // ================= CONSTRUCTOR =================

    public DeliveryDriverDashboard() {
        if (driverName == null || driverName.trim().isEmpty()) {
            driverName = "Driver";
        }
        // ضبط حالة السائق الافتراضية لتكون متاحاً حقيقياً في النظام عند الدخول
        if (currentDriverInstance != null) {
            currentDriverInstance.setAvailable(true);
        }
        loadSampleOrders();
    }

    // ================= OPEN DASHBOARD =================

    public void showDashboard(Stage stage) {
        this.mainStage = stage;

        rootLayout = new BorderPane();
        rootLayout.setStyle("-fx-background-color: " + CREAM + ";");

        rootLayout.setLeft(createSidebar());
        rootLayout.setCenter(createMainArea());

        Scene scene = new Scene(rootLayout, 1450, 900);

        stage.setTitle("Midnight Roast - Delivery Driver Dashboard");
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();

        refreshDashboard();
    }

    // ================= SAMPLE ORDERS =================

    private void loadSampleOrders() {
        availableOrders.clear();

        availableOrders.add(new DeliveryOrder(
                1055,
                "Golden Crust Pizza",
                "456 Foodie Ave, Nablus",
                3.2,
                20,
                "Express"
        ));

        availableOrders.add(new DeliveryOrder(
                1056,
                "Spice Route Express",
                "789 Spice Street, Nablus",
                5.4,
                30,
                "Regular"
        ));

        availableOrders.add(new DeliveryOrder(
                1057,
                "Midnight Roast - Coffee & Bakery",
                "123 Main Street, Nablus",
                2.1,
                15,
                "Scheduled"
        ));

        currentOrders.clear();

        currentOrders.add(new DeliveryOrder(
                1054,
                "Midnight Roast - Coffee & Bakery",
                "123 Main Street, Nablus",
                2.1,
                12,
                "Express"
        ));
    }

    // ================= SIDEBAR =================

    private VBox createSidebar() {
        VBox sidebar = new VBox(22);
        sidebar.setPadding(new Insets(35, 20, 25, 20));
        sidebar.setPrefWidth(270);
        sidebar.setStyle("-fx-background-color: " + DARK + ";");

        Label logoIcon = new Label("♧");
        logoIcon.setFont(Font.font(65));
        logoIcon.setTextFill(Color.web(CREAM));

        Label logo = new Label("MIDNIGHT ROAST");
        logo.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        logo.setTextFill(Color.web(CREAM));

        Label subtitle = new Label("SMART FOOD DELIVERY");
        subtitle.setFont(Font.font(10));
        subtitle.setTextFill(Color.web("#e4d4c4"));

        Label slogan = new Label("Good Food. Closer to You.");
        slogan.setFont(Font.font("Georgia", 15));
        slogan.setTextFill(Color.web(CREAM));
        slogan.setStyle("-fx-font-style: italic;");

        VBox branding = new VBox(8, logoIcon, logo, subtitle);
        branding.setAlignment(Pos.CENTER);
        branding.setPadding(new Insets(5, 0, 10, 0));

        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: #806b58;");

        dashboardBtn = createMenuButton("▣   Dashboard", true);
        deliveriesBtn = createMenuButton("□   My Deliveries", false);
        statusSideBtn = createMenuButton("✓   Update Status", false);
        profileBtn = createMenuButton("♙   Profile", false);
        settingsBtn = createMenuButton("⚙   Settings", false);

        dashboardBtn.setOnAction(e -> {
            selectMenu(dashboardBtn);
            showDashboardHome();
        });

        deliveriesBtn.setOnAction(e -> {
            selectMenu(deliveriesBtn);
            showDeliveriesView();
        });

        statusSideBtn.setOnAction(e -> {
            selectMenu(statusSideBtn);
            setDriverStatus(driverStatus.equals("Available") ? "Busy" : "Available");
        });

        profileBtn.setOnAction(e -> {
            selectMenu(profileBtn);
            showProfileView();
        });

        settingsBtn.setOnAction(e -> {
            selectMenu(settingsBtn);
            showSettingsView();
        });

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logout = createMenuButton("⇥   Log Out", false);
        logout.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #f2e5d7;" +
                        "-fx-border-color: #9b7759;" +
                        "-fx-border-radius: 25;" +
                        "-fx-background-radius: 25;" +
                        "-fx-font-size: 15;" +
                        "-fx-padding: 12;" +
                        "-fx-cursor: hand;"
        );

        logout.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Log Out");
            alert.setHeaderText("Are you sure you want to log out?");
            alert.showAndWait().ifPresent(result -> {
                if (result == ButtonType.OK) {
                    try {
                        // عند تسجيل الخروج، نجعل السائق غير متاح في النظام ليتحدث عداد المدير فوراً
                        if (currentDriverInstance != null) {
                            currentDriverInstance.setAvailable(false);
                        }
                        mainStage.close();
                        Stage loginStage = new Stage();
                        LoginFrame loginFrame = new LoginFrame();
                        loginFrame.start(loginStage);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            });
        });

        sidebar.getChildren().addAll(
                branding,
                slogan,
                separator,
                dashboardBtn,
                deliveriesBtn,
                statusSideBtn,
                profileBtn,
                settingsBtn,
                spacer,
                logout
        );

        return sidebar;
    }

    private Button createMenuButton(String text, boolean selected) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(15, 15, 15, 20));
        setMenuButtonStyle(button, selected);
        return button;
    }

    private void setMenuButtonStyle(Button button, boolean selected) {
        if (selected) {
            button.setStyle(
                    "-fx-background-color: " + CREAM + ";" +
                            "-fx-text-fill: " + DARK + ";" +
                            "-fx-background-radius: 30;" +
                            "-fx-font-size: 15;" +
                            "-fx-font-weight: bold;" +
                            "-fx-cursor: hand;"
            );
        } else {
            button.setStyle(
                    "-fx-background-color: transparent;" +
                            "-fx-text-fill: " + CREAM + ";" +
                            "-fx-font-size: 15;" +
                            "-fx-cursor: hand;"
            );
        }
    }

    private void selectMenu(Button selectedButton) {
        Button[] buttons = {dashboardBtn, deliveriesBtn, statusSideBtn, profileBtn, settingsBtn};
        for (Button btn : buttons) {
            if (btn != null) {
                setMenuButtonStyle(btn, btn == selectedButton);
            }
        }
    }

    // ================= NAVIGATION VIEWS =================

    private void showDashboardHome() {
        rootLayout.setCenter(createMainArea());
        refreshDashboard();
    }

    private void showDeliveriesView() {
        VBox deliveriesView = new VBox(20);
        deliveriesView.setPadding(new Insets(25));
        deliveriesView.setStyle("-fx-background-color: " + CREAM + ";");

        Label title = sectionTitle("📦 Active & Current Deliveries Management");
        deliveriesView.getChildren().addAll(title, createCurrentOrdersSection(), createAvailableOrdersSection());

        ScrollPane scroll = new ScrollPane(deliveriesView);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: " + CREAM + "; -fx-background-color: " + CREAM + ";");
        rootLayout.setCenter(scroll);
    }

    private void showProfileView() {
        VBox profileView = new VBox(15);
        profileView.setPadding(new Insets(30));
        profileView.setStyle("-fx-background-color: " + LIGHT + "; -fx-background-radius: 20;");

        Label title = sectionTitle("♙ Driver Profile Details");
        Label nameLbl = new Label("Driver Name: " + driverName);
        Label vehicleLbl = new Label("Assigned Vehicle: " + vehicleType);
        Label ratingLbl = new Label("Current Rating: " + currentDriverInstance.getRating() + " ★");
        Label completedLbl = new Label("Total Completed Deliveries: " + completedDeliveries);

        for (Label l : new Label[]{nameLbl, vehicleLbl, ratingLbl, completedLbl}) {
            l.setFont(Font.font("Georgia", 16));
            l.setTextFill(Color.web(TEXT));
        }

        profileView.getChildren().addAll(title, new Separator(), nameLbl, vehicleLbl, ratingLbl, completedLbl);

        VBox container = new VBox(profileView);
        container.setPadding(new Insets(30));
        container.setStyle("-fx-background-color: " + CREAM + ";");
        rootLayout.setCenter(container);
    }

    private void showSettingsView() {
        VBox settingsView = new VBox(15);
        settingsView.setPadding(new Insets(30));
        settingsView.setStyle("-fx-background-color: " + LIGHT + "; -fx-background-radius: 20;");

        Label title = sectionTitle("⚙ Driver Preferences & Settings");
        CheckBox notifications = new CheckBox("Enable Push Notifications for New Orders");
        notifications.setSelected(true);
        notifications.setFont(Font.font("Georgia", 14));

        CheckBox darkModeSound = new CheckBox("Sound Alerts on Order Arrival");
        darkModeSound.setSelected(true);
        darkModeSound.setFont(Font.font("Georgia", 14));

        settingsView.getChildren().addAll(title, new Separator(), notifications, darkModeSound);

        VBox container = new VBox(settingsView);
        container.setPadding(new Insets(30));
        container.setStyle("-fx-background-color: " + CREAM + ";");
        rootLayout.setCenter(container);
    }

    // ================= MAIN AREA =================

    private Parent createMainArea() {
        VBox container = new VBox(0);
        container.setStyle("-fx-background-color: " + CREAM + ";");
        container.getChildren().addAll(createTopBar(), createScrollableDashboard());
        return container;
    }

    // ================= TOP BAR =================

    private HBox createTopBar() {
        HBox top = new HBox();
        top.setPadding(new Insets(15, 30, 15, 30));
        top.setAlignment(Pos.CENTER_LEFT);
        top.setStyle(
                "-fx-background-color: " + LIGHT + ";" +
                        "-fx-border-color: transparent transparent " + BORDER + " transparent;"
        );

        Label icon = new Label("♧");
        icon.setFont(Font.font(32));
        icon.setTextFill(Color.web(DARK));

        Label title = new Label("Delivery Driver Dashboard");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 21));
        title.setTextFill(Color.web(TEXT));

        HBox titleBox = new HBox(15, icon, title);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userIcon = new Label("♙");
        userIcon.setFont(Font.font(28));

        Label userName = new Label("Hello, " + driverName + "!");
        userName.setFont(Font.font("Georgia", 16));
        userName.setTextFill(Color.web(TEXT));

        HBox userBox = new HBox(10, userIcon, userName);
        userBox.setAlignment(Pos.CENTER);

        top.getChildren().addAll(titleBox, spacer, userBox);
        return top;
    }

    // ================= SCROLLABLE DASHBOARD =================

    private ScrollPane createScrollableDashboard() {
        VBox mainContentArea = new VBox(18);
        mainContentArea.setPadding(new Insets(20));
        mainContentArea.setStyle("-fx-background-color: " + CREAM + ";");

        mainContentArea.getChildren().addAll(
                createWelcomeSection(),
                createStatistics(),
                createConfigurationRow(),
                createOrderTypeAndStatusRow(),
                createDeliveriesSection()
        );

        ScrollPane scroll = new ScrollPane(mainContentArea);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: " + CREAM + "; -fx-background-color: " + CREAM + ";");
        return scroll;
    }

    // ================= WELCOME SECTION =================

    private VBox createWelcomeSection() {
        VBox welcome = new VBox(15);
        welcome.setPadding(new Insets(30));
        welcome.setMinHeight(190);
        welcome.setStyle(
                "-fx-background-color: linear-gradient(to right, #f7e9db, #e5cbb1);" +
                        "-fx-background-radius: 25;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 25;"
        );

        Label heading = new Label("Welcome Back, " + driverName + "!");
        heading.setFont(Font.font("Georgia", FontWeight.BOLD, 35));
        heading.setTextFill(Color.web(TEXT));

        Label description = new Label("Deliver great food, make customers happy.");
        description.setFont(Font.font("Georgia", 19));
        description.setTextFill(Color.web(MUTED));

        HBox statusArea = new HBox(12);
        statusArea.setAlignment(Pos.CENTER_LEFT);

        statusDot = new Label("●");
        statusDot.setFont(Font.font(18));
        statusDot.setTextFill(Color.web(driverStatus.equals("Available") ? GREEN : RED));

        statusLabel = new Label("Status: " + driverStatus);
        statusLabel.setFont(Font.font(17));
        statusLabel.setTextFill(Color.web(TEXT));

        statusButton = new Button(driverStatus + "  ▼");
        statusButton.setStyle(buttonStyle(DARK, LIGHT));
        statusButton.setOnAction(e -> setDriverStatus(driverStatus.equals("Available") ? "Busy" : "Available"));

        statusArea.getChildren().addAll(statusDot, statusLabel, statusButton);
        welcome.getChildren().addAll(heading, description, statusArea);

        return welcome;
    }

    // ================= STATISTICS =================

    private HBox createStatistics() {
        HBox row = new HBox(15);

        availableCountLabel = new Label("0");
        completedCountLabel = new Label(completedDeliveries + "\nDeliveries");
        ratingLabel = new Label(currentDriverInstance.getRating() + "\nRating");

        row.getChildren().addAll(
                statisticCard("□", "Available Deliveries", availableCountLabel),
                statisticCard("✓", "Completed Deliveries", completedCountLabel),
                statisticCard("☆", "Driver Rating", ratingLabel)
        );

        return row;
    }

    private VBox statisticCard(String icon, String title, Label valueLabel) {
        VBox card = new VBox(10);

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(30));
        iconLabel.setTextFill(Color.web(DARK));

        valueLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 29));
        valueLabel.setTextFill(Color.web(TEXT));

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font(14));
        titleLabel.setTextFill(Color.web(MUTED));

        card.getChildren().addAll(iconLabel, valueLabel, titleLabel);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle(cardStyle());

        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);

        return card;
    }

    // ================= CONFIGURATION ROW =================

    private HBox createConfigurationRow() {
        HBox row = new HBox(15);
        row.getChildren().addAll(createVehicleSection(), createDeliveryFeeSection(), createPeakHoursSection());
        return row;
    }

    // ================= VEHICLE TYPE =================

    private VBox createVehicleSection() {
        VBox card = createCard();
        Label title = sectionTitle("♧   Vehicle Type");

        vehicleGroup = new ToggleGroup();

        ToggleButton car = vehicleButton("🚗", "Car");
        ToggleButton motorcycle = vehicleButton("🏍", "Motorcycle");
        ToggleButton bicycle = vehicleButton("🚲", "Bicycle");
        ToggleButton electric = vehicleButton("⚡", "Electric Car");

        car.setSelected(true);

        HBox choices = new HBox(8, car, motorcycle, bicycle, electric);
        card.getChildren().addAll(title, choices);
        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    private ToggleButton vehicleButton(String icon, String name) {
        ToggleButton button = new ToggleButton(icon + "\n" + name);
        button.setToggleGroup(vehicleGroup);
        button.setPrefWidth(115);
        button.setPrefHeight(95);
        button.setWrapText(true);

        button.setStyle(
                "-fx-background-color: " + LIGHT + ";" +
                        "-fx-text-fill: " + TEXT + ";" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 15;" +
                        "-fx-background-radius: 15;" +
                        "-fx-font-size: 13;" +
                        "-fx-cursor: hand;"
        );

        button.setOnAction(e -> {
            if (button.isSelected()) {
                vehicleType = name;
                updateVehicleSelection();
            }
        });

        return button;
    }

    private void updateVehicleSelection() {
        for (Toggle toggle : vehicleGroup.getToggles()) {
            ToggleButton button = (ToggleButton) toggle;
            if (button.isSelected()) {
                button.setStyle(
                        "-fx-background-color: " + DARK + ";" +
                                "-fx-text-fill: " + LIGHT + ";" +
                                "-fx-border-color: " + GOLD + ";" +
                                "-fx-border-radius: 15;" +
                                "-fx-background-radius: 15;" +
                                "-fx-font-weight: bold;" +
                                "-fx-cursor: hand;"
                );
            } else {
                button.setStyle(
                        "-fx-background-color: " + LIGHT + ";" +
                                "-fx-text-fill: " + TEXT + ";" +
                                "-fx-border-color: " + BORDER + ";" +
                                "-fx-border-radius: 15;" +
                                "-fx-background-radius: 15;" +
                                "-fx-cursor: hand;"
                );
            }
        }
    }

    // ================= DELIVERY FEE =================

    private VBox createDeliveryFeeSection() {
        VBox card = createCard();
        Label title = sectionTitle("♙   Delivery Fee");

        Label base = new Label("$2.50 Base Fee");
        base.setFont(Font.font("Georgia", FontWeight.BOLD, 19));
        base.setTextFill(Color.web(TEXT));

        Label perKm = new Label("+ $1.00 / km");
        perKm.setFont(Font.font("Georgia", FontWeight.BOLD, 19));
        perKm.setTextFill(Color.web(TEXT));

        HBox priceRow = new HBox(15, base, perKm);
        priceRow.setAlignment(Pos.CENTER);

        distanceField = new TextField("3.2");
        distanceField.setPromptText("Enter distance in km");
        distanceField.setMaxWidth(130);
        distanceField.setStyle(fieldStyle());

        Label km = new Label("Distance (KM):");
        km.setTextFill(Color.web(TEXT));

        Button calculate = new Button("Calculate");
        calculate.setStyle(buttonStyle(DARK, LIGHT));
        calculate.setOnAction(e -> calculateDeliveryFee());

        HBox inputRow = new HBox(8, km, distanceField, calculate);
        inputRow.setAlignment(Pos.CENTER);

        totalFeeLabel = new Label("Total: $5.70");
        totalFeeLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        totalFeeLabel.setTextFill(Color.web(DARK));

        feeLabel = new Label("Base: $2.50 + Distance: $3.20");
        feeLabel.setTextFill(Color.web(MUTED));

        card.getChildren().addAll(title, priceRow, inputRow, totalFeeLabel, feeLabel);
        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    private void calculateDeliveryFee() {
        try {
            double distance = Double.parseDouble(distanceField.getText());
            if (distance < 0) {
                throw new NumberFormatException();
            }

            double total = BASE_FEE + (distance * PRICE_PER_KM);
            boolean peak = isPeakHour();

            if (peak) {
                total += total * PEAK_PERCENTAGE;
            }

            totalFeeLabel.setText(String.format("Total: $%.2f", total));
            feeLabel.setText(String.format("Base: $%.2f + Distance: $%.2f%s",
                    BASE_FEE, distance * PRICE_PER_KM, peak ? " + 30% Peak Charge" : ""));

        } catch (NumberFormatException ex) {
            showMessage("Invalid Distance", "Please enter a valid distance greater than or equal to zero.");
        }
    }

    // ================= PEAK HOURS =================

    private VBox createPeakHoursSection() {
        VBox card = createCard();
        Label title = sectionTitle("◷   Peak Hours");

        Label hours = new Label("6 PM - 9 PM");
        hours.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        hours.setTextFill(Color.web(TEXT));

        peakLabel = new Label();
        peakLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        peakLabel.setTextFill(Color.web(RED));
        peakLabel.setPadding(new Insets(8, 20, 8, 20));
        peakLabel.setStyle("-fx-background-color: #f2c5b8; -fx-background-radius: 20;");

        Label description = new Label("Higher Prices During Peak Hours");
        description.setWrapText(true);
        description.setTextFill(Color.web(MUTED));

        card.getChildren().addAll(title, hours, peakLabel, description);
        HBox.setHgrow(card, Priority.ALWAYS);
        updatePeakLabel();

        return card;
    }

    private boolean isPeakHour() {
        LocalTime now = LocalTime.now();
        return !now.isBefore(LocalTime.of(18, 0)) && now.isBefore(LocalTime.of(21, 0));
    }

    private void updatePeakLabel() {
        if (peakLabel == null) return;
        if (isPeakHour()) {
            peakLabel.setText("+30% ACTIVE");
        } else {
            peakLabel.setText("Normal Pricing");
        }
    }

    // ================= ORDER TYPES + DRIVER STATUS =================

    private HBox createOrderTypeAndStatusRow() {
        HBox row = new HBox(15);
        row.getChildren().addAll(createOrderTypeSection(), createDriverStatusSection(), createTodayStats());
        return row;
    }

    // ================= ORDER TYPES =================

    private VBox createOrderTypeSection() {
        VBox card = createCard();
        Label title = sectionTitle("▤   Order Types");

        orderTypeGroup = new ToggleGroup();

        ToggleButton express = orderTypeButton("⚡", "Express", "(30 min)");
        ToggleButton regular = orderTypeButton("▦", "Regular", "(1–2 hrs)");
        ToggleButton scheduled = orderTypeButton("◷", "Scheduled", "(Book Time)");

        express.setSelected(true);

        HBox choices = new HBox(8, express, regular, scheduled);
        card.getChildren().addAll(title, choices);
        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    private ToggleButton orderTypeButton(String icon, String name, String description) {
        ToggleButton button = new ToggleButton(icon + "\n" + name + "\n" + description);
        button.setToggleGroup(orderTypeGroup);
        button.setPrefSize(120, 105);
        button.setWrapText(true);

        button.setStyle(
                "-fx-background-color: " + LIGHT + ";" +
                        "-fx-text-fill: " + TEXT + ";" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 15;" +
                        "-fx-background-radius: 15;" +
                        "-fx-font-size: 13;" +
                        "-fx-cursor: hand;"
        );

        button.setOnAction(e -> {
            if (button.isSelected()) {
                updateOrderTypeSelection();
                if (name.equals("Scheduled")) {
                    showScheduleDialog();
                }
            }
        });

        return button;
    }

    private void updateOrderTypeSelection() {
        for (Toggle toggle : orderTypeGroup.getToggles()) {
            ToggleButton button = (ToggleButton) toggle;
            if (button.isSelected()) {
                button.setStyle(
                        "-fx-background-color: " + DARK + ";" +
                                "-fx-text-fill: " + LIGHT + ";" +
                                "-fx-border-color: " + GOLD + ";" +
                                "-fx-border-radius: 15;" +
                                "-fx-background-radius: 15;" +
                                "-fx-cursor: hand;"
                );
            } else {
                button.setStyle(
                        "-fx-background-color: " + LIGHT + ";" +
                                "-fx-text-fill: " + TEXT + ";" +
                                "-fx-border-color: " + BORDER + ";" +
                                "-fx-border-radius: 15;" +
                                "-fx-background-radius: 15;" +
                                "-fx-cursor: hand;"
                );
            }
        }
    }

    private void showScheduleDialog() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Schedule Delivery");
        dialog.setHeaderText("Choose your scheduled delivery time");

        DatePicker datePicker = new DatePicker();
        ComboBox<String> timePicker = new ComboBox<>();

        for (int hour = 8; hour <= 22; hour++) {
            timePicker.getItems().add(String.format("%02d:00", hour));
        }
        timePicker.setValue("18:00");

        VBox content = new VBox(12, new Label("Delivery Date:"), datePicker, new Label("Delivery Time:"), timePicker);
        content.setPadding(new Insets(15));
        dialog.getDialogPane().setContent(content);

        ButtonType confirm = new ButtonType("Confirm", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirm, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == confirm && datePicker.getValue() != null) {
                return datePicker.getValue() + " " + timePicker.getValue();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(value -> showMessage("Scheduled", "Delivery scheduled for: " + value));
    }

    // ================= DRIVER STATUS =================

    private VBox createDriverStatusSection() {
        VBox card = createCard();
        Label title = sectionTitle("✓   Driver Availability");

        availableButton = new Button("✓  Set as Available");
        availableButton.setMaxWidth(Double.MAX_VALUE);
        availableButton.setStyle(buttonStyle(DARK, LIGHT));
        availableButton.setOnAction(e -> setDriverStatus("Available"));

        busyButton = new Button("Ⅱ  Set as Busy");
        busyButton.setMaxWidth(Double.MAX_VALUE);
        busyButton.setStyle(
                "-fx-background-color: #ead5c1;" +
                        "-fx-text-fill: " + DARK + ";" +
                        "-fx-border-color: " + GOLD + ";" +
                        "-fx-border-radius: 15;" +
                        "-fx-background-radius: 15;" +
                        "-fx-font-size: 15;" +
                        "-fx-padding: 15;" +
                        "-fx-cursor: hand;"
        );
        busyButton.setOnAction(e -> setDriverStatus("Busy"));

        Label info = new Label("Choose whether you can receive new delivery requests.");
        info.setWrapText(true);
        info.setTextFill(Color.web(MUTED));

        card.getChildren().addAll(title, availableButton, busyButton, info);
        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    private void setDriverStatus(String status) {
        driverStatus = status;

        // ربط حالة السائق الحقيقية في الكائن المتصل بـ AuthService لكي ينعكس عند المدير فوراً
        boolean isAvailable = "Available".equals(status);
        if (currentDriverInstance != null) {
            currentDriverInstance.setAvailable(isAvailable);
        }

        if (statusLabel != null) statusLabel.setText("Status: " + status);
        if (statusButton != null) statusButton.setText(status + "  ▼");
        if (statusDot != null) statusDot.setTextFill(Color.web(isAvailable ? GREEN : RED));
        if (availableButton != null) availableButton.setDisable(isAvailable);
        if (busyButton != null) busyButton.setDisable(!isAvailable);

        refreshDashboard();
    }

    // ================= TODAY'S STATS =================

    private VBox createTodayStats() {
        VBox card = createCard();
        Label title = sectionTitle("▥   Today's Stats");

        completedCountLabel = new Label(completedDeliveries + "\nDeliveries");
        ratingLabel = new Label(currentDriverInstance.getRating() + "\nRating");
        Label online = new Label("5h 45m\nOnline");

        HBox stats = new HBox(15, completedCountLabel, ratingLabel, online);
        stats.setAlignment(Pos.CENTER);

        for (javafx.scene.Node node : stats.getChildren()) {
            Label label = (Label) node;
            label.setFont(Font.font("Georgia", 17));
            label.setTextFill(Color.web(TEXT));
            label.setAlignment(Pos.CENTER);
            label.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(label, Priority.ALWAYS);
        }

        card.getChildren().addAll(title, stats);
        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // ================= DELIVERIES SECTION =================

    private HBox createDeliveriesSection() {
        HBox row = new HBox(15);
        row.getChildren().addAll(createAvailableOrdersSection(), createCurrentOrdersSection());
        return row;
    }

    // ================= AVAILABLE DELIVERIES =================

    private VBox createAvailableOrdersSection() {
        VBox card = createCard();
        HBox heading = new HBox();

        Label title = sectionTitle("♧   Available Deliveries");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refresh = new Button("⟳ Refresh");
        refresh.setStyle(buttonStyle(DARK, LIGHT));
        refresh.setOnAction(e -> refreshDashboard());

        heading.getChildren().addAll(title, spacer, refresh);
        availableOrdersBox = new VBox(12);

        card.getChildren().addAll(heading, availableOrdersBox);
        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    private void refreshAvailableOrders() {
        if (availableOrdersBox == null) return;
        availableOrdersBox.getChildren().clear();

        if (availableOrders.isEmpty() || driverStatus.equals("Busy")) {
            Label empty = new Label(
                    driverStatus.equals("Busy")
                            ? "You are currently set to Busy. Change status to view orders."
                            : "No available delivery requests right now."
            );
            empty.setTextFill(Color.web(MUTED));
            empty.setPadding(new Insets(20));
            availableOrdersBox.getChildren().add(empty);
        } else {
            for (DeliveryOrder order : availableOrders) {
                availableOrdersBox.getChildren().add(createAvailableOrderCard(order));
            }
        }

        if (availableCountLabel != null) {
            availableCountLabel.setText(String.valueOf(driverStatus.equals("Busy") ? 0 : availableOrders.size()));
        }
    }

    private HBox createAvailableOrderCard(DeliveryOrder order) {
        HBox orderCard = new HBox(12);
        orderCard.setAlignment(Pos.CENTER_LEFT);
        orderCard.setPadding(new Insets(12));
        orderCard.setStyle(
                "-fx-background-color: " + LIGHT + ";" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 15;"
        );

        VBox details = new VBox(4);
        Label restLabel = new Label("Restaurant: " + order.restaurant);
        restLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 14));
        restLabel.setTextFill(Color.web(TEXT));

        Label addrLabel = new Label("Address: " + order.address);
        addrLabel.setTextFill(Color.web(MUTED));

        Label infoLabel = new Label(String.format("Distance: %.1f km | Est: %d mins | Type: %s",
                order.distance, order.minutes, order.orderType));
        infoLabel.setFont(Font.font(11));
        infoLabel.setTextFill(Color.web(DARK));

        details.getChildren().addAll(restLabel, addrLabel, infoLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button acceptBtn = new Button("Accept");
        acceptBtn.setStyle(buttonStyle(GREEN, LIGHT));
        acceptBtn.setOnAction(e -> {
            availableOrders.remove(order);
            currentOrders.add(order);
            refreshDashboard();
            showMessage("Order Accepted", "You have accepted order #" + order.id);
        });

        orderCard.getChildren().addAll(details, spacer, acceptBtn);
        return orderCard;
    }

    // ================= CURRENT DELIVERIES =================

    private VBox createCurrentOrdersSection() {
        VBox card = createCard();
        Label title = sectionTitle("📦   My Current Deliveries");

        currentOrdersBox = new VBox(12);
        card.getChildren().addAll(title, currentOrdersBox);
        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    private void refreshCurrentOrders() {
        if (currentOrdersBox == null) return;
        currentOrdersBox.getChildren().clear();

        if (currentOrders.isEmpty()) {
            Label empty = new Label("No active deliveries in progress.");
            empty.setTextFill(Color.web(MUTED));
            empty.setPadding(new Insets(20));
            currentOrdersBox.getChildren().add(empty);
        } else {
            for (DeliveryOrder order : currentOrders) {
                currentOrdersBox.getChildren().add(createCurrentOrderCard(order));
            }
        }
    }

    private HBox createCurrentOrderCard(DeliveryOrder order) {
        HBox orderCard = new HBox(12);
        orderCard.setAlignment(Pos.CENTER_LEFT);
        orderCard.setPadding(new Insets(12));
        orderCard.setStyle(
                "-fx-background-color: #f7e5d2;" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: " + GOLD + ";" +
                        "-fx-border-radius: 15;"
        );

        VBox details = new VBox(4);
        Label restLabel = new Label("Active Order #" + order.id + " - " + order.restaurant);
        restLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 14));
        restLabel.setTextFill(Color.web(TEXT));

        Label addrLabel = new Label("To: " + order.address);
        addrLabel.setTextFill(Color.web(MUTED));

        details.getChildren().addAll(restLabel, addrLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button deliverBtn = new Button("Mark Delivered");
        deliverBtn.setStyle(buttonStyle(DARK, LIGHT));
        deliverBtn.setOnAction(e -> {
            currentOrders.remove(order);
            completedDeliveries++;

            double randomCustomerRating = 4.0 + Math.random();
            currentDriverInstance.addRating(randomCustomerRating);

            refreshDashboard();
            showMessage("Delivered", "Order #" + order.id + " marked as delivered! Customer rated you: " + String.format("%.1f", randomCustomerRating) + "★");
        });

        orderCard.getChildren().addAll(details, spacer, deliverBtn);
        return orderCard;
    }

    // ================= DASHBOARD REFRESH =================

    private void refreshDashboard() {
        if (availableCountLabel != null) {
            availableCountLabel.setText(String.valueOf(driverStatus.equals("Busy") ? 0 : availableOrders.size()));
        }

        if (completedCountLabel != null) {
            completedCountLabel.setText(completedDeliveries + "\nDeliveries");
        }

        if (ratingLabel != null) {
            ratingLabel.setText(currentDriverInstance.getRating() + "\nRating");
        }

        refreshAvailableOrders();
        refreshCurrentOrders();
        updatePeakLabel();
    }

    // ================= GENERAL DESIGN HELPERS =================

    private VBox createCard() {
        VBox card = new VBox(15);
        card.setPadding(new Insets(18));
        card.setStyle(cardStyle());
        return card;
    }

    private String cardStyle() {
        return
                "-fx-background-color: " + LIGHT + ";" +
                        "-fx-background-radius: 22;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 22;";
    }

    private Label sectionTitle(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Georgia", FontWeight.BOLD, 19));
        label.setTextFill(Color.web(TEXT));
        return label;
    }

    private String buttonStyle(String background, String foreground) {
        return
                "-fx-background-color: " + background + ";" +
                        "-fx-text-fill: " + foreground + ";" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-font-size: 14;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 12 18 12 18;" +
                        "-fx-cursor: hand;";
    }

    private String fieldStyle() {
        return
                "-fx-background-color: #fffaf4;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;" +
                        "-fx-padding: 9;";
    }

    private void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // ================= DELIVERY ORDER CLASS =================

    private static class DeliveryOrder {
        int id;
        String restaurant;
        String address;
        double distance;
        int minutes;
        String orderType;

        DeliveryOrder(int id, String restaurant, String address, double distance, int minutes, String orderType) {
            this.id = id;
            this.restaurant = restaurant;
            this.address = address;
            this.distance = distance;
            this.minutes = minutes;
            this.orderType = orderType;
        }
    }
}