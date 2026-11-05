package pk1;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.scene.paint.Color;

import java.io.InputStream;

public class DashBoard {

    private static final String GREEN = "#3b302a";
    private static final String CREAM = "#f2e9df";
    private static final String WHITE = "#fff8f0";
    private static final String TEXT = "#2c221e";
    private static final String MUTED = "#6e615b";
    private static final String BORDER = "#d6c8ba";

    private VBox content;
    private Button homeButton;
    private Button restaurantsButton;
    private Button mealsButton;
    private Button favoritesButton;
    private Button ordersButton;
    private Button profileButton;
    private Button logoutButton;

    private Button activeMenuButton;

    public void showDashboard(Stage stage) {

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + CREAM + ";");

        HBox topBar = createTopBar();
        VBox sidebar = createSidebar(stage);

        content = new VBox(18);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: " + CREAM + ";");

        content.getChildren().addAll(
                createBanner(),
                createCategoriesSection(),
                createPopularSection()
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);
        scrollPane.setStyle(
                "-fx-background: " + CREAM + ";" +
                        "-fx-background-color: " + CREAM + ";" +
                        "-fx-border-color: transparent;"
        );

        root.setTop(topBar);
        root.setLeft(sidebar);
        root.setCenter(scrollPane);

        // حجم النافذة
        Scene scene = new Scene(root, 1050, 650);

        stage.setTitle("Smart Food Delivery");
        stage.setScene(scene);

        // منع تكبير النافذة تلقائياً
        stage.setMaximized(false);
        stage.setResizable(false);

        stage.setWidth(1050);
        stage.setHeight(650);

        stage.show();
        stage.centerOnScreen();
    }

    // ================= IMAGE =================

    private ImageView createImage(String fileName,
                                  double width,
                                  double height) {

        InputStream stream =
                getClass().getResourceAsStream("/" + fileName);

        if (stream == null) {
            System.out.println("Image not found: " + fileName);
            return new ImageView();
        }

        Image image = new Image(stream);

        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(width);
        imageView.setFitHeight(height);
        imageView.setPreserveRatio(false);
        imageView.setSmooth(true);

        Rectangle clip = new Rectangle(width, height);
        clip.setArcWidth(18);
        clip.setArcHeight(18);
        imageView.setClip(clip);

        return imageView;
    }

    // ================= TOP BAR =================

    private HBox createTopBar() {

        HBox topBar = new HBox(20);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10, 25, 10, 25));
        topBar.setStyle(
                "-fx-background-color: " + CREAM + ";" +
                        "-fx-border-color: transparent transparent " +
                        BORDER + " transparent;"
        );

        Label logo = new Label("♨");
        logo.setStyle(
                "-fx-font-size: 32px;" +
                        "-fx-text-fill: " + GREEN + ";"
        );

        Label brandName = new Label("Smart Food Delivery");
        brandName.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + GREEN + ";"
        );

        HBox logoBox = new HBox(12, logo, brandName);
        logoBox.setAlignment(Pos.CENTER_LEFT);

        topBar.getChildren().add(logoBox);

        return topBar;
    }

    // ================= SIDEBAR =================

    private VBox createSidebar(Stage stage) {

        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(25, 12, 18, 12));
        sidebar.setPrefWidth(190);
        sidebar.setMinWidth(190);
        sidebar.setStyle("-fx-background-color: " + GREEN + ";");

        homeButton  = createMenuButton("⌂", "Home", true);
        restaurantsButton = createMenuButton("♜", "Restaurants", false);
        mealsButton = createMenuButton("♨", "Meals", false);
        favoritesButton = createMenuButton("♡", "Favorites", false);
        ordersButton  = createMenuButton("▤", "Orders", false);
        profileButton  = createMenuButton("♙", "Profile", false);

        homeButton.setOnAction(e -> {
            selectMenu(homeButton);
            showHome();
        });

        restaurantsButton.setOnAction(e -> {
            selectMenu(restaurantsButton);
            showRestaurants();
        });

        mealsButton.setOnAction(e -> {
            selectMenu(mealsButton);
            showAllPopular();
        });

        favoritesButton.setOnAction(e -> {
            selectMenu(favoritesButton);
            showSectionMessage(
                    "Favorites",
                    "Your favorite meals will appear here."
            );
        });

        ordersButton.setOnAction(e -> {
            selectMenu(ordersButton);
            content.getChildren().clear();
            content.getChildren().add(OrdersPage.createView());
        });

        profileButton.setOnAction(e -> {
            selectMenu(profileButton);
            content.getChildren().clear();
            content.setPadding(new Insets(10));
            content.setSpacing(0);
            content.getChildren().add(ProfilePage.createView());
        });

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label decoration = new Label("♧\nGood Food\nBetter Mood");
        decoration.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 17px;" +
                        "-fx-text-fill: " + CREAM + ";"
        );
        decoration.setPadding(new Insets(12));

        logoutButton = createMenuButton("↪", "Log Out", false);

        logoutButton.setOnAction(e -> {
            try {
                new LoginFrame().start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        sidebar.getChildren().addAll(
                homeButton,
                restaurantsButton,
                mealsButton,
                favoritesButton,
                ordersButton,
                profileButton,
                spacer,
                decoration,
                logoutButton
        );

        activeMenuButton = homeButton;

        return sidebar;
    }

    private Button createMenuButton(String icon,
                                    String text,
                                    boolean selected) {

        Button button = new Button(icon + "     " + text);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(48);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(0, 12, 0, 15));

        setMenuStyle(button, selected);

        return button;
    }

    private void setMenuStyle(Button button, boolean selected) {

        button.setStyle(
                "-fx-background-color: " +
                        (selected ? "#71594b" : "transparent") + ";" +
                        "-fx-text-fill: " + WHITE + ";" +
                        "-fx-font-size: 14px;" +
                        "-fx-background-radius: 12px;" +
                        "-fx-cursor: hand;"
        );
    }

    // تحديد الزر الذي تم الضغط عليه فقط
    private void selectMenu(Button selected) {

        Button[] buttons = {
                homeButton,
                restaurantsButton,
                mealsButton,
                favoritesButton,
                ordersButton,
                profileButton,
                logoutButton
        };

        for (Button button : buttons) {
            if (button != null) {
                setMenuStyle(button, false);
            }
        }

        setMenuStyle(selected, true);
        activeMenuButton = selected;
    }

    // ================= HOME =================

    private void showHome() {

        content.getChildren().clear();
        content.setSpacing(18);
        content.setPadding(new Insets(20));

        content.getChildren().addAll(
                createBanner(),
                createCategoriesSection(),
                createPopularSection()
        );
    }

    // ================= RESTAURANTS =================

    private void showRestaurants() {

        content.getChildren().clear();
        content.setSpacing(14);
        content.setPadding(new Insets(18, 20, 18, 20));

        HBox heading = new HBox(12);
        heading.setAlignment(Pos.CENTER_LEFT);

        Label headingIcon = new Label("♜");
        headingIcon.setStyle(
                "-fx-font-size: 24px;" +
                        "-fx-background-color: #e7dacc;" +
                        "-fx-background-radius: 14px;" +
                        "-fx-padding: 9px;"
        );

        VBox headingText = new VBox(3);

        Label title = createSectionTitle("Restaurants");

        Label subtitle = new Label(
                "Browse and order from your favorite restaurants"
        );
        subtitle.setStyle(
                "-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";"
        );

        headingText.getChildren().addAll(title, subtitle);
        heading.getChildren().addAll(headingIcon, headingText);

        HBox searchRow = new HBox(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        TextField search = new TextField();
        search.setPromptText("⌕   Search for a restaurant...");
        search.setPrefHeight(38);

        search.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 12px;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 12px;" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 0 12px;"
        );

        HBox.setHgrow(search, Priority.ALWAYS);

        ComboBox<String> filter = new ComboBox<>();
        filter.getItems().addAll("Open Now", "All Restaurants");
        filter.setValue("Open Now");
        filter.setPrefWidth(125);
        filter.setMinWidth(125);
        filter.setPrefHeight(38);

        searchRow.getChildren().addAll(search, filter);

        // Restaurants Grid
        GridPane grid = new GridPane();

        grid.setHgap(12);
        grid.setVgap(12);
        grid.setMaxWidth(Double.MAX_VALUE);

        for (int i = 0; i < 3; i++) {

            ColumnConstraints column = new ColumnConstraints();

            column.setPercentWidth(33.333);
            column.setHgrow(Priority.ALWAYS);
            column.setMinWidth(0);

            grid.getColumnConstraints().add(column);
        }

        VBox[] cards = {

                createRestaurantCard(
                        "Burger House",
                        "Burgers • Fast Food",
                        "4.7",
                        "25 - 35 min",
                        "burgere.png",
                        "🍔"
                ),

                createRestaurantCard(
                        "Pizza Land",
                        "Pizza • Italian",
                        "4.5",
                        "30 - 45 min",
                        "resturant.png",
                        "🍕"
                ),

                createRestaurantCard(
                        "Pasta Bella",
                        "Pasta • Italian",
                        "4.6",
                        "25 - 40 min",
                        "pasta.png",
                        "🍝"
                ),

                createRestaurantCard(
                        "Green Bowl",
                        "Healthy • Salads",
                        "4.8",
                        "20 - 35 min",
                        "chicken.png",
                        "🥗"
                ),

                createRestaurantCard(
                        "The Coffee Spot",
                        "Coffee • Desserts",
                        "4.4",
                        "15 - 30 min",
                        "coffee.png",
                        "☕"
                ),

                createRestaurantCard(
                        "Shawarma City",
                        "Shawarma • Middle Eastern",
                        "4.6",
                        "20 - 35 min",
                        "chicken.png",
                        "🌯"
                )
        };

        for (int i = 0; i < cards.length; i++) {

            grid.add(cards[i], i % 3, i / 3);

            GridPane.setHgrow(cards[i], Priority.ALWAYS);
            GridPane.setFillWidth(cards[i], true);
        }

        // Search functionality
        search.textProperty().addListener((obs, oldValue, newValue) -> {

            String query = newValue.toLowerCase().trim();

            for (VBox card : cards) {

                String name = card.getUserData().toString().toLowerCase();

                boolean match = name.contains(query);

                card.setVisible(match);
                card.setManaged(match);
            }
        });

        content.getChildren().addAll(
                heading,
                searchRow,
                grid
        );
    }

    // ================= RESTAURANT CARD =================

    private VBox createRestaurantCard(String name,
                                      String category,
                                      String rating,
                                      String deliveryTime,
                                      String imageFile,
                                      String icon) {

        VBox card = new VBox(5);

        card.setUserData(name);
        card.setPadding(new Insets(0, 0, 8, 0));

        card.setMaxWidth(Double.MAX_VALUE);
        card.setMinWidth(0);

        card.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 15px;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 15px;"
        );

        // Image Area
        StackPane imageArea = new StackPane();

        imageArea.setPrefHeight(100);
        imageArea.setMinHeight(100);
        imageArea.setMaxHeight(100);
        imageArea.setMaxWidth(Double.MAX_VALUE);

        ImageView imageView = createImage(imageFile, 280, 100);

        if (imageView.getImage() != null) {

            // Make image responsive
            imageView.fitWidthProperty().bind(imageArea.widthProperty());

            if (imageView.getClip() instanceof Rectangle) {

                Rectangle clip = (Rectangle) imageView.getClip();

                clip.widthProperty().bind(imageArea.widthProperty());
            }

            imageArea.getChildren().add(imageView);

        } else {

            Label fallback = new Label(icon);
            fallback.setStyle("-fx-font-size: 40px;");

            imageArea.getChildren().add(fallback);
        }

        // Open Label
        Label open = new Label("● Open");

        open.setStyle(
                "-fx-background-color: #31965c;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 15px;" +
                        "-fx-padding: 4px 8px;" +
                        "-fx-font-size: 9px;" +
                        "-fx-font-weight: bold;"
        );

        StackPane.setAlignment(open, Pos.TOP_RIGHT);
        StackPane.setMargin(open, new Insets(7));

        imageArea.getChildren().add(open);

        // Details
        VBox details = new VBox(5);

        details.setPadding(new Insets(9, 9, 0, 9));

        Label restaurantName = new Label(name);

        restaurantName.setWrapText(true);

        restaurantName.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        Label restaurantCategory = new Label(category);

        restaurantCategory.setWrapText(true);

        restaurantCategory.setStyle(
                "-fx-font-size: 10px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        // Rating and Delivery
        HBox info = new HBox(6);

        info.setAlignment(Pos.CENTER_LEFT);

        Label ratingLabel = new Label("★ " + rating);

        ratingLabel.setStyle(
                "-fx-font-size: 10px;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        Label delivery = new Label("♧ " + deliveryTime);

        delivery.setStyle(
                "-fx-font-size: 10px;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        info.getChildren().addAll(ratingLabel, delivery);

        // View Menu Button
        Button viewMenu = new Button("View Menu  ›");

        viewMenu.setMaxWidth(Double.MAX_VALUE);
        viewMenu.setPrefHeight(30);
        viewMenu.setMinHeight(30);

        viewMenu.setStyle(
                "-fx-background-color: " + GREEN + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"
        );

        viewMenu.setOnAction(e ->
                showSectionMessage(
                        name,
                        "Welcome to " + name + "! Menu coming soon."
                )
        );

        details.getChildren().addAll(
                restaurantName,
                restaurantCategory,
                info,
                viewMenu
        );

        card.getChildren().addAll(
                imageArea,
                details
        );

        return card;
    }

    // ================= BANNER =================

    private StackPane createBanner() {

        StackPane banner = new StackPane();
        banner.setPrefSize(740, 180);
        banner.setMinSize(740, 180);
        banner.setMaxSize(740, 180);

        InputStream stream =
                getClass().getResourceAsStream("/background.png");

        if (stream != null) {
            Image image = new Image(stream);
            ImageView imageView = new ImageView(image);

            imageView.setFitWidth(740);
            imageView.setFitHeight(180);
            imageView.setPreserveRatio(false);

            Rectangle clip = new Rectangle(740, 180);
            clip.setArcWidth(16);
            clip.setArcHeight(16);
            imageView.setClip(clip);

            banner.getChildren().add(imageView);
        }

        return banner;
    }

    // ================= CATEGORIES =================

    private VBox createCategoriesSection() {

        VBox section = new VBox(9);

        HBox heading = new HBox();
        heading.setAlignment(Pos.CENTER_LEFT);

        Label title = createSectionTitle("Available Categories");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button viewAll = createLightButton("View All →");
        viewAll.setOnAction(e -> showAllCategories());

        heading.getChildren().addAll(title, spacer, viewAll);

        Label subtitle = new Label("Explore our delicious variety.");
        subtitle.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 12px;");

        HBox cards = new HBox(12);
        cards.setAlignment(Pos.CENTER_LEFT);

        cards.getChildren().addAll(
                createCategoryCard("🍔", "Burgers", "burgere.png"),
                createCategoryCard("🍕", "Pizza", "resturant.png"),
                createCategoryCard("🍝", "Pasta", "pasta.png"),
                createCategoryCard("🌯", "Shawarma", "chicken.png"),
                createCategoryCard("☕", "Coffee", "coffee.png")
        );

        section.getChildren().addAll(heading, subtitle, cards);
        return section;
    }

    private VBox createCategoryCard(String emoji,
                                    String name,
                                    String fileName) {

        VBox card = new VBox(6);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(9));
        card.setPrefWidth(125);
        card.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 12px;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 12px;"
        );

        ImageView image = createImage(fileName, 75, 48);

        if (image.getImage() != null) {
            card.getChildren().add(image);
        } else {
            card.getChildren().add(new Label(emoji));
        }

        Label label = new Label(name);
        label.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        card.getChildren().add(label);
        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    private void showAllCategories() {

        content.getChildren().clear();

        Button back = createLightButton("← Back to Home");
        back.setOnAction(e -> {
            selectMenu(homeButton);
            showHome();
        });

        FlowPane cards = new FlowPane();
        cards.setHgap(18);
        cards.setVgap(18);

        cards.getChildren().addAll(
                createCategoryCard("🍔", "Burgers", "burgere.png"),
                createCategoryCard("🍕", "Pizza", "resturant.png"),
                createCategoryCard("🍝", "Pasta", "pasta.png"),
                createCategoryCard("🌯", "Shawarma", "chicken.png"),
                createCategoryCard("☕", "Coffee", "coffee.png")
        );

        content.getChildren().addAll(
                back,
                createSectionTitle("All Available Categories"),
                cards
        );
    }

    // ================= POPULAR MEALS =================

    private VBox createPopularSection() {

        VBox section = new VBox(9);

        HBox heading = new HBox();
        heading.setAlignment(Pos.CENTER_LEFT);

        Label title = createSectionTitle("Most Ordered");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button viewAll = createLightButton("View All →");
        viewAll.setOnAction(e -> {
            selectMenu(mealsButton);
            showAllPopular();
        });

        heading.getChildren().addAll(title, spacer, viewAll);

        HBox cards = new HBox(12);
        cards.setAlignment(Pos.CENTER_LEFT);

        cards.getChildren().addAll(
                createPopularCard("Grilled Chicken",
                        "Chicken, rice & salad", "$6.50", "chicken.png"),
                createPopularCard("Pasta Alfredo",
                        "Creamy pasta with chicken", "$5.50", "pasta.png"),
                createPopularCard("Chicken Shawarma",
                        "Fresh shawarma wrap", "$4.00", "burgere.png"),
                createPopularCard("Margherita Pizza",
                        "Tomato sauce & cheese", "$6.00", "resturant.png")
        );

        section.getChildren().addAll(heading, cards);
        return section;
    }

    private VBox createPopularCard(String name,
                                   String description,
                                   String price,
                                   String fileName) {

        VBox card = new VBox(6);
        card.setPadding(new Insets(9));
        card.setPrefWidth(170);
        card.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 12px;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 12px;"
        );

        ImageView image = createImage(fileName, 150, 75);

        if (image.getImage() != null) {
            card.getChildren().add(image);
        }

        Label mealName = new Label(name);
        mealName.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        Label details = new Label(description);
        details.setWrapText(true);
        details.setStyle(
                "-fx-font-size: 10px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        HBox bottom = new HBox();
        bottom.setAlignment(Pos.CENTER_LEFT);

        Label mealPrice = new Label(price);
        mealPrice.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + GREEN + ";"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button add = new Button("+");
        add.setPrefSize(29, 29);
        add.setStyle(
                "-fx-background-color: " + GREEN + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 50%;" +
                        "-fx-font-size: 16px;" +
                        "-fx-cursor: hand;"
        );

        add.setOnAction(e -> {

            double priceValue = Double.parseDouble(
                    price.replace("$", "").trim()
            );

            OrdersPage.addMeal(name, priceValue, fileName);

            add.setText("✓");
            add.setDisable(true);
        });

        bottom.getChildren().addAll(mealPrice, spacer, add);
        card.getChildren().addAll(mealName, details, bottom);

        return card;
    }

    private void showAllPopular() {

        content.getChildren().clear();
        content.setSpacing(15);

        Button back = createLightButton("← Back to Home");
        back.setOnAction(e -> {
            selectMenu(homeButton);
            showHome();
        });

        FlowPane cards = new FlowPane();
        cards.setHgap(15);
        cards.setVgap(15);

        cards.getChildren().addAll(
                createPopularCard("Grilled Chicken",
                        "Chicken, rice & salad", "$6.50", "chicken.png"),
                createPopularCard("Pasta Alfredo",
                        "Creamy pasta with chicken", "$5.50", "pasta.png"),
                createPopularCard("Chicken Shawarma",
                        "Fresh shawarma wrap", "$4.00", "burgere.png"),
                createPopularCard("Margherita Pizza",
                        "Tomato sauce & cheese", "$6.00", "resturant.png"),
                createPopularCard("Coffee",
                        "Fresh hot coffee", "$2.50", "coffee.png")
        );

        content.getChildren().addAll(
                back,
                createSectionTitle("All Popular Meals"),
                cards
        );
    }

    // ================= COMMON =================

    private Label createSectionTitle(String text) {

        Label title = new Label(text);
        title.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 21px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        return title;
    }

    private Button createLightButton(String text) {

        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-text-fill: " + TEXT + ";" +
                        "-fx-background-radius: 18px;" +
                        "-fx-padding: 8px 14px;" +
                        "-fx-font-size: 11px;" +
                        "-fx-cursor: hand;"
        );

        return button;
    }

    private void showSectionMessage(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}