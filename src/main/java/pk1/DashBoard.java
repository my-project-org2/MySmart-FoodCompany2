package pk1;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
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

    public void showDashboard(Stage stage) {

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + CREAM + ";");

        HBox topBar = createTopBar();
        VBox sidebar = createSidebar(stage);

        content = new VBox(22);
        content.setPadding(new Insets(25));
        content.setStyle("-fx-background-color: " + CREAM + ";");

        content.getChildren().addAll(
                createBanner(),
                createCategoriesSection(),
                createPopularSection()
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background: " + CREAM + ";" +
                        "-fx-background-color: " + CREAM + ";" +
                        "-fx-border-color: transparent;"
        );

        root.setTop(topBar);
        root.setLeft(sidebar);
        root.setCenter(scrollPane);

        Scene scene = new Scene(root, 1200, 750);

        stage.setTitle("Smart Food Delivery");
        stage.setMinWidth(950);
        stage.setMinHeight(650);
        stage.setScene(scene);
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
        topBar.setPadding(new Insets(12, 30, 12, 30));
        topBar.setStyle(
                "-fx-background-color: " + CREAM + ";" +
                        "-fx-border-color: transparent transparent " +
                        BORDER + " transparent;"
        );

        Label logo = new Label("♨");
        logo.setStyle(
                "-fx-font-size: 35px;" +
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
        logoBox.setMinWidth(350);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label notification = new Label("♧");
        notification.setStyle("-fx-font-size: 23px; -fx-text-fill: " + GREEN + ";");

        Button profile = new Button("♙   Hello,\n      Customer ⌄");
        profile.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 13px;" +
                        "-fx-cursor: hand;"
        );

        topBar.getChildren().addAll(
                logoBox, spacer, notification, profile
        );

        return topBar;
    }

    // ================= SIDEBAR =================

    private VBox createSidebar(Stage stage) {

        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(35, 13, 20, 13));
        sidebar.setPrefWidth(205);
        sidebar.setStyle("-fx-background-color: " + GREEN + ";");

        homeButton = createMenuButton("⌂", "Home", true);
        restaurantsButton = createMenuButton("♜", "Restaurants", false);

        Button meals = createMenuButton("♨", "Meals", false);
        Button favorites = createMenuButton("♡", "Favorites", false);
        Button orders = createMenuButton("▤", "Orders", false);
        Button profile = createMenuButton("♙", "Profile", false);

        homeButton.setOnAction(e -> {
            selectMenu(homeButton);
            showHome();
        });

        restaurantsButton.setOnAction(e -> {
            selectMenu(restaurantsButton);
            showRestaurants();
        });

        meals.setOnAction(e -> showAllPopular());

        favorites.setOnAction(e ->
                showSectionMessage("Favorites",
                        "Your favorite meals will appear here.")
        );

        orders.setOnAction(e ->
                showSectionMessage("Orders",
                        "Your orders will appear here.")
        );

        profile.setOnAction(e ->
                showSectionMessage("Profile",
                        "Your customer profile.")
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label decoration = new Label("♧\nGood Food\nBetter Mood");
        decoration.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 17px;" +
                        "-fx-text-fill: " + CREAM + ";"
        );
        decoration.setPadding(new Insets(15));

        Button logout = createMenuButton("↪", "Log Out", false);

        logout.setOnAction(e -> {
            try {
                new LoginFrame().start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        sidebar.getChildren().addAll(
                homeButton,
                restaurantsButton,
                meals,
                favorites,
                orders,
                profile,
                spacer,
                decoration,
                logout
        );

        return sidebar;
    }

    private Button createMenuButton(String icon,
                                    String text,
                                    boolean selected) {

        Button button = new Button(icon + "     " + text);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(52);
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

    private void selectMenu(Button selected) {
        setMenuStyle(homeButton, false);
        setMenuStyle(restaurantsButton, false);
        setMenuStyle(selected, true);
    }

    // ================= HOME =================

    private void showHome() {

        content.getChildren().clear();

        content.getChildren().addAll(
                createBanner(),
                createCategoriesSection(),
                createPopularSection()
        );
    }

    // ================= RESTAURANTS PAGE =================

    private void showRestaurants() {

        content.getChildren().clear();
        content.setSpacing(22);
        content.setPadding(new Insets(30, 35, 30, 35));

        // Page heading
        HBox heading = new HBox(15);
        heading.setAlignment(Pos.CENTER_LEFT);

        Label headingIcon = new Label("♜");
        headingIcon.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-background-color: #e7dacc;" +
                        "-fx-background-radius: 14px;" +
                        "-fx-padding: 12px;"
        );

        VBox headingText = new VBox(5);

        Label title = new Label("Restaurants");
        title.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 30px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        Label subtitle = new Label(
                "Browse and order from your favorite restaurants"
        );
        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        headingText.getChildren().addAll(title, subtitle);
        heading.getChildren().addAll(headingIcon, headingText);

        // Search and filter
        HBox searchRow = new HBox(20);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        TextField search = new TextField();
        search.setPromptText("⌕   Search for a restaurant...");
        search.setPrefHeight(48);
        search.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-background-radius: 12px;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 12px;" +
                        "-fx-font-size: 14px;" +
                        "-fx-padding: 0 18px;"
        );

        HBox.setHgrow(search, Priority.ALWAYS);

        ComboBox<String> filter = new ComboBox<>();
        filter.getItems().addAll(
                "Open Now",
                "All Restaurants"
        );
        filter.setValue("Open Now");
        filter.setPrefWidth(150);
        filter.setPrefHeight(48);
        filter.setStyle(
                "-fx-background-color: " + CREAM + ";" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 12px;" +
                        "-fx-background-radius: 12px;"
        );

        searchRow.getChildren().addAll(search, filter);

        // Restaurant cards
        GridPane grid = new GridPane();
        grid.setHgap(22);
        grid.setVgap(24);

        for (int i = 0; i < 3; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(33.33);
            column.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(column);
        }

        VBox[] cards = {
                createRestaurantCard(
                        "Burger House", "Burgers • Fast Food",
                        "4.7", "25 - 35 min", "burgere.png", "🍔"
                ),
                createRestaurantCard(
                        "Pizza Land", "Pizza • Italian",
                        "4.5", "30 - 45 min", "resturant.png", "🍕"
                ),
                createRestaurantCard(
                        "Pasta Bella", "Pasta • Italian",
                        "4.6", "25 - 40 min", "pasta.png", "🍝"
                ),
                createRestaurantCard(
                        "Green Bowl", "Healthy • Salads",
                        "4.8", "20 - 35 min", "chicken.png", "🥗"
                ),
                createRestaurantCard(
                        "The Coffee Spot", "Coffee • Desserts",
                        "4.4", "15 - 30 min", "coffee.png", "☕"
                ),
                createRestaurantCard(
                        "Shawarma City", "Shawarma • Middle Eastern",
                        "4.6", "20 - 35 min", "chicken.png", "🌯"
                )
        };

        for (int i = 0; i < cards.length; i++) {
            grid.add(cards[i], i % 3, i / 3);
            GridPane.setHgrow(cards[i], Priority.ALWAYS);
        }

        // Search functionality
        search.textProperty().addListener((obs, oldValue, newValue) -> {
            String query = newValue.toLowerCase().trim();

            for (VBox card : cards) {
                String name = card.getUserData().toString()
                        .toLowerCase();

                card.setVisible(name.contains(query));
                card.setManaged(name.contains(query));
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

        VBox card = new VBox(9);
        card.setUserData(name);
        card.setPadding(new Insets(0, 0, 14, 0));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 15px;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 15px;"
        );

        // Image and Open label
        StackPane imageArea = new StackPane();
        imageArea.setPrefHeight(145);
        imageArea.setMinHeight(145);
        imageArea.setMaxHeight(145);

        ImageView imageView = createImage(imageFile, 370, 145);

        if (imageView.getImage() != null) {
            imageArea.getChildren().add(imageView);
        } else {
            Label fallback = new Label(icon);
            fallback.setStyle("-fx-font-size: 55px;");
            imageArea.getChildren().add(fallback);
        }

        StackPane.setAlignment(imageView, Pos.CENTER);

        Label open = new Label("●  Open");
        open.setStyle(
                "-fx-background-color: #31965c;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 15px;" +
                        "-fx-padding: 6px 12px;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;"
        );

        StackPane.setAlignment(open, Pos.TOP_RIGHT);
        StackPane.setMargin(open, new Insets(12));

        // Circular restaurant icon
        Label restaurantIcon = new Label(icon);
        restaurantIcon.setAlignment(Pos.CENTER);
        restaurantIcon.setMinSize(65, 65);
        restaurantIcon.setMaxSize(65, 65);
        restaurantIcon.setStyle(
                "-fx-background-color: " + GREEN + ";" +
                        "-fx-background-radius: 40px;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 25px;" +
                        "-fx-border-color: white;" +
                        "-fx-border-width: 2px;" +
                        "-fx-border-radius: 40px;"
        );

        StackPane.setAlignment(restaurantIcon, Pos.BOTTOM_LEFT);
        StackPane.setMargin(restaurantIcon, new Insets(0, 0, -18, 18));

        imageArea.getChildren().addAll(open, restaurantIcon);

        // Restaurant details
        VBox details = new VBox(7);
        details.setPadding(new Insets(23, 18, 0, 18));

        Label restaurantName = new Label(name);
        restaurantName.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        Label restaurantCategory = new Label(category);
        restaurantCategory.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        HBox info = new HBox(12);
        info.setAlignment(Pos.CENTER_LEFT);

        Label ratingLabel = new Label("★  " + rating);
        ratingLabel.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        Label separator = new Label("|");
        separator.setTextFill (Color.web(BORDER));

        Label delivery = new Label("♧  " + deliveryTime);
        delivery.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        info.getChildren().addAll(
                ratingLabel, separator, delivery
        );

        Button viewMenu = new Button("View Menu  ›");
        viewMenu.setMaxWidth(Double.MAX_VALUE);
        viewMenu.setPrefHeight(38);
        viewMenu.setStyle(
                "-fx-background-color: " + GREEN + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-font-size: 13px;" +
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

        card.getChildren().addAll(imageArea, details);

        return card;
    }

    // ================= BANNER =================

    private StackPane createBanner() {

        StackPane banner = new StackPane();
        banner.setPrefSize(740, 215);
        banner.setMinSize(740, 215);
        banner.setMaxSize(740, 215);

        InputStream stream =
                getClass().getResourceAsStream("/background.png");

        if (stream != null) {
            Image image = new Image(stream);
            ImageView imageView = new ImageView(image);

            imageView.setFitWidth(740);
            imageView.setFitHeight(215);
            imageView.setPreserveRatio(false);

            Rectangle clip = new Rectangle(740, 215);
            clip.setArcWidth(16);
            clip.setArcHeight(16);
            imageView.setClip(clip);

            banner.getChildren().add(imageView);
        }

        return banner;
    }

    // ================= CATEGORIES =================

    private VBox createCategoriesSection() {

        VBox section = new VBox(12);

        HBox heading = new HBox();
        heading.setAlignment(Pos.CENTER_LEFT);

        Label title = createSectionTitle("Available Categories");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button viewAll = createLightButton("View All →");
        viewAll.setOnAction(e -> showAllCategories());

        heading.getChildren().addAll(title, spacer, viewAll);

        Label subtitle = new Label("Explore our delicious variety.");
        subtitle.setStyle("-fx-text-fill: " + MUTED + ";");

        HBox cards = new HBox(12);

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

        VBox card = new VBox(8);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(12));
        card.setPrefWidth(125);
        card.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 12px;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 12px;"
        );

        ImageView image = createImage(fileName, 75, 55);

        if (image.getImage() != null) {
            card.getChildren().add(image);
        } else {
            card.getChildren().add(new Label(emoji));
        }

        Label label = new Label(name);
        label.setStyle("-fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");

        card.getChildren().add(label);
        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    private void showAllCategories() {

        content.getChildren().clear();

        Button back = createLightButton("← Back to Home");
        back.setOnAction(e -> showHome());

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

        VBox section = new VBox(12);

        HBox heading = new HBox();
        heading.setAlignment(Pos.CENTER_LEFT);

        Label title = createSectionTitle("Most Ordered");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button viewAll = createLightButton("View All →");
        viewAll.setOnAction(e -> showAllPopular());

        heading.getChildren().addAll(title, spacer, viewAll);

        HBox cards = new HBox(12);

        cards.getChildren().addAll(
                createPopularCard("Grilled Chicken", "Chicken, rice & salad",
                        "$6.50", "chicken.png"),
                createPopularCard("Pasta Alfredo", "Creamy pasta with chicken",
                        "$5.50", "pasta.png"),
                createPopularCard("Chicken Shawarma", "Fresh shawarma wrap",
                        "$4.00", "burgere.png"),
                createPopularCard("Margherita Pizza", "Tomato sauce & cheese",
                        "$6.00", "resturant.png")
        );

        section.getChildren().addAll(heading, cards);
        return section;
    }

    private VBox createPopularCard(String name,
                                   String description,
                                   String price,
                                   String fileName) {

        VBox card = new VBox(8);
        card.setPadding(new Insets(10));
        card.setPrefWidth(170);
        card.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 12px;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 12px;"
        );

        ImageView image = createImage(fileName, 150, 90);

        if (image.getImage() != null) {
            card.getChildren().add(image);
        }

        Label mealName = new Label(name);
        mealName.setStyle("-fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");

        Label details = new Label(description);
        details.setWrapText(true);
        details.setStyle("-fx-font-size: 10px; -fx-text-fill: " + MUTED + ";");

        HBox bottom = new HBox();
        bottom.setAlignment(Pos.CENTER_LEFT);

        Label mealPrice = new Label(price);
        mealPrice.setStyle("-fx-font-weight: bold; -fx-text-fill: " + GREEN + ";");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button add = new Button("+");
        add.setStyle(
                "-fx-background-color: " + GREEN + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 20px;"
        );

        add.setOnAction(e ->
                showSectionMessage("Add to Cart", name + " selected.")
        );

        bottom.getChildren().addAll(mealPrice, spacer, add);
        card.getChildren().addAll(mealName, details, bottom);

        return card;
    }

    private void showAllPopular() {

        content.getChildren().clear();

        Button back = createLightButton("← Back to Home");
        back.setOnAction(e -> showHome());

        FlowPane cards = new FlowPane();
        cards.setHgap(15);
        cards.setVgap(15);

        cards.getChildren().addAll(
                createPopularCard("Grilled Chicken", "Chicken, rice & salad", "$6.50", "chicken.png"),
                createPopularCard("Pasta Alfredo", "Creamy pasta with chicken", "$5.50", "pasta.png"),
                createPopularCard("Chicken Shawarma", "Fresh shawarma wrap", "$4.00", "burgere.png"),
                createPopularCard("Margherita Pizza", "Tomato sauce & cheese", "$6.00", "resturant.png"),
                createPopularCard("Coffee", "Fresh hot coffee", "$2.50", "coffee.png")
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