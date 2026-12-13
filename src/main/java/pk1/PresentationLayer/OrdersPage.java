package pk1.PresentationLayer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import pk1.DomainLayer.*;
import pk1.DomainLayer.MenuItem;
import pk1.ServiceLayer.OrderService;
import pk1.ServiceLayer.PaymentService;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class OrdersPage {

    private static final String DARK = "#3b302a";
    private static final String CREAM = "#d6ccc2";
    private static final String LIGHT = "#eae0d5";
    private static final String WHITE = "#fff8f0";
    private static final String TEXT = "#2c221e";
    private static final String MUTED = "#6e615b";
    private static final String BORDER = "#b5a89e";

    private final OrderService pricingService = new OrderService();
    private ComboBox<String> pricingBox;
    private ComboBox<String> orderTypeBox;
    private DatePicker scheduledDate;
    private TextField scheduledTime;
    private VBox scheduleRow;
    private Label adjustmentLabel;
    private TextField distanceField;

    private static final Map<String, CartItem> cart =
            new LinkedHashMap<>();

    private static int totalOrders = 0;
    private static int orderNumber = 102;

    private static OrdersPage currentPage;
    private static Runnable backToMeals;

    private VBox itemsContainer;

    private Label subtotalLabel;
    private Label deliveryLabel;
    private Label totalLabel;
    private Label itemCountLabel;
    private Label statusLabel;

    private Button createOrderButton;
    private Button cancelButton;

    private Order currentOrder;
    private boolean orderCreated = false;
    private String orderStatus = "Pending";
    private int currentOrderNumber = -1;

    // ==============================================
    // PUBLIC METHODS
    // ==============================================

    public static int getOrderCount() {
        return totalOrders;
    }

    public static void setBackToMealsAction(Runnable action) {
        backToMeals = action;
    }

    // ==============================================
    // RESTAURANT VALIDATION
    // ==============================================

    private static boolean hasValidRestaurant(String restaurantName) {
        return restaurantName != null
                && !restaurantName.trim().isEmpty()
                && ManagerDashboard.restaurantStatuses
                .containsKey(restaurantName);
    }

    private static boolean checkRestaurantOpen(String restaurantName) {

        if (!hasValidRestaurant(restaurantName)) {
            showStaticMessage(
                    "Restaurant Required",
                    "Please select a valid restaurant before ordering."
            );
            return false;
        }

        if (!ManagerDashboard.isRestaurantOpen(restaurantName)) {
            showStaticMessage(
                    "Restaurant Closed",
                    restaurantName + " is currently closed.\n"
                            + "You cannot order from this restaurant."
            );
            return false;
        }

        return true;
    }

    private static String getCartRestaurant() {

        if (cart.isEmpty()) {
            return null;
        }

        return cart.values()
                .iterator()
                .next()
                .restaurantName;
    }

    private static boolean isCartRestaurantOpen() {

        if (cart.isEmpty()) {
            return false;
        }

        String restaurantName = getCartRestaurant();

        return hasValidRestaurant(restaurantName)
                && ManagerDashboard.isRestaurantOpen(restaurantName);
    }

    // ==============================================
    // ADD MEAL
    // ==============================================

    // Keep old method for compatibility.
    public static void addMeal(
            String name,
            double price,
            String imageFile) {

        addMeal(
                name,
                price,
                imageFile,
                null
        );
    }

    // New method: restaurant is required.
    public static void addMeal(
            String name,
            double price,
            String imageFile,
            String restaurantName) {

        if (name == null
                || name.trim().isEmpty()
                || price <= 0) {

            showStaticMessage(
                    "Invalid Meal",
                    "The selected meal has invalid information."
            );

            return;
        }

        if (!checkRestaurantOpen(restaurantName)) {
            return;
        }

        // Prevent mixing meals from different restaurants.
        String existingRestaurant = getCartRestaurant();

        if (existingRestaurant != null
                && !existingRestaurant.equals(restaurantName)) {

            showStaticMessage(
                    "Different Restaurant",
                    "Your cart already contains meals from "
                            + existingRestaurant + ".\n\n"
                            + "Please complete or clear that cart "
                            + "before ordering from "
                            + restaurantName + "."
            );

            return;
        }

        String key = createCartKey(
                restaurantName,
                name
        );

        CartItem item = cart.get(key);

        if (item == null) {

            cart.put(
                    key,
                    new CartItem(
                            name,
                            price,
                            imageFile,
                            1,
                            restaurantName
                    )
            );

        } else {

            item.quantity++;
        }

        refreshCurrentPage();
    }

    // Keep old Dashboard integration method.
    public static void addOrderItem(
            String name,
            String price) {

        double amount;

        try {

            amount = Double.parseDouble(
                    price.replace("$", "").trim()
            );

        } catch (Exception ex) {

            showStaticMessage(
                    "Invalid Price",
                    "The meal price is invalid."
            );

            return;
        }

        addMeal(
                name,
                amount,
                "icecream.png",
                null
        );
    }

    // New Dashboard integration method.
    public static void addOrderItem(
            String name,
            String price,
            String restaurantName) {

        double amount;

        try {

            amount = Double.parseDouble(
                    price.replace("$", "").trim()
            );

        } catch (Exception ex) {

            showStaticMessage(
                    "Invalid Price",
                    "The meal price is invalid."
            );

            return;
        }

        addMeal(
                name,
                amount,
                "icecream.png",
                restaurantName
        );
    }

    private static String createCartKey(
            String restaurantName,
            String mealName) {

        return restaurantName + "::" + mealName;
    }

    private static void refreshCurrentPage() {

        if (currentPage != null) {
            currentPage.refresh();
        }
    }

    private static void showStaticMessage(
            String title,
            String message) {

        Alert alert = new Alert(
                Alert.AlertType.WARNING
        );

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        StyledAlert.style(alert);
        alert.showAndWait();
    }

    // ==============================================
    // SHOW INSIDE DASHBOARD
    // ==============================================

    public static Parent createView() {

        OrdersPage page = new OrdersPage();

        currentPage = page;

        VBox root = page.buildPage();

        page.refresh();

        return root;
    }

    // ==============================================
    // MAIN PAGE
    // ==============================================

    private VBox buildPage() {

        VBox root = new VBox(7);

        root.setPadding(new Insets(8));
        root.setPrefSize(760, 445);
        root.setMinSize(0, 0);

        root.setMaxSize(
                Double.MAX_VALUE,
                Double.MAX_VALUE
        );

        root.setStyle(
                "-fx-background-color: " + LIGHT + ";"
        );

        HBox heading = new HBox(8);
        heading.setAlignment(Pos.CENTER_LEFT);

        Label icon = new Label("◉");

        icon.setStyle(
                "-fx-font-size: 23px;"
                        + "-fx-text-fill: " + DARK + ";"
        );

        VBox headingText = new VBox(1);

        Label title = new Label("My Orders");

        title.setFont(
                Font.font("Serif", 23)
        );

        title.setTextFill(
                Color.web(DARK)
        );

        Label subtitle = new Label(
                "Your selected meals and order summary"
        );

        subtitle.setFont(Font.font(10));
        subtitle.setTextFill(Color.web(TEXT));

        headingText.getChildren().addAll(
                title,
                subtitle
        );

        heading.getChildren().addAll(
                icon,
                headingText
        );

        HBox main = new HBox(9);

        main.setAlignment(Pos.TOP_CENTER);
        main.setMinHeight(0);

        VBox.setVgrow(
                main,
                Priority.ALWAYS
        );

        VBox left = createItemsSection();
        VBox rightContent = createRightSection();
        ScrollPane right = new ScrollPane(rightContent);
        right.setFitToWidth(true);
        right.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        right.setStyle("-fx-background: " + LIGHT + "; -fx-background-color: transparent;");

        HBox.setHgrow(
                left,
                Priority.ALWAYS
        );

        left.setMinWidth(0);
        left.setPrefWidth(490);

        right.setPrefWidth(215);
        right.setMinWidth(215);
        right.setMaxWidth(215);

        main.getChildren().addAll(
                left,
                right
        );

        HBox status = createOrderStatus();

        root.getChildren().addAll(
                heading,
                main,
                status
        );

        return root;
    }

    // ==============================================
    // ITEMS SECTION
    // ==============================================

    private VBox createItemsSection() {

        VBox section = new VBox(6);

        section.setPadding(new Insets(9));
        section.setMinWidth(0);

        section.setStyle(
                "-fx-background-color: " + WHITE + ";"
                        + "-fx-background-radius: 15;"
                        + "-fx-border-color: " + BORDER + ";"
                        + "-fx-border-radius: 15;"
        );

        HBox titleRow = new HBox();

        titleRow.setAlignment(
                Pos.CENTER_LEFT
        );

        Label title = new Label("▣  Your Order");

        title.setFont(
                Font.font("Serif", 16)
        );

        title.setTextFill(
                Color.web(DARK)
        );

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        itemCountLabel = new Label("0 ITEMS");

        itemCountLabel.setStyle(
                "-fx-background-color: " + CREAM + ";"
                        + "-fx-text-fill: " + DARK + ";"
                        + "-fx-padding: 5 8 5 8;"
                        + "-fx-background-radius: 15;"
                        + "-fx-font-size: 9px;"
                        + "-fx-font-weight: bold;"
        );

        titleRow.getChildren().addAll(
                title,
                spacer,
                itemCountLabel
        );

        Separator separator = new Separator();

        itemsContainer = new VBox(3);

        itemsContainer.setFillWidth(true);
        itemsContainer.setMinHeight(0);

        ScrollPane itemsScroll = new ScrollPane(
                itemsContainer
        );

        itemsScroll.setFitToWidth(true);

        itemsScroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        itemsScroll.setStyle(
                "-fx-background: " + WHITE + ";"
                        + "-fx-background-color: transparent;"
                        + "-fx-border-color: transparent;"
        );

        VBox.setVgrow(
                itemsScroll,
                Priority.ALWAYS
        );

        Button addMore = new Button(
                "+   Add More Items"
        );

        addMore.setPrefHeight(29);
        addMore.setMinWidth(145);
        addMore.setMaxWidth(160);

        addMore.setStyle(
                "-fx-background-color: transparent;"
                        + "-fx-border-color: " + DARK + ";"
                        + "-fx-border-radius: 22;"
                        + "-fx-background-radius: 22;"
                        + "-fx-text-fill: " + DARK + ";"
                        + "-fx-font-family: 'Serif';"
                        + "-fx-font-size: 11px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-cursor: hand;"
        );

        addMore.setOnAction(e -> {

            if (backToMeals != null) {

                backToMeals.run();

            } else {

                showMessage(
                        "Meals",
                        "The meals page is not connected yet."
                );
            }
        });

        section.getChildren().addAll(
                titleRow,
                separator,
                itemsScroll,
                addMore
        );

        return section;
    }

    // ==============================================
    // MEAL CARD
    // ==============================================

    private HBox createMealCard(CartItem item) {

        HBox card = new HBox(7);

        card.setAlignment(
                Pos.CENTER_LEFT
        );

        card.setPadding(
                new Insets(4, 3, 4, 3)
        );

        card.setStyle(
                "-fx-border-color: transparent transparent "
                        + BORDER + " transparent;"
        );

        ImageView image = new ImageView();

        image.setFitWidth(48);
        image.setFitHeight(45);
        image.setPreserveRatio(false);
        image.setSmooth(true);

        try {

            if (item.imageFile != null) {

                URL resourceUrl = getClass()
                        .getResource("/" + item.imageFile);

                if (resourceUrl != null) {

                    image.setImage(
                            new Image(
                                    resourceUrl.toExternalForm()
                            )
                    );
                }
            }

        } catch (Exception ignored) {
        }

        StackPane imageBox = new StackPane(
                image
        );

        imageBox.setMinSize(48, 45);
        imageBox.setMaxSize(48, 45);

        imageBox.setStyle(
                "-fx-background-color: " + CREAM + ";"
                        + "-fx-background-radius: 9;"
        );

        VBox details = new VBox(2);

        details.setAlignment(
                Pos.CENTER_LEFT
        );

        Label name = new Label(item.name);

        name.setFont(
                Font.font("Serif", 12)
        );

        name.setTextFill(
                Color.web(DARK)
        );

        name.setWrapText(true);
        name.setMaxWidth(130);

        Label restaurantLabel = new Label(
                item.restaurantName
        );

        restaurantLabel.setFont(
                Font.font(9)
        );

        restaurantLabel.setTextFill(
                Color.web(MUTED)
        );

        Label price = new Label(
                String.format(
                        Locale.US,
                        "$%.2f",
                        item.price
                )
        );

        price.setFont(Font.font(10));
        price.setTextFill(Color.web(TEXT));

        Label lineTotal = new Label(
                String.format(
                        Locale.US,
                        "$%.2f",
                        item.price * item.quantity
                )
        );

        lineTotal.setFont(
                Font.font("Serif", 11)
        );

        lineTotal.setTextFill(
                Color.web(DARK)
        );

        details.getChildren().addAll(
                name,
                restaurantLabel,
                price,
                lineTotal
        );

        HBox.setHgrow(
                details,
                Priority.ALWAYS
        );

        HBox controls = new HBox(4);

        controls.setAlignment(
                Pos.CENTER
        );

        Button minus = quantityButton("-");

        Label quantity = new Label(
                String.valueOf(item.quantity)
        );

        quantity.setFont(
                Font.font(12)
        );

        quantity.setTextFill(
                Color.web(DARK)
        );

        quantity.setMinWidth(18);

        quantity.setAlignment(
                Pos.CENTER
        );

        Button plus = quantityButton("+");

        minus.setOnAction(e -> {

            if (item.quantity > 1) {

                item.quantity--;

            } else {

                cart.remove(
                        createCartKey(
                                item.restaurantName,
                                item.name
                        )
                );
            }

            refresh();
        });

        plus.setOnAction(e -> {

            if (!checkRestaurantOpen(
                    item.restaurantName)) {

                refresh();
                return;
            }

            item.quantity++;

            refresh();
        });

        controls.getChildren().addAll(
                minus,
                quantity,
                plus
        );

        Button remove = new Button("✕");

        remove.setFont(
                Font.font(11)
        );

        remove.setStyle(
                "-fx-background-color: " + CREAM + ";"
                        + "-fx-text-fill: " + DARK + ";"
                        + "-fx-background-radius: 50%;"
                        + "-fx-min-width: 25px;"
                        + "-fx-min-height: 25px;"
                        + "-fx-pref-width: 25px;"
                        + "-fx-pref-height: 25px;"
                        + "-fx-cursor: hand;"
        );

        remove.setOnAction(e -> {

            cart.remove(
                    createCartKey(
                            item.restaurantName,
                            item.name
                    )
            );

            refresh();
        });

        card.getChildren().addAll(
                imageBox,
                details,
                controls,
                remove
        );

        return card;
    }

    private Button quantityButton(String text) {

        Button button = new Button(text);

        button.setMinSize(30, 30);
        button.setPrefSize(30, 30);
        button.setMaxSize(30, 30);

        button.setAlignment(
                Pos.CENTER
        );

        button.setPadding(
                Insets.EMPTY
        );

        button.setFont(
                Font.font("Arial", 18)
        );

        button.setStyle(
                "-fx-background-color: " + DARK + ";"
                        + "-fx-text-fill: " + WHITE + ";"
                        + "-fx-background-radius: 50%;"
                        + "-fx-border-radius: 50%;"
                        + "-fx-font-family: 'Arial';"
                        + "-fx-font-size: 18px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-padding: 0;"
                        + "-fx-alignment: center;"
                        + "-fx-cursor: hand;"
        );

        return button;
    }

    // ==============================================
    // RIGHT SECTION
    // ==============================================

    private VBox createRightSection() {

        VBox right = new VBox(8);

        right.setMinWidth(0);

        VBox summary = createSummarySection();
        VBox policy = createPolicySection();

        right.getChildren().addAll(
                summary,
                policy
        );

        return right;
    }

    // ==============================================
    // ORDER SUMMARY
    // ==============================================

    private VBox createSummarySection() {

        VBox summary = new VBox(7);

        summary.setPadding(
                new Insets(10)
        );

        summary.setStyle(
                "-fx-background-color: " + WHITE + ";"
                        + "-fx-background-radius: 15;"
                        + "-fx-border-color: " + BORDER + ";"
                        + "-fx-border-radius: 15;"
        );

        Label title = new Label(
                "▤  Order Summary"
        );

        title.setFont(
                Font.font("Serif", 16)
        );

        title.setTextFill(
                Color.web(DARK)
        );

        subtotalLabel = new Label("$0.00");
        deliveryLabel = new Label("$0.00");
        totalLabel = new Label("$0.00");

        distanceField = new TextField("1");
        distanceField.setPromptText("Distance in km");
        distanceField.setPrefWidth(75);
        HBox distanceRow = new HBox(5, new Label("Distance (km)"), distanceField);
        distanceRow.setAlignment(Pos.CENTER_LEFT);
        distanceField.textProperty().addListener((obs, oldValue, newValue) -> refresh());

        pricingBox = new ComboBox<>();
        pricingBox.getItems().addAll("Normal", "Peak Hour", "Express", "Promotional");
        pricingBox.setValue("Normal");
        pricingBox.setMaxWidth(Double.MAX_VALUE);
        pricingBox.setStyle("-fx-font-size: 10px;");
        Label pricingTitle = new Label("Pricing Type");
        pricingTitle.setFont(Font.font(10));
        VBox pricingRow = new VBox(2, pricingTitle, pricingBox);
        orderTypeBox = new ComboBox<>();
        orderTypeBox.getItems().addAll("Standard", "Express", "Scheduled");
        orderTypeBox.setValue("Standard");
        orderTypeBox.setMaxWidth(Double.MAX_VALUE);
        VBox orderTypeRow = new VBox(2, new Label("Order Type"), orderTypeBox);
        scheduledDate = new DatePicker(LocalDate.now().plusDays(1));
        scheduledDate.setEditable(false);
        scheduledDate.setMaxWidth(Double.MAX_VALUE);
        scheduledTime = new TextField("12:00");
        scheduledTime.setPromptText("HH:mm (24-hour)");
        scheduleRow = new VBox(4, new Label("Delivery Date"), scheduledDate,
                new Label("Delivery Time (HH:mm)"), scheduledTime);
        scheduleRow.setVisible(false);
        scheduleRow.setManaged(false);
        orderTypeBox.setOnAction(e -> {
            boolean scheduled = "Scheduled".equals(orderTypeBox.getValue());
            scheduleRow.setVisible(scheduled);
            scheduleRow.setManaged(scheduled);
            refresh();
        });
        scheduledDate.valueProperty().addListener((obs, oldValue, newValue) -> refresh());
        scheduledTime.textProperty().addListener((obs, oldValue, newValue) -> refresh());
        adjustmentLabel = new Label("$0.00");
        HBox adjustmentRow = priceRow("Pricing adjustment", adjustmentLabel);
        pricingBox.setOnAction(e -> refresh());

        HBox itemsRow = priceRow(
                "Items",
                subtotalLabel
        );

        HBox deliveryRow = priceRow(
                "Delivery cost",
                deliveryLabel
        );

        Separator separator = new Separator();

        HBox totalRow = new HBox();

        totalRow.setAlignment(
                Pos.CENTER_LEFT
        );

        totalRow.setPadding(
                new Insets(7)
        );

        totalRow.setStyle(
                "-fx-background-color: " + CREAM + ";"
                        + "-fx-background-radius: 10;"
        );

        Label totalTitle = new Label(
                "▣  Total"
        );

        totalTitle.setFont(
                Font.font("Serif", 15)
        );

        totalTitle.setTextFill(
                Color.web(DARK)
        );

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        totalLabel.setFont(
                Font.font("Serif", 16)
        );

        totalLabel.setTextFill(
                Color.web(DARK)
        );

        totalRow.getChildren().addAll(
                totalTitle,
                spacer,
                totalLabel
        );

        createOrderButton = new Button(
                "🛒  Create New Order   →"
        );

        createOrderButton.setMaxWidth(
                Double.MAX_VALUE
        );

        createOrderButton.setPrefHeight(34);
        createOrderButton.setMinHeight(34);

        createOrderButton.setStyle(
                "-fx-background-color: " + DARK + ";"
                        + "-fx-text-fill: " + WHITE + ";"
                        + "-fx-font-family: 'Serif';"
                        + "-fx-font-size: 10px;"
                        + "-fx-background-radius: 22;"
                        + "-fx-cursor: hand;"
        );

        createOrderButton.setOnAction(
                e -> createOrder()
        );

        summary.getChildren().addAll(
                title,
                itemsRow,
                distanceRow,
                orderTypeRow,
                scheduleRow,
                pricingRow,
                deliveryRow,
                adjustmentRow,
                separator,
                totalRow,
                createOrderButton
        );

        return summary;
    }

    private HBox priceRow(
            String title,
            Label value) {

        HBox row = new HBox();

        row.setAlignment(
                Pos.CENTER_LEFT
        );

        Label label = new Label(title);

        label.setFont(Font.font(10));
        label.setTextFill(Color.web(TEXT));

        value.setFont(Font.font(11));
        value.setTextFill(Color.web(DARK));

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        row.getChildren().addAll(
                label,
                spacer,
                value
        );

        return row;
    }

    // ==============================================
    // DELIVERY POLICY
    // ==============================================

    private VBox createPolicySection() {

        VBox policy = new VBox(6);

        policy.setPadding(
                new Insets(10)
        );

        policy.setStyle(
                "-fx-background-color: " + LIGHT + ";"
                        + "-fx-background-radius: 15;"
                        + "-fx-border-color: " + BORDER + ";"
                        + "-fx-border-radius: 15;"
        );

        Label title = new Label(
                "🚚  Delivery Policy"
        );

        title.setFont(
                Font.font("Serif", 14)
        );

        title.setTextFill(
                Color.web(DARK)
        );

        Label fee = new Label(
                "●   Delivery Fee: $2.50 + $1.50/km"
        );

        Label time = new Label(
                "●   Estimated Time: 25 – 40 mins"
        );

        Label free = new Label(
                "●   Free delivery on orders $30+"
        );

        for (Label label : new Label[]{
                fee,
                time,
                free
        }) {

            label.setFont(Font.font(9));
            label.setTextFill(Color.web(TEXT));
            label.setWrapText(true);
        }

        policy.getChildren().addAll(
                title,
                fee,
                time,
                free
        );

        return policy;
    }

    // ==============================================
    // CURRENT ORDER STATUS
    // ==============================================

    private HBox createOrderStatus() {

        HBox box = new HBox(8);

        box.setAlignment(
                Pos.CENTER_LEFT
        );

        box.setPadding(
                new Insets(6, 9, 6, 9)
        );

        box.setMinHeight(53);
        box.setPrefHeight(53);
        box.setMaxHeight(53);

        box.setStyle(
                "-fx-background-color: " + WHITE + ";"
                        + "-fx-background-radius: 14;"
                        + "-fx-border-color: " + BORDER + ";"
                        + "-fx-border-radius: 14;"
        );

        Label deliveryIcon = new Label("♧");

        deliveryIcon.setFont(
                Font.font("Serif", 19)
        );

        deliveryIcon.setTextFill(
                Color.web(WHITE)
        );

        deliveryIcon.setAlignment(
                Pos.CENTER
        );

        deliveryIcon.setMinSize(35, 35);
        deliveryIcon.setMaxSize(35, 35);

        deliveryIcon.setStyle(
                "-fx-background-color: " + DARK + ";"
                        + "-fx-background-radius: 50%;"
        );

        VBox info = new VBox(2);

        Label title = new Label(
                "Current Order"
        );

        title.setFont(
                Font.font("Serif", 13)
        );

        title.setTextFill(
                Color.web(DARK)
        );

        statusLabel = new Label(
                "No active order"
        );

        statusLabel.setFont(
                Font.font(9)
        );

        statusLabel.setTextFill(
                Color.web(MUTED)
        );

        info.getChildren().addAll(
                title,
                statusLabel
        );

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        Label progress = new Label(
                "●────●────○\n"
                        + "Preparing   Delivery   Delivered"
        );

        progress.setFont(
                Font.font(8)
        );

        progress.setTextFill(
                Color.web(DARK)
        );

        progress.setAlignment(
                Pos.CENTER
        );

        cancelButton = new Button(
                "⊘ Cancel"
        );

        cancelButton.setStyle(
                "-fx-background-color: transparent;"
                        + "-fx-border-color: #956b5d;"
                        + "-fx-border-radius: 22;"
                        + "-fx-background-radius: 22;"
                        + "-fx-text-fill: #956b5d;"
                        + "-fx-font-size: 9px;"
                        + "-fx-padding: 5 8 5 8;"
                        + "-fx-cursor: hand;"
        );

        cancelButton.setOnAction(
                e -> cancelOrder()
        );

        box.getChildren().addAll(
                deliveryIcon,
                info,
                spacer,
                progress,
                cancelButton
        );

        return box;
    }

    // ==============================================
    // DELIVERY FEE
    // ==============================================

    private String formatAdjustment(double adjustment) {
        if (Math.abs(adjustment) < 0.005) return "$0.00";
        return String.format(Locale.US, "%s$%.2f",
                adjustment < 0 ? "-" : "+", Math.abs(adjustment));
    }

    private LocalDateTime getScheduledDateTime() {
        if (!"Scheduled".equals(orderTypeBox.getValue())) return null;
        try {
            return LocalDateTime.of(scheduledDate.getValue(),
                    LocalTime.parse(scheduledTime.getText().trim()));
        } catch (RuntimeException ex) {
            return null;
        }
    }

    private boolean isScheduleValid() {
        if (!"Scheduled".equals(orderTypeBox.getValue())) return true;
        LocalDateTime time = getScheduledDateTime();
        return time != null && time.isAfter(LocalDateTime.now());
    }

    private double getDeliveryDistance() {
        try {
            double distance = Double.parseDouble(distanceField.getText().trim());
            return Double.isFinite(distance) && distance >= 0 ? distance : Double.NaN;
        } catch (NumberFormatException ex) {
            return Double.NaN;
        }
    }

    // ==============================================
    // REFRESH
    // ==============================================

    private void refresh() {

        if (itemsContainer == null) {
            return;
        }

        itemsContainer.getChildren().clear();

        int count = 0;
        double subtotal = 0;

        for (CartItem item : cart.values()) {

            itemsContainer.getChildren().add(
                    createMealCard(item)
            );

            count += item.quantity;

            subtotal +=
                    item.price * item.quantity;
        }

        if (cart.isEmpty()) {

            Label empty = new Label(
                    "Your order is empty.\n"
                            + "Add your favorite meals to get started."
            );

            empty.setFont(
                    Font.font("Serif", 12)
            );

            empty.setTextFill(
                    Color.web(MUTED)
            );

            empty.setAlignment(
                    Pos.CENTER
            );

            empty.setMaxWidth(
                    Double.MAX_VALUE
            );

            empty.setPadding(
                    new Insets(15)
            );

            itemsContainer.getChildren().add(
                    empty
            );
        }

        itemCountLabel.setText(
                String.format(
                        Locale.US,
                        "%d ITEMS",
                        count
                )
        );

        double distance = getDeliveryDistance();
        boolean validDistance = Double.isFinite(distance);
        pricingService.selectPricingStrategy(pricingBox.getValue());
        double delivery = validDistance
                ? pricingService.calculateDeliveryFee(subtotal, distance) : 0.0;
        double total = validDistance
                ? pricingService.calculateFinalPrice(subtotal, distance) : 0.0;
        if (validDistance && !cart.isEmpty() && "Express".equals(orderTypeBox.getValue())) {
            if ("Express".equals(pricingBox.getValue())) total = subtotal + delivery;
            total += 10.0;
        }
        double adjustment = total - subtotal - delivery;
        adjustmentLabel.setText(validDistance ? formatAdjustment(adjustment) : "--");

        subtotalLabel.setText(
                !validDistance ? "--" : String.format(
                        Locale.US,
                        "$%.2f",
                        subtotal
                )
        );

        deliveryLabel.setText(
                !validDistance ? "Invalid distance" : String.format(
                        Locale.US,
                        "$%.2f",
                        delivery
                )
        );

        totalLabel.setText(
                !validDistance ? "--" : String.format(
                        Locale.US,
                        "$%.2f",
                        total
                )
        );

        if (currentOrder != null) {
            orderStatus = currentOrder.getStatus().name();
            orderCreated = currentOrder.getStatus() != Order.OrderStatus.DELIVERED
                    && currentOrder.getStatus() != Order.OrderStatus.CANCELLED;
        }

        boolean restaurantOpen =
                isCartRestaurantOpen();

        createOrderButton.setDisable(
                cart.isEmpty()
                        || !validDistance
                        || !isScheduleValid()
                        || orderCreated
                        || !restaurantOpen
        );

        if (orderCreated) {

            createOrderButton.setText(
                    "Order Created ✓"
            );

        } else if (!cart.isEmpty()
                && !restaurantOpen) {

            createOrderButton.setText(
                    "Restaurant Closed"
            );

        } else {

            createOrderButton.setText(
                    "🛒  Create New Order   →"
            );
        }

        boolean canCancel =
                orderCreated
                        && orderStatus.equalsIgnoreCase("Pending");

        cancelButton.setVisible(
                canCancel
        );

        cancelButton.setManaged(
                canCancel
        );

        if (orderCreated) {

            statusLabel.setText(
                    "Order #" + currentOrderNumber
                            + "  •  Status: "
                            + orderStatus
                            + "  •  Payment: " + currentOrder.getPaymentStatus()
            );

        } else if (currentOrderNumber > 0
                && currentOrder != null && !orderCreated) {

            statusLabel.setText(
                    "Order #" + currentOrderNumber
                            + "  •  Status: " + orderStatus
            );

        } else {

            statusLabel.setText(
                    "No active order"
            );
        }
    }

    // ==============================================
    // CREATE ORDER
    // ==============================================

    private void createOrder() {

        if (cart.isEmpty()) {

            showMessage(
                    "Empty Order",
                    "Please add at least one meal "
                            + "before creating an order."
            );

            return;
        }

        if (orderCreated) {

            showMessage(
                    "Order Already Created",
                    "Your order has already been created."
            );

            return;
        }

        String restaurantName =
                getCartRestaurant();

        // Final check at the moment of checkout.
        if (!checkRestaurantOpen(restaurantName)) {

            refresh();
            return;
        }

        double subtotal = 0.0;
        int itemCount = 0;

        for (CartItem item : cart.values()) {

            if (item.quantity <= 0
                    || item.price <= 0
                    || item.name == null
                    || item.name.trim().isEmpty()) {

                showMessage(
                        "Invalid Order",
                        "One or more items have invalid information."
                );

                return;
            }

            // All items must belong to the same restaurant.
            if (!restaurantName.equals(
                    item.restaurantName)) {

                showMessage(
                        "Different Restaurants",
                        "An order can only contain meals "
                                + "from one restaurant."
                );

                return;
            }

            if (!checkRestaurantOpen(
                    item.restaurantName)) {

                refresh();
                return;
            }

            subtotal +=
                    item.price * item.quantity;

            itemCount +=
                    item.quantity;
        }

        if (subtotal <= 0.0) {

            showMessage(
                    "Invalid Order",
                    "The order subtotal must be greater than zero."
            );

            return;
        }

        double distance = getDeliveryDistance();
        if (!Double.isFinite(distance)) {
            showMessage("Invalid Distance", "Enter a valid delivery distance in km.");
            return;
        }
        if (subtotal < 20.0) {
            showMessage("Minimum Order", "The minimum order value is $20.00.");
            return;
        }

        if (!isScheduleValid()) {
            showMessage("Invalid Schedule", "Choose a future delivery date and time.");
            return;
        }
        String selectedOrderType = orderTypeBox.getValue();
        LocalDateTime selectedSchedule = getScheduledDateTime();

        int createdOrderNumber =
                orderNumber;

        try {

            // Existing project customer placeholder.
            // Can later be replaced with the logged-in customer.
            Customer customer = new Customer(
                    1,
                    "Midnight Roast Admin",
                    "midnight.roast.delivery@gmail.com",
                    "Nablus"
            );

            // Use the real restaurant selected in the cart.
            Restaurant restaurant = new Restaurant(
                    1,
                    restaurantName,
                    ManagerDashboard.isRestaurantOpen(
                            restaurantName
                    ),
                    null
            );

            OrderService orderService = new OrderService();

            Order order =
                    orderService.placeOrder(
                            createdOrderNumber,
                            customer,
                            restaurant,
                            "Nablus - Main Street",
                            selectedOrderType,
                            selectedSchedule
                    );

            int itemId = 1;

            for (CartItem item : cart.values()) {

                MenuItem menuItem = new MenuItem(
                        itemId++,
                        item.name,
                        item.price,
                        true
                );

                orderService.addItemToOrder(
                        order,
                        menuItem,
                        item.quantity
                );
            }

            orderService.selectPricingStrategy(pricingBox.getValue());
            double total = orderService.calculateFinalPrice(order, distance);
            double delivery = order.getDeliveryFee();

            // Simulated cash checkout. Keep the cart if payment is cancelled.
            if (!requestCashPayment(order, total)) {
                OrderService.allOrders.remove(order);
                refresh();
                return;
            }
            currentOrder = order;
            order.addObserver(updated -> {
                Runnable update = () -> {
                    if (currentPage == this) refresh();
                };
                if (javafx.application.Platform.isFxApplicationThread()) update.run();
                else javafx.application.Platform.runLater(update);
            });

            orderCreated = true;
            totalOrders++;

            orderStatus = order.getStatus().name();

            currentOrderNumber =
                    createdOrderNumber;

            orderNumber++;

            cart.clear();

            refresh();

            showOrderSuccessDialog(
                    createdOrderNumber,
                    itemCount,
                    delivery,
                    total,
                    order.getPricingType(),
                    order.getPricingAdjustment(),
                    selectedOrderType,
                    selectedSchedule
            );

        } catch (Exception ex) {

            String error =
                    ex.getMessage();

            showMessage(
                    "Order Error",
                    error == null
                            || error.trim().isEmpty()
                            ? "The order could not be created. "
                            + "Please try again."
                            : error
            );
        }
    }

    // ==============================================
    // ORDER SUCCESS DIALOG
    // ==============================================

    private boolean requestCashPayment(Order order, double total) {
        PaymentService paymentService = new PaymentService();
        while (true) {
            TextInputDialog dialog = new TextInputDialog(String.format(Locale.US, "%.2f", total));
            dialog.setTitle("Cash Payment");
            dialog.setHeaderText("Simulated cash checkout");
            dialog.setContentText(String.format(Locale.US, "Total: $%.2f. Enter cash amount:", total));
            dialog.getDialogPane().setStyle("-fx-background-color: " + WHITE + ";");
            java.util.Optional<String> result = dialog.showAndWait();
            if (!result.isPresent()) return false;
            double amount;
            try {
                amount = Double.parseDouble(result.get().trim());
            } catch (NumberFormatException ex) {
                amount = Double.NaN;
            }
            if (paymentService.processCashPayment(order, amount)) return true;
            showMessage("Payment Failed", "Enter a valid amount sufficient to cover the order total.");
        }
    }

    private void showOrderSuccessDialog(
            int orderId,
            int itemCount,
            double delivery,
            double total,
            String pricingType,
            double adjustment,
            String selectedOrderType,
            LocalDateTime selectedSchedule) {

        Dialog<Void> dialog =
                new Dialog<>();

        dialog.setTitle(
                "Order Confirmation"
        );

        dialog.setHeaderText(null);
        dialog.setResizable(false);

        VBox content = new VBox(14);

        content.setAlignment(
                Pos.CENTER
        );

        content.setPadding(
                new Insets(25)
        );

        content.setStyle(
                "-fx-background-color: " + WHITE + ";"
                        + "-fx-background-radius: 15;"
        );

        Label check = new Label("✓");

        check.setMinSize(52, 52);

        check.setAlignment(
                Pos.CENTER
        );

        check.setFont(
                Font.font("Arial", 27)
        );

        check.setTextFill(
                Color.web(WHITE)
        );

        check.setStyle(
                "-fx-background-color: " + DARK + ";"
                        + "-fx-background-radius: 50%;"
        );

        Label title = new Label(
                "Order Placed Successfully!"
        );

        title.setFont(
                Font.font("Serif", 20)
        );

        title.setTextFill(
                Color.web(DARK)
        );

        Label subtitle = new Label(
                "Scheduled".equals(selectedOrderType)
                        ? "Your delivery has been scheduled."
                        : "Your order has been placed."
        );

        subtitle.setFont(
                Font.font(11)
        );

        subtitle.setTextFill(
                Color.web(MUTED)
        );

        Label orderNumberLabel = new Label(
                "Order #" + orderId
        );

        orderNumberLabel.setFont(
                Font.font("Serif", 15)
        );

        orderNumberLabel.setTextFill(
                Color.web(DARK)
        );

        VBox details = new VBox(12);

        details.setPadding(
                new Insets(15)
        );

        details.setStyle(
                "-fx-background-color: " + LIGHT + ";"
                        + "-fx-background-radius: 12;"
        );

        Label items = new Label(
                String.format(
                        Locale.US,
                        "Items                         %d Items",
                        itemCount
                )
        );

        Label deliveryFee = new Label(
                delivery == 0
                        ? "Delivery Fee                 FREE"
                        : String.format(
                        Locale.US,
                        "Delivery Fee                 $%.2f",
                        delivery
                )
        );

        Label orderTypeDetails = new Label("Order Type: " + selectedOrderType);
        Label scheduleDetails = new Label(selectedSchedule == null ? "" :
                "Delivery: " + selectedSchedule.toString().replace('T', ' '));
        scheduleDetails.setVisible(selectedSchedule != null);
        scheduleDetails.setManaged(selectedSchedule != null);
        Label paymentDetails = new Label("Payment: Cash - PAID");
        Label pricingDetails = new Label("Pricing Type: " + pricingType);
        Label adjustmentDetails = new Label("Pricing Adjustment: " + formatAdjustment(adjustment));

        Separator separator =
                new Separator();

        Label totalLabel = new Label(
                String.format(
                        Locale.US,
                        "Total                            $%.2f",
                        total
                )
        );

        for (Label label : new Label[]{
                items,
                deliveryFee,
                orderTypeDetails,
                scheduleDetails,
                paymentDetails,
                pricingDetails,
                adjustmentDetails,
                totalLabel
        }) {

            label.setFont(
                    Font.font("Serif", 13)
            );

            label.setTextFill(
                    Color.web(DARK)
            );
        }

        if (delivery == 0) {

            deliveryFee.setTextFill(
                    Color.web("#557b54")
            );
        }

        totalLabel.setFont(
                Font.font("Serif", 16)
        );

        details.getChildren().addAll(
                items,
                deliveryFee,
                orderTypeDetails,
                scheduleDetails,
                paymentDetails,
                pricingDetails,
                adjustmentDetails,
                separator,
                totalLabel
        );

        content.getChildren().addAll(
                check,
                title,
                subtitle,
                orderNumberLabel,
                details
        );

        ButtonType doneType =
                new ButtonType(
                        "Done",
                        ButtonBar.ButtonData.OK_DONE
                );

        dialog.getDialogPane()
                .getButtonTypes()
                .add(doneType);

        dialog.getDialogPane()
                .setContent(content);

        dialog.getDialogPane()
                .setPrefWidth(410);

        dialog.getDialogPane().setStyle(
                "-fx-background-color: " + WHITE + ";"
                        + "-fx-border-color: " + BORDER + ";"
                        + "-fx-border-radius: 15;"
        );

        Button doneButton =
                (Button) dialog
                        .getDialogPane()
                        .lookupButton(doneType);

        doneButton.setStyle(
                "-fx-background-color: " + DARK + ";"
                        + "-fx-text-fill: " + WHITE + ";"
                        + "-fx-background-radius: 20;"
                        + "-fx-font-size: 12px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-padding: 9 35 9 35;"
                        + "-fx-cursor: hand;"
        );

        dialog.showAndWait();
    }

    // ==============================================
    // CANCEL ORDER
    // ==============================================

    private void cancelOrder() {

        if (!orderCreated
                || !orderStatus.equalsIgnoreCase("Pending")) {

            showMessage(
                    "Cancellation Not Allowed",
                    "This order can no longer be cancelled."
            );

            return;
        }

        Alert confirmation =
                new Alert(
                        Alert.AlertType.CONFIRMATION
                );

        confirmation.setTitle(
                "Cancel Order"
        );

        confirmation.setHeaderText(
                "Cancel your order?"
        );

        confirmation.setContentText(
                "Are you sure you want to cancel this order?"
        );

        StyledAlert.style(confirmation);
        confirmation.showAndWait().ifPresent(
                response -> {

                    if (response == ButtonType.OK) {

                        if (currentOrder == null || currentOrder.getStatus() != Order.OrderStatus.PENDING) {
                            showMessage("Cancellation Not Allowed", "This order can no longer be cancelled.");
                            return;
                        }
                        currentOrder.setStatus(Order.OrderStatus.CANCELLED);
                        orderStatus = "Cancelled";
                        orderCreated = false;

                        showMessage(
                                "Order Cancelled",
                                "Your order has been cancelled successfully."
                        );

                        refresh();
                    }
                }
        );
    }

    // ==============================================
    // MESSAGE
    // ==============================================

    private void showMessage(
            String title,
            String message) {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        StyledAlert.style(alert);
        alert.showAndWait();
    }

    // ==============================================
    // CART ITEM
    // ==============================================

    private static class CartItem {

        String name;
        double price;
        String imageFile;
        int quantity;
        String restaurantName;

        CartItem(
                String name,
                double price,
                String imageFile,
                int quantity,
                String restaurantName) {

            this.name = name;
            this.price = price;
            this.imageFile = imageFile;
            this.quantity = quantity;
            this.restaurantName = restaurantName;
        }
    }
}
