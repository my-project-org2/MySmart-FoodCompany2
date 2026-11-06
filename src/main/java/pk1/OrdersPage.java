package pk1;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;

public class OrdersPage {

    private static final String DARK = "#3b302a";
    private static final String CREAM = "#d6ccc2";
    private static final String LIGHT = "#eae0d5";
    private static final String WHITE = "#fff8f0";
    private static final String TEXT = "#2c221e";
    private static final String MUTED = "#6e615b";
    private static final String BORDER = "#b5a89e";

    private static final double DELIVERY_FEE = 2.50;
    private static final double FREE_DELIVERY_THRESHOLD = 30.00;

    private static final Map<String, CartItem> cart = new LinkedHashMap<>();
    private static int totalOrders = 0;

    public static int getOrderCount() {
        return totalOrders;
    }
    private VBox itemsContainer;
    private Label subtotalLabel;
    private Label deliveryLabel;
    private Label totalLabel;
    private Label itemCountLabel;
    private Label statusLabel;
    private Button createOrderButton;
    private Button cancelButton;

    private static int orderNumber = 102;
    private boolean orderCreated = false;
    private String orderStatus = "Pending";

    private static OrdersPage currentPage;
    private static Runnable backToMeals;

    // دالة لربط زر العودة للقائمة
    public static void setBackToMealsAction(Runnable action) {
        backToMeals = action;
    }

    // ================= ADD MEAL =================

    public static void addMeal(String name, double price, String imageFile) {
        if (name == null || name.trim().isEmpty() || price <= 0) {
            return;
        }

        CartItem item = cart.get(name);

        if (item == null) {
            cart.put(name, new CartItem(name, price, imageFile, 1));
        } else {
            item.quantity++;
        }

        if (currentPage != null) {
            currentPage.refresh();
        }
    }

    // ميثود addOrderItem المطلوبة لربط زر الإضافة من الـ Dashboard
    public static void addOrderItem(String name, String price) {
        try {
            double cleanPrice = Double.parseDouble(price.replace("$", "").trim());
            addMeal(name, cleanPrice, "icecream.png");
        } catch (Exception e) {
            addMeal(name, 5.00, "icecream.png");
        }
    }

    // ================= SHOW INSIDE DASHBOARD =================

    public static Parent createView() {
        OrdersPage page = new OrdersPage();
        currentPage = page;

        VBox root = page.buildPage();
        page.refresh();

        return root;
    }

    // ================= MAIN PAGE =================

    private VBox buildPage() {
        VBox root = new VBox(7);

        root.setPadding(new Insets(8));
        root.setPrefSize(760, 445);
        root.setMinSize(0, 0);
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        root.setStyle("-fx-background-color: " + LIGHT + ";");

        // Heading
        HBox heading = new HBox(8);
        heading.setAlignment(Pos.CENTER_LEFT);

        Label icon = new Label("◉");
        icon.setStyle("-fx-font-size: 23px; -fx-text-fill: " + DARK + ";");

        VBox headingText = new VBox(1);

        Label title = new Label("My Orders");
        title.setFont(Font.font("Serif", 23));
        title.setTextFill(Color.web(DARK));

        Label subtitle = new Label("Your selected meals and order summary");
        subtitle.setFont(Font.font(10));
        subtitle.setTextFill(Color.web(TEXT));

        headingText.getChildren().addAll(title, subtitle);
        heading.getChildren().addAll(icon, headingText);

        // Main Content
        HBox main = new HBox(9);
        main.setAlignment(Pos.TOP_CENTER);
        VBox.setVgrow(main, Priority.ALWAYS);
        main.setMinHeight(0);

        VBox left = createItemsSection();
        VBox right = createRightSection();

        HBox.setHgrow(left, Priority.ALWAYS);
        left.setMinWidth(0);
        left.setPrefWidth(490);

        right.setPrefWidth(215);
        right.setMinWidth(215);
        right.setMaxWidth(215);

        main.getChildren().addAll(left, right);

        // Bottom Order Status
        HBox status = createOrderStatus();

        root.getChildren().addAll(heading, main, status);

        return root;
    }

    // ================= ITEMS SECTION =================

    private VBox createItemsSection() {
        VBox section = new VBox(6);
        section.setPadding(new Insets(9));
        section.setMinWidth(0);

        section.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 15;"
        );

        HBox titleRow = new HBox();
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("▣  Your Order");
        title.setFont(Font.font("Serif", 16));
        title.setTextFill(Color.web(DARK));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        itemCountLabel = new Label("0 ITEMS");
        itemCountLabel.setStyle(
                "-fx-background-color: " + CREAM + ";" +
                        "-fx-text-fill: " + DARK + ";" +
                        "-fx-padding: 5 8 5 8;" +
                        "-fx-background-radius: 15;" +
                        "-fx-font-size: 9px;" +
                        "-fx-font-weight: bold;"
        );

        titleRow.getChildren().addAll(title, spacer, itemCountLabel);

        Separator separator = new Separator();

        itemsContainer = new VBox(3);
        itemsContainer.setFillWidth(true);
        itemsContainer.setMinHeight(0);
        VBox.setVgrow(itemsContainer, Priority.ALWAYS);

        Button addMore = new Button("+   Add More Items");
        addMore.setPrefHeight(29);
        addMore.setMinWidth(145);
        addMore.setMaxWidth(160);

        addMore.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-border-color: " + DARK + ";" +
                        "-fx-border-radius: 22;" +
                        "-fx-background-radius: 22;" +
                        "-fx-text-fill: " + DARK + ";" +
                        "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"
        );

        addMore.setOnAction(e -> {
            if (backToMeals != null) {
                backToMeals.run();
            } else {
                showMessage("Meals", "The meals page is not connected yet.");
            }
        });

        section.getChildren().addAll(titleRow, separator, itemsContainer, addMore);

        return section;
    }

    // ================= MEAL CARD =================

    private HBox createMealCard(CartItem item) {
        HBox card = new HBox(7);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(4, 3, 4, 3));

        card.setStyle("-fx-border-color: transparent transparent " + BORDER + " transparent;");

        ImageView image = new ImageView();
        image.setFitWidth(48);
        image.setFitHeight(45);
        image.setPreserveRatio(false);

        try {
            if (item.imageFile != null) {
                URL resourceUrl = getClass().getResource("/" + item.imageFile);
                if (resourceUrl != null) {
                    image.setImage(new Image(resourceUrl.toExternalForm()));
                }
            }
        } catch (Exception ignored) {
        }

        StackPane imageBox = new StackPane(image);
        imageBox.setMinSize(48, 45);
        imageBox.setMaxSize(48, 45);
        imageBox.setStyle("-fx-background-color: " + CREAM + "; -fx-background-radius: 9;");

        VBox details = new VBox(2);
        details.setAlignment(Pos.CENTER_LEFT);

        Label name = new Label(item.name);
        name.setFont(Font.font("Serif", 12));
        name.setTextFill(Color.web(DARK));
        name.setWrapText(true);
        name.setMaxWidth(130);

        Label price = new Label(String.format(java.util.Locale.US, "$%.2f", item.price));
        price.setFont(Font.font(10));
        price.setTextFill(Color.web(TEXT));

        Label lineTotal = new Label(String.format(java.util.Locale.US, "$%.2f", item.price * item.quantity));
        lineTotal.setFont(Font.font("Serif", 11));
        lineTotal.setTextFill(Color.web(DARK));

        details.getChildren().addAll(name, price, lineTotal);
        HBox.setHgrow(details, Priority.ALWAYS);

        // Quantity Controls
        HBox controls = new HBox(4);
        controls.setAlignment(Pos.CENTER);

        Button minus = quantityButton("-");
        Label quantity = new Label(String.valueOf(item.quantity));
        quantity.setFont(Font.font(12));
        quantity.setTextFill(Color.web(DARK));
        quantity.setMinWidth(18);
        quantity.setAlignment(Pos.CENTER);

        Button plus = quantityButton("+");

        minus.setOnAction(e -> {
            if (item.quantity > 1) {
                item.quantity--;
            } else {
                cart.remove(item.name);
            }
            refresh();
        });

        plus.setOnAction(e -> {
            item.quantity++;
            refresh();
        });

        controls.getChildren().addAll(minus, quantity, plus);

        Button remove = new Button("✕");
        remove.setFont(Font.font(11));
        remove.setStyle(
                "-fx-background-color: " + CREAM + ";" +
                        "-fx-text-fill: " + DARK + ";" +
                        "-fx-background-radius: 50%;" +
                        "-fx-min-width: 25px; -fx-min-height: 25px;" +
                        "-fx-pref-width: 25px; -fx-pref-height: 25px;" +
                        "-fx-cursor: hand;"
        );

        remove.setOnAction(e -> {
            cart.remove(item.name);
            refresh();
        });

        card.getChildren().addAll(imageBox, details, controls, remove);

        return card;
    }

    private Button quantityButton(String text) {
        Button button = new Button(text);

        button.setMinSize(30, 30);
        button.setPrefSize(30, 30);
        button.setMaxSize(30, 30);
        button.setAlignment(Pos.CENTER);
        button.setPadding(Insets.EMPTY);
        button.setFont(Font.font("Arial", 18));

        button.setStyle(
                "-fx-background-color: " + DARK + ";" +
                        "-fx-text-fill: #fff8f0;" +
                        "-fx-background-radius: 50%;" +
                        "-fx-border-radius: 50%;" +
                        "-fx-font-family: 'Arial';" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 0;" +
                        "-fx-alignment: center;" +
                        "-fx-opacity: 1;" +
                        "-fx-cursor: hand;"
        );

        return button;
    }

    // ================= RIGHT SECTION =================

    private VBox createRightSection() {
        VBox right = new VBox(8);
        right.setMinWidth(0);

        VBox summary = createSummarySection();
        VBox policy = createPolicySection();

        right.getChildren().addAll(summary, policy);

        return right;
    }

    // ================= SUMMARY =================

    private VBox createSummarySection() {
        VBox summary = new VBox(7);
        summary.setPadding(new Insets(10));

        summary.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 15;"
        );

        Label title = new Label("▤  Order Summary");
        title.setFont(Font.font("Serif", 16));
        title.setTextFill(Color.web(DARK));

        subtotalLabel = new Label("$0.00");
        deliveryLabel = new Label("$0.00");
        totalLabel = new Label("$0.00");

        HBox itemsRow = priceRow("Items", subtotalLabel);
        HBox deliveryRow = priceRow("Delivery cost ", deliveryLabel);

        Separator separator = new Separator();

        HBox totalRow = new HBox();
        totalRow.setAlignment(Pos.CENTER_LEFT);
        totalRow.setPadding(new Insets(7));
        totalRow.setStyle("-fx-background-color: " + CREAM + "; -fx-background-radius: 10;");

        Label totalTitle = new Label("▣  Total");
        totalTitle.setFont(Font.font("Serif", 15));
        totalTitle.setTextFill(Color.web(DARK));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        totalLabel.setFont(Font.font("Serif", 16));
        totalLabel.setTextFill(Color.web(DARK));

        totalRow.getChildren().addAll(totalTitle, spacer, totalLabel);

        createOrderButton = new Button("🛒  Create New Order   →");
        createOrderButton.setMaxWidth(Double.MAX_VALUE);
        createOrderButton.setPrefHeight(34);
        createOrderButton.setMinHeight(34);

        createOrderButton.setStyle(
                "-fx-background-color: " + DARK + ";" +
                        "-fx-text-fill: " + WHITE + ";" +
                        "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 10px;" +
                        "-fx-background-radius: 22;" +
                        "-fx-cursor: hand;"
        );

        createOrderButton.setOnAction(e -> createOrder());

        summary.getChildren().addAll(title, itemsRow, deliveryRow, separator, totalRow, createOrderButton);

        return summary;
    }

    private HBox priceRow(String title, Label value) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);

        Label label = new Label(title);
        label.setFont(Font.font(10));
        label.setTextFill(Color.web(TEXT));

        value.setFont(Font.font(11));
        value.setTextFill(Color.web(DARK));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        row.getChildren().addAll(label, spacer, value);

        return row;
    }

    // ================= DELIVERY POLICY =================

    private VBox createPolicySection() {
        VBox policy = new VBox(6);
        policy.setPadding(new Insets(10));

        policy.setStyle(
                "-fx-background-color: " + LIGHT + ";" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 15;"
        );

        Label title = new Label("🚚  Delivery Policy");
        title.setFont(Font.font("Serif", 14));
        title.setTextFill(Color.web(DARK));

        Label fee = new Label("●   Delivery Fee: $2.50");
        Label time = new Label("●   Estimated Time: 25 – 40 mins");
        Label free = new Label("●   Free delivery on orders $30+");

        for (Label label : new Label[]{fee, time, free}) {
            label.setFont(Font.font(9));
            label.setTextFill(Color.web(TEXT));
            label.setWrapText(true);
        }

        policy.getChildren().addAll(title, fee, time, free);

        return policy;
    }

    // ================= ORDER STATUS =================

    private HBox createOrderStatus() {
        HBox box = new HBox(8);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(6, 9, 6, 9));
        box.setMinHeight(53);
        box.setPrefHeight(53);
        box.setMaxHeight(53);

        box.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 14;"
        );

        Label deliveryIcon = new Label("♧");
        deliveryIcon.setFont(Font.font("Serif", 19));
        deliveryIcon.setTextFill(Color.web(WHITE));
        deliveryIcon.setAlignment(Pos.CENTER);
        deliveryIcon.setMinSize(35, 35);
        deliveryIcon.setMaxSize(35, 35);
        deliveryIcon.setStyle("-fx-background-color: " + DARK + "; -fx-background-radius: 50%;");

        VBox info = new VBox(2);

        Label title = new Label("Current Order");
        title.setFont(Font.font("Serif", 13));
        title.setTextFill(Color.web(DARK));

        statusLabel = new Label("No active order");
        statusLabel.setFont(Font.font(9));
        statusLabel.setTextFill(Color.web(MUTED));

        info.getChildren().addAll(title, statusLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label progress = new Label(
                "●────●────○\n" +
                        "Preparing   Delivery   Delivered"
        );

        progress.setFont(Font.font(8));
        progress.setTextFill(Color.web(DARK));
        progress.setAlignment(Pos.CENTER);

        cancelButton = new Button("⊘ Cancel");
        cancelButton.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-border-color: #956b5d;" +
                        "-fx-border-radius: 22; -fx-background-radius: 22;" +
                        "-fx-text-fill: #956b5d; -fx-font-size: 9px;" +
                        "-fx-padding: 5 8 5 8; -fx-cursor: hand;"
        );

        cancelButton.setOnAction(e -> cancelOrder());

        box.getChildren().addAll(deliveryIcon, info, spacer, progress, cancelButton);

        return box;
    }

    private double calculateDeliveryFee(double subtotal) {
        if (subtotal <= 0 || subtotal >= FREE_DELIVERY_THRESHOLD) {
            return 0.0;
        }
        return DELIVERY_FEE;
    }

    // ================= REFRESH =================

    private void refresh() {
        if (itemsContainer == null) {
            return;
        }

        itemsContainer.getChildren().clear();

        int count = 0;
        double subtotal = 0;

        for (CartItem item : cart.values()) {
            itemsContainer.getChildren().add(createMealCard(item));
            count += item.quantity;
            subtotal += item.price * item.quantity;
        }

        if (cart.isEmpty()) {
            Label empty = new Label(
                    "Your order is empty.\n" +
                            "Add your favorite meals to get started."
            );

            empty.setFont(Font.font("Serif", 12));
            empty.setTextFill(Color.web(MUTED));
            empty.setAlignment(Pos.CENTER);
            empty.setMaxWidth(Double.MAX_VALUE);
            empty.setMaxHeight(Double.MAX_VALUE);
            empty.setPadding(new Insets(15));

            VBox.setVgrow(empty, Priority.ALWAYS);
            itemsContainer.getChildren().add(empty);
        }

        itemCountLabel.setText(String.format(java.util.Locale.US, "%d ITEMS", count));

        double delivery = calculateDeliveryFee(subtotal);
        double total = subtotal + delivery;

        subtotalLabel.setText(String.format(java.util.Locale.US, "$%.2f", subtotal));
        deliveryLabel.setText(String.format(java.util.Locale.US, "$%.2f", delivery));
        totalLabel.setText(String.format(java.util.Locale.US, "$%.2f", total));

        createOrderButton.setDisable(cart.isEmpty() || orderCreated);
        createOrderButton.setText(orderCreated ? "Order Created ✓" : "🛒  Create New Order   →");

        boolean canCancel = orderCreated && orderStatus.equals("Pending");
        cancelButton.setVisible(canCancel);
        cancelButton.setManaged(canCancel);

        if (orderCreated) {
            statusLabel.setText("Order #" + (orderNumber - 1) + "  •  Status: " + orderStatus);
        } else {
            statusLabel.setText("No active order");
        }
    }

    // ================= CREATE ORDER =================

    private void createOrder() {
        if (!ManagerDashboard.isRestaurantOpen) {
            showMessage("Restaurant Closed",
                    "Sorry, the restaurant is currently closed and cannot accept new orders.");
            return;
        }

        if (cart.isEmpty()) {
            showMessage("Empty Order", "Please add at least one meal before creating an order.");
            return;
        }

        double subtotal = 0.0;
        int itemCount = 0;

        for (CartItem item : cart.values()) {
            if (item.quantity <= 0 || item.price <= 0 ||
                    item.name == null || item.name.trim().isEmpty()) {
                showMessage("Invalid Order", "One or more items have invalid information.");
                return;
            }
            subtotal += item.price * item.quantity;
            itemCount += item.quantity;
        }

        if (subtotal <= 0.0) {
            showMessage("Invalid Order", "The order subtotal must be greater than zero.");
            return;
        }

        double delivery = calculateDeliveryFee(subtotal);
        double total = subtotal + delivery;
        int createdOrderNumber = orderNumber;

        try {
            Customer customer = new Customer(
                    1, "Midnight Roast Admin",
                    "midnight.roast.delivery@gmail.com", "Nablus"
            );
            Restaurant restaurant = new Restaurant(
                    1, "Midnight Roast", ManagerDashboard.isRestaurantOpen, null
            );

            OrderService orderService =
                    new OrderService(new DeliveryService(new NotificationService()));

            Order order = orderService.placeOrder(
                    createdOrderNumber, customer, restaurant, "Nablus - Main Street"
            );

            int itemId = 1;
            for (CartItem item : cart.values()) {
                MenuItem menuItem =
                        new MenuItem(itemId++, item.name, item.price, true);
                orderService.addItemToOrder(order, menuItem, item.quantity);
            }

            java.util.List<Driver> drivers = new java.util.ArrayList<>();
            drivers.add(new Driver(1, "Ahmed Driver", "0590000000"));
            orderService.confirmOrder(order, drivers);

            orderCreated = true;
            totalOrders++;
            orderStatus = "Pending";
            orderNumber++;

            cart.clear();
            refresh();

            showOrderSuccessDialog(
                    createdOrderNumber,
                    itemCount,
                    delivery,
                    total
            );

        } catch (Exception ex) {
            String error = ex.getMessage();
            showMessage("Order Error",
                    error == null || error.trim().isEmpty()
                            ? "The order could not be created. Please try again."
                            : error);
        }
    }

    // ================= CANCEL ORDER =================

    private void showOrderSuccessDialog(
            int orderId,
            int itemCount,
            double delivery,
            double total) {

        Dialog<Void> dialog = new Dialog<>();

        dialog.setTitle("Order Confirmation");
        dialog.setHeaderText(null);
        dialog.setResizable(false);

        VBox content = new VBox(14);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(25));
        content.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 15;"
        );

        Label check = new Label("✓");
        check.setMinSize(52, 52);
        check.setAlignment(Pos.CENTER);
        check.setFont(Font.font("Arial", 27));
        check.setTextFill(Color.web(WHITE));
        check.setStyle(
                "-fx-background-color: " + DARK + ";" +
                        "-fx-background-radius: 50%;"
        );

        Label title = new Label("Order Placed Successfully!");
        title.setFont(Font.font("Serif", 20));
        title.setTextFill(Color.web(DARK));

        Label subtitle = new Label(
                "Your delicious food is on its way."
        );
        subtitle.setFont(Font.font(11));
        subtitle.setTextFill(Color.web(MUTED));

        Label orderNumberLabel = new Label(
                "Order #" + orderId
        );
        orderNumberLabel.setFont(Font.font("Serif", 15));
        orderNumberLabel.setTextFill(Color.web(DARK));

        VBox details = new VBox(12);
        details.setPadding(new Insets(15));

        details.setStyle(
                "-fx-background-color: " + LIGHT + ";" +
                        "-fx-background-radius: 12;"
        );

        Label items = new Label(
                String.format(java.util.Locale.US,
                        "Items                         %d Items", itemCount)
        );

        Label deliveryFee = new Label(
                delivery == 0
                        ? "Delivery Fee                 FREE"
                        : String.format(java.util.Locale.US,
                        "Delivery Fee                 $%.2f", delivery)
        );

        Separator separator = new Separator();

        Label totalLabel = new Label(
                String.format(java.util.Locale.US,
                        "Total                            $%.2f", total)
        );

        for (Label label : new Label[]{
                items, deliveryFee, totalLabel}) {
            label.setFont(Font.font("Serif", 13));
            label.setTextFill(Color.web(DARK));
        }

        if (delivery == 0) {
            deliveryFee.setTextFill(Color.web("#557b54"));
        }

        totalLabel.setFont(Font.font("Serif", 16));

        details.getChildren().addAll(
                items, deliveryFee, separator, totalLabel
        );

        content.getChildren().addAll(
                check,
                title,
                subtitle,
                orderNumberLabel,
                details
        );

        ButtonType doneType = new ButtonType(
                "Done", ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().add(doneType);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setPrefWidth(410);

        dialog.getDialogPane().setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 15;"
        );

        Button doneButton = (Button)
                dialog.getDialogPane().lookupButton(doneType);

        doneButton.setStyle(
                "-fx-background-color: " + DARK + ";" +
                        "-fx-text-fill: " + WHITE + ";" +
                        "-fx-background-radius: 20;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 9 35 9 35;" +
                        "-fx-cursor: hand;"
        );

        dialog.showAndWait();
    }

    private void cancelOrder() {
        if (!orderCreated || !orderStatus.equals("Pending")) {
            showMessage("Cancellation Not Allowed", "This order can no longer be cancelled.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Cancel Order");
        confirmation.setHeaderText("Cancel your order?");
        confirmation.setContentText("Are you sure you want to cancel this order?");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                orderStatus = "Cancelled";
                orderCreated = false;
                showMessage("Order Cancelled", "Your order has been cancelled successfully.");
                refresh();
            }
        });
    }

    // ================= MESSAGE =================

    private void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // ================= CART ITEM =================

    private static class CartItem {
        String name;
        double price;
        String imageFile;
        int quantity;

        CartItem(String name, double price, String imageFile, int quantity) {
            this.name = name;
            this.price = price;
            this.imageFile = imageFile;
            this.quantity = quantity;
        }
    }
}