package pk1;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class ManagerDashboard {

    private static final String DARK = "#3b302a";
    private static final String LIGHT = "#eae0d5";
    private static final String WHITE = "#fff8f0";
    private static final String TEXT = "#2c221e";
    private static final String BORDER = "#b5a89e";

    private TableView<Order> ordersTable;
    private ToggleButton restaurantStatusToggle;
    private Label activeOrdersCountLabel;
    private Label revenueLabel;

    public static Parent createView() {
        ManagerDashboard dashboard = new ManagerDashboard();
        return dashboard.buildDashboard();
    }

    private VBox buildDashboard() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.setPrefSize(760, 445);
        root.setStyle("-fx-background-color: " + LIGHT + ";");

        HBox header = createHeader();
        HBox statsBar = createStatsBar();

        TabPane tabPane = new TabPane();
        tabPane.setStyle("-fx-background-color: transparent;");

        Tab ordersTab = new Tab("Incoming Orders", createOrdersManagementSection());
        ordersTab.setClosable(false);

        Tab menuTab = new Tab("Menu Management", createMenuManagementSection());
        menuTab.setClosable(false);

        tabPane.getTabs().addAll(ordersTab, menuTab);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        root.getChildren().addAll(header, statsBar, tabPane);

        // تحديث الإحصائيات فور فتح اللوحة
        updateStats();

        return root;
    }

    private HBox createHeader() {
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label icon = new Label("⚙");
        icon.setStyle("-fx-font-size: 24px; -fx-text-fill: " + DARK + ";");

        VBox titleBox = new VBox(2);
        Label title = new Label("Manager Control Panel");
        title.setFont(Font.font("Serif", 20));
        title.setTextFill(Color.web(DARK));

        Label subtitle = new Label("Welcome back, Manager • Midnight Roast Administration");
        subtitle.setFont(Font.font(10));
        subtitle.setTextFill(Color.web(TEXT));
        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        restaurantStatusToggle = new ToggleButton("Restaurant: OPEN");
        restaurantStatusToggle.setStyle(
                "-fx-background-color: #4CAF50; -fx-text-fill: white; " +
                        "-fx-font-size: 10px; -fx-font-weight: bold; -fx-background-radius: 15; -fx-cursor: hand;"
        );
        restaurantStatusToggle.setSelected(true);
        restaurantStatusToggle.setOnAction(e -> {
            if (restaurantStatusToggle.isSelected()) {
                restaurantStatusToggle.setText("Restaurant: OPEN");
                restaurantStatusToggle.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 10px; -fx-font-weight: bold; -fx-background-radius: 15;");
            } else {
                restaurantStatusToggle.setText("Restaurant: CLOSED");
                restaurantStatusToggle.setStyle("-fx-background-color: #D32F2F; -fx-text-fill: white; -fx-font-size: 10px; -fx-font-weight: bold; -fx-background-radius: 15;");
            }
        });

        header.getChildren().addAll(icon, titleBox, spacer, restaurantStatusToggle);
        return header;
    }

    private HBox createStatsBar() {
        HBox bar = new HBox(15);
        bar.setAlignment(Pos.CENTER_LEFT);

        activeOrdersCountLabel = new Label("0");
        revenueLabel = new Label("$0.00");
        Label driversLabel = new Label("4 Drivers");

        VBox c1 = createStatCard("Active Orders", activeOrdersCountLabel);
        VBox c2 = createStatCard("Today's Revenue", revenueLabel);
        VBox c3 = createStatCard("Available Drivers", driversLabel);

        bar.getChildren().addAll(c1, c2, c3);
        return bar;
    }

    // دالة موحدة لإنشاء بطاقات الإحصائيات تقبل أي Label كقيمة لمنع التكرار والأخطاء
    private VBox createStatCard(String title, Label valueLabel) {
        VBox card = new VBox(2);
        card.setPadding(new Insets(8, 15, 8, 15));
        card.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 10;"
        );

        Label tLabel = new Label(title);
        tLabel.setFont(Font.font(9));
        tLabel.setTextFill(Color.web(TEXT));

        valueLabel.setFont(Font.font("Serif", 14));
        valueLabel.setTextFill(Color.web(DARK));

        card.getChildren().addAll(tLabel, valueLabel);
        return card;
    }

    private VBox createOrdersManagementSection() {
        VBox section = new VBox(8);
        section.setPadding(new Insets(10));
        section.setStyle("-fx-background-color: " + WHITE + "; -fx-background-radius: 12;");

        Label label = new Label("Live Customer Orders & Status Management");
        label.setFont(Font.font("Serif", 13));
        label.setTextFill(Color.web(DARK));

        ordersTable = new TableView<>();
        ordersTable.setPrefHeight(180);
        ordersTable.setStyle("-fx-background-color: " + LIGHT + ";");

        // ربط الجدول بالقائمة الحية
        ordersTable.setItems(OrderService.allOrders);

        TableColumn<Order, Integer> idCol = new TableColumn<>("Order ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("orderId"));

        TableColumn<Order, Object> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        TableColumn<Order, String> totalCol = new TableColumn<>("Total ($)");
        totalCol.setCellValueFactory(cellData -> {
            Order order = cellData.getValue();
            double total = order.calculateTotal();
            return new javafx.beans.property.SimpleStringProperty(
                    String.format(java.util.Locale.US, "$%.2f", total)
            );
        });

        // إضافة الأعمدة بشكل منفصل لمنع تحذيرات الـ Generics
        ordersTable.getColumns().add(idCol);
        ordersTable.getColumns().add(statusCol);
        ordersTable.getColumns().add(totalCol);

        HBox actions = new HBox(8);
        Button acceptBtn = styleButton("Accept & Prepare");
        Button outForDeliveryBtn = styleButton("Out for Delivery");
        Button completeBtn = styleButton("Mark as Delivered");

        acceptBtn.setOnAction(e -> {
            Order selected = ordersTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                selected.setStatus(Order.OrderStatus.PREPARING);
                ordersTable.refresh();
                updateStats();
                showAlert("Success", "Order status updated to Preparing.");
            } else {
                showAlert("Selection Error", "Please select an order first.");
            }
        });

        outForDeliveryBtn.setOnAction(e -> {
            Order selected = ordersTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                selected.setStatus(Order.OrderStatus.OUT_FOR_DELIVERY);
                ordersTable.refresh();
                updateStats();
                showAlert("Success", "Order is now Out for Delivery.");
            } else {
                showAlert("Selection Error", "Please select an order.");
            }
        });

        completeBtn.setOnAction(e -> {
            Order selected = ordersTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                selected.setStatus(Order.OrderStatus.DELIVERED);
                ordersTable.refresh();
                updateStats();
                showAlert("Success", "Order marked as Delivered.");
            } else {
                showAlert("Selection Error", "Please select an order.");
            }
        });

        actions.getChildren().addAll(acceptBtn, outForDeliveryBtn, completeBtn);
        section.getChildren().addAll(label, ordersTable, actions);
        return section;
    }

    private void updateStats() {
        int activeCount = 0;
        double totalRevenue = 0.0;

        for (Order order : OrderService.allOrders) {
            totalRevenue += order.calculateTotal();
            if (order.getStatus() != Order.OrderStatus.DELIVERED && order.getStatus() != Order.OrderStatus.CANCELLED) {
                activeCount++;
            }
        }

        if (activeOrdersCountLabel != null) {
            activeOrdersCountLabel.setText(String.valueOf(activeCount));
        }
        if (revenueLabel != null) {
            revenueLabel.setText(String.format(java.util.Locale.US, "$%.2f", totalRevenue));
        }
    }

    private VBox createMenuManagementSection() {
        VBox section = new VBox(8);
        section.setPadding(new Insets(10));
        section.setStyle("-fx-background-color: " + WHITE + "; -fx-background-radius: 12;");

        Label label = new Label("Restaurant Menu Items Control");
        label.setFont(Font.font("Serif", 13));
        label.setTextFill(Color.web(DARK));

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);

        TextField nameField = new TextField();
        nameField.setPromptText("Meal Name");
        TextField priceField = new TextField();
        priceField.setPromptText("Price ($)");

        Button addMealBtn = styleButton("➕ Add New Meal");
        addMealBtn.setOnAction(e -> {
            String name = nameField.getText();
            String priceStr = priceField.getText();
            if (name.isEmpty() || priceStr.isEmpty()) {
                showAlert("Error", "Please fill in all meal details.");
            } else {
                try {
                    double price = Double.parseDouble(priceStr);
                    showAlert("Success", "Meal '" + name + "' added successfully with price $" + price);
                    nameField.clear();
                    priceField.clear();
                } catch (NumberFormatException ex) {
                    showAlert("Error", "Please enter a valid number for the price.");
                }
            }
        });

        form.add(new Label("Name:"), 0, 0);
        form.add(nameField, 1, 0);
        form.add(new Label("Price:"), 0, 1);
        form.add(priceField, 1, 1);

        HBox btnBox = new HBox(8, addMealBtn);
        section.getChildren().addAll(label, form, btnBox);

        return section;
    }

    private Button styleButton(String text) {
        Button btn = new Button(text);
        btn.setStyle(
                "-fx-background-color: " + DARK + ";" +
                        "-fx-text-fill: " + WHITE + ";" +
                        "-fx-font-size: 10px;" +
                        "-fx-background-radius: 15;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 6 12 6 12;"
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