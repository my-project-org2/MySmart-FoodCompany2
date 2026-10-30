package pk1;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class DashBoard {

    private static final String GREEN = "#3b302a";
    private static final String DARK_GREEN = "#3b302a";
    private static final String CREAM = "#d6ccc2";
    private static final String WHITE = "#eae0d5";
    private static final String TEXT = "#2c221e";
    private static final String MUTED = "#6e615b";
    private static final String BORDER = "#b5a89e";

    private VBox content;

    public void showDashboard(Stage stage) {

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + CREAM + ";");

        // TOP BAR
        HBox topBar = createTopBar();

        // SIDE MENU
        VBox sidebar = createSidebar(stage);

        // MAIN CONTENT
        content = new VBox(25);
        content.setPadding(new Insets(25));
        content.setStyle("-fx-background-color: " + CREAM + ";");

        content.getChildren().addAll(
                createBanner(),
                createRestaurantsSection(),
                createMealsSection()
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

        Scene scene = new Scene(root, 1100, 700);

        stage.setTitle("Smart Food Delivery - Customer Dashboard");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
        stage.centerOnScreen();

    }

    // ================= TOP BAR =================

    private HBox createTopBar() {

        HBox topBar = new HBox(20);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15, 30, 15, 30));
        topBar.setStyle(
                "-fx-background-color: " + CREAM + ";" +
                        "-fx-border-color: transparent transparent " + BORDER + " transparent;"
        );

        Label logo = new Label("♨");
        logo.setStyle(
                "-fx-font-size: 38px;" +
                        "-fx-text-fill: " + GREEN + ";"
        );

        VBox brand = new VBox(2);

        Label brandName = new Label("Smart Food Delivery");
        brandName.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 23px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + GREEN + ";"
        );

        Label slogan = new Label("Good Food. Closer to You.");
        slogan.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        brand.getChildren().addAll(brandName, slogan);

        HBox logoBox = new HBox(12, logo, brand);
        logoBox.setAlignment(Pos.CENTER_LEFT);
        logoBox.setMinWidth(330);

        TextField search = new TextField();
        search.setPromptText("⌕   Search for restaurants or meals...");
        search.setPrefHeight(43);
        search.setMaxWidth(480);
        search.setStyle(
                "-fx-background-color: #EFEBE1;" +
                        "-fx-background-radius: 25px;" +
                        "-fx-border-radius: 25px;" +
                        "-fx-border-color: transparent;" +
                        "-fx-padding: 0 18px;" +
                        "-fx-font-size: 13px;"
        );

        HBox.setHgrow(search, Priority.ALWAYS);

        Label location = new Label("⌖  Jenin  ▾");
        location.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        Button profile = new Button("♙  ▾");
        profile.setStyle(
                "-fx-background-color: " + GREEN + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 25px;" +
                        "-fx-font-size: 17px;" +
                        "-fx-cursor: hand;"
        );

        topBar.getChildren().addAll(
                logoBox, search, location, profile
        );

        return topBar;
    }

    // ================= SIDE BAR =================

    private VBox createSidebar(Stage stage) {

        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(25, 15, 25, 15));
        sidebar.setPrefWidth(225);
        sidebar.setStyle(
                "-fx-background-color: #F3F0E8;" +
                        "-fx-border-color: transparent " + BORDER + " transparent transparent;"
        );

        Button home = createMenuButton("⌂", "Home", true);
        Button restaurants = createMenuButton("♜", "Restaurants", false);
        Button meals = createMenuButton("♨", "Meals", false);
        Button favorites = createMenuButton("♡", "Favorites", false);
        Button orders = createMenuButton("🛒", "My Orders", false);
        Button profile = createMenuButton("♙", "Profile", false);
        Button settings = createMenuButton("⚙", "Settings", false);

        home.setOnAction(e -> showHome());

        restaurants.setOnAction(e ->
                showSectionMessage("Restaurants", "Browse all available restaurants.")
        );

        meals.setOnAction(e ->
                showSectionMessage("Meals", "Explore all available meals.")
        );

        favorites.setOnAction(e ->
                showSectionMessage("Favorites", "Your favorite meals will appear here.")
        );

        orders.setOnAction(e ->
                showSectionMessage("My Orders", "Your orders and delivery status will appear here.")
        );

        profile.setOnAction(e ->
                showSectionMessage("Profile", "Your customer profile.")
        );

        settings.setOnAction(e ->
                showSectionMessage("Settings", "Dashboard settings.")
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label decoration = new Label(
                "Good Food\nCloser to You.  ♡"
        );
        decoration.setAlignment(Pos.CENTER);
        decoration.setMaxWidth(Double.MAX_VALUE);
        decoration.setPadding(new Insets(25, 5, 15, 5));
        decoration.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 19px;" +
                        "-fx-font-style: italic;" +
                        "-fx-text-fill: " + GREEN + ";"
        );

        Button logout = createMenuButton("↪", "Log Out", false);
        logout.setOnAction(e -> {
            stage.setScene(null);
            try {
                new LoginFrame().start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        sidebar.getChildren().addAll(
                home,
                restaurants,
                meals,
                favorites,
                orders,
                profile,
                settings,
                spacer,
                decoration,
                logout
        );

        return sidebar;
    }

    private Button createMenuButton(
            String icon,
            String text,
            boolean selected
    ) {

        Button button = new Button(icon + "     " + text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(48);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(0, 15, 0, 18));
        button.setStyle(
                "-fx-background-color: " +
                        (selected ? GREEN : "transparent") + ";" +
                        "-fx-text-fill: " +
                        (selected ? WHITE : TEXT) + ";" +
                        "-fx-font-size: 14px;" +
                        "-fx-background-radius: 12px;" +
                        "-fx-cursor: hand;"
        );

        return button;
    }

    // ================= HOME CONTENT =================

    private void showHome() {

        content.getChildren().clear();

        content.getChildren().addAll(
                createBanner(),
                createRestaurantsSection(),
                createMealsSection()
        );
    }

    // ================= BANNER =================

    private HBox createBanner() {

        HBox banner = new HBox(20);
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.setPadding(new Insets(28, 35, 28, 35));
        banner.setMinHeight(180);
        banner.setStyle(
                "-fx-background-color: " + DARK_GREEN + ";" +
                        "-fx-background-radius: 18px;"
        );

        VBox textBox = new VBox(10);
        textBox.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label(
                "Delicious Food\nFrom Your Favorite Restaurants"
        );
        title.setWrapText(true);
        title.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 27px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        Label subtitle = new Label(
                "Explore the best restaurants and tasty meals\nnear you."
        );
        subtitle.setStyle(
                "-fx-font-size: 15px;" +
                        "-fx-text-fill: #F0EEE5;"
        );

        textBox.getChildren().addAll(title, subtitle);
        HBox.setHgrow(textBox, Priority.ALWAYS);

        Label foodImage = new Label("🍗  🥗  🍅");
        foodImage.setStyle("-fx-font-size: 55px;");

        banner.getChildren().addAll(textBox, foodImage);

        return banner;
    }

    // ================= RESTAURANTS SECTION =================

    private VBox createRestaurantsSection() {

        VBox section = new VBox(15);

        HBox heading = new HBox();
        heading.setAlignment(Pos.CENTER_LEFT);

        VBox titles = new VBox(3);

        Label title = createSectionTitle("♜   Open Restaurants");

        Label subtitle = new Label(
                "These restaurants are currently open and ready to serve you."
        );
        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        titles.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button viewAll = createLightButton("View All  →");

        heading.getChildren().addAll(titles, spacer, viewAll);

        HBox cards = new HBox(15);
        cards.getChildren().addAll(
                createRestaurantCard("🍔", "Burger House", "Burgers • Fast Food", "4.5 (352)"),
                createRestaurantCard("🍝", "Pasta Corner", "Italian • Pasta • Pizza", "4.7 (418)"),
                createRestaurantCard("🌯", "Shawarma Palace", "Arabic • Shawarma • Grill", "4.6 (521)"),
                createRestaurantCard("🥗", "Healthy Bites", "Salads • Healthy • Smoothies", "4.8 (276)")
        );

        section.getChildren().addAll(heading, cards);

        return section;
    }

    private VBox createRestaurantCard(
            String emoji,
            String name,
            String category,
            String rating
    ) {

        VBox card = new VBox(8);
        card.setPadding(new Insets(13));
        card.setPrefWidth(205);
        card.setMinWidth(150);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 13px;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 13px;"
        );

        Label image = new Label(emoji);
        image.setAlignment(Pos.CENTER);
        image.setMaxWidth(Double.MAX_VALUE);
        image.setPrefHeight(90);
        image.setStyle(
                "-fx-background-color: #E9E4D8;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-font-size: 45px;"
        );

        Label open = new Label("● Open");
        open.setStyle(
                "-fx-background-color: #E2EBDD;" +
                        "-fx-text-fill: " + GREEN + ";" +
                        "-fx-background-radius: 15px;" +
                        "-fx-padding: 4px 10px;" +
                        "-fx-font-size: 11px;"
        );

        Label restaurantName = new Label(name);
        restaurantName.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        Label type = new Label(category);
        type.setStyle(
                "-fx-font-size: 11px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        Label time = new Label("◷  Open 10:00 AM – 11:00 PM");
        time.setStyle(
                "-fx-font-size: 10px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        Label ratingLabel = new Label("★  " + rating);
        ratingLabel.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: #B88A24;"
        );

        Button menuButton = createGreenButton("View Menu");
        menuButton.setMaxWidth(Double.MAX_VALUE);
        menuButton.setOnAction(e ->
                showSectionMessage(name, "Menu for " + name + " will appear here.")
        );

        card.getChildren().addAll(
                image, open, restaurantName, type, time, ratingLabel, menuButton
        );

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // ================= MEALS SECTION =================

    private VBox createMealsSection() {

        VBox section = new VBox(15);

        HBox heading = new HBox();
        heading.setAlignment(Pos.CENTER_LEFT);

        VBox titles = new VBox(3);

        Label title = createSectionTitle("♨   Available Meals");

        Label subtitle = new Label(
                "Fresh and delicious meals, ready for you."
        );
        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        titles.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button viewAll = createLightButton("View All Meals  →");

        heading.getChildren().addAll(titles, spacer, viewAll);

        HBox cards = new HBox(15);

        cards.getChildren().addAll(
                createMealCard("🍗", "Grilled Chicken Plate", "Chicken, rice, salad", "$6.50"),
                createMealCard("🍝", "Pasta Alfredo", "Creamy pasta with chicken", "$5.50"),
                createMealCard("🌯", "Chicken Shawarma Wrap", "With fries and sauce", "$4.00"),
                createMealCard("🧆", "Falafel Plate", "Falafel, salad, tahini", "$3.50"),
                createMealCard("🍕", "Margherita Pizza", "Tomato sauce, cheese", "$6.00")
        );

        section.getChildren().addAll(heading, cards);

        return section;
    }

    private VBox createMealCard(
            String emoji,
            String name,
            String description,
            String price
    ) {

        VBox card = new VBox(7);
        card.setPadding(new Insets(12));
        card.setPrefWidth(175);
        card.setMinWidth(135);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 13px;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 13px;"
        );

        Label image = new Label(emoji);
        image.setAlignment(Pos.CENTER);
        image.setMaxWidth(Double.MAX_VALUE);
        image.setPrefHeight(90);
        image.setStyle(
                "-fx-background-color: #E9E4D8;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-font-size: 43px;"
        );

        Label mealName = new Label(name);
        mealName.setWrapText(true);
        mealName.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        Label details = new Label(description);
        details.setWrapText(true);
        details.setStyle(
                "-fx-font-size: 10px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        Label mealPrice = new Label(price);
        mealPrice.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + GREEN + ";"
        );

        Button addButton = createGreenButton("🛒  Add to Cart");
        addButton.setMaxWidth(Double.MAX_VALUE);

        addButton.setOnAction(e ->
                showSectionMessage(
                        "Added to Cart",
                        name + " has been added to your cart."
                )
        );

        card.getChildren().addAll(
                image, mealName, details, mealPrice, addButton
        );

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // ================= COMMON DESIGN =================

    private Label createSectionTitle(String text) {

        Label title = new Label(text);
        title.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 23px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        return title;
    }

    private Button createGreenButton(String text) {

        Button button = new Button(text);
        button.setPrefHeight(35);
        button.setStyle(
                "-fx-background-color: " + GREEN + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 20px;" +
                        "-fx-font-size: 11px;" +
                        "-fx-cursor: hand;"
        );

        return button;
    }

    private Button createLightButton(String text) {

        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: #EFEBE1;" +
                        "-fx-text-fill: " + TEXT + ";" +
                        "-fx-background-radius: 20px;" +
                        "-fx-padding: 9px 16px;" +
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