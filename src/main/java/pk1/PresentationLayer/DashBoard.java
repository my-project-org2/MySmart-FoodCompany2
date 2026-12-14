package pk1.PresentationLayer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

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

    // Restaurant currently being viewed.
    private String currentRestaurantName = null;

    private static final Map<String, FavoriteMeal> favoriteMeals =
            new LinkedHashMap<>();

    private static class FavoriteMeal {

        String name;
        String description;
        String price;
        String imageFile;

        FavoriteMeal(
                String name,
                String description,
                String price,
                String imageFile) {

            this.name = name;
            this.description = description;
            this.price = price;
            this.imageFile = imageFile;
        }
    }

    public static int getFavoriteCount() {
        return favoriteMeals.size();
    }

    // --------------------------------------------------
    // MAIN DASHBOARD
    // --------------------------------------------------

    public void showDashboard(Stage stage) {

        BorderPane root = new BorderPane();

        root.setStyle(
                "-fx-background-color: " + CREAM + ";"
        );

        HBox topBar = createTopBar();
        VBox sidebar = createSidebar(stage);

        content = new VBox(18);

        content.setPadding(new Insets(20));

        content.setStyle(
                "-fx-background-color: " + CREAM + ";"
        );

        OrdersPage.setBackToMealsAction(() -> {

            currentRestaurantName = null;

            selectMenu(mealsButton);

            showAllCategories();
        });

        content.getChildren().addAll(
                createBanner(),
                createCategoriesSection(),
                createPopularSection()
        );

        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setStyle(
                "-fx-background: " + CREAM + ";" +
                        "-fx-background-color: " + CREAM + ";" +
                        "-fx-border-color: transparent;"
        );

        root.setTop(topBar);
        root.setLeft(sidebar);
        root.setCenter(scrollPane);

        Scene scene = new Scene(root, 1050, 650);

        stage.setTitle("Smart Food Delivery");
        stage.setScene(scene);

        stage.setMaximized(false);
        stage.setResizable(false);

        stage.setWidth(1050);
        stage.setHeight(650);

        stage.show();
        stage.centerOnScreen();
    }

    // --------------------------------------------------
    // IMAGES
    // --------------------------------------------------

    private ImageView createImage(
            String fileName,
            double width,
            double height) {

        InputStream stream =
                getClass().getResourceAsStream("/" + fileName);

        if (stream == null) {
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

    private StackPane createRestaurantImageArea(
            String imageFile,
            String icon) {

        final double h = 110;

        StackPane area = new StackPane();

        area.setMinSize(0, h);
        area.setPrefSize(0, h);
        area.setMaxHeight(h);
        area.setMaxWidth(Double.MAX_VALUE);

        Rectangle clip = new Rectangle();

        clip.setArcWidth(30);
        clip.setArcHeight(30);

        clip.widthProperty().bind(
                area.widthProperty()
        );

        clip.setHeight(h + 20);

        area.setClip(clip);

        InputStream stream =
                getClass().getResourceAsStream("/" + imageFile);

        if (stream != null) {

            Image image = new Image(stream);

            ImageView iv = new ImageView(image);

            iv.setSmooth(true);
            iv.setPreserveRatio(false);

            iv.fitWidthProperty().bind(
                    area.widthProperty()
            );

            iv.setFitHeight(h);

            Runnable crop = () -> {

                double w = area.getWidth();

                if (w <= 0) {
                    return;
                }

                double imgW = image.getWidth();
                double imgH = image.getHeight();

                if (imgW <= 0 || imgH <= 0) {
                    return;
                }

                double target = w / h;

                if (imgW / imgH > target) {

                    double vw = imgH * target;

                    iv.setViewport(
                            new Rectangle2D(
                                    (imgW - vw) / 2,
                                    0,
                                    vw,
                                    imgH
                            )
                    );

                } else {

                    double vh = imgW / target;

                    iv.setViewport(
                            new Rectangle2D(
                                    0,
                                    (imgH - vh) / 2,
                                    imgW,
                                    vh
                            )
                    );
                }
            };

            area.widthProperty().addListener(
                    (o, a, b) -> crop.run()
            );

            crop.run();

            area.getChildren().add(iv);

        } else {

            Label fallback = new Label(icon);

            fallback.setStyle(
                    "-fx-font-size: 40px;"
            );

            area.getChildren().add(fallback);
        }

        return area;
    }

    // --------------------------------------------------
    // TOP BAR
    // --------------------------------------------------

    private HBox createTopBar() {

        HBox topBar = new HBox(20);

        topBar.setAlignment(Pos.CENTER_LEFT);

        topBar.setPadding(
                new Insets(10, 25, 10, 25)
        );

        topBar.setStyle(
                "-fx-background-color: " + CREAM + ";" +
                        "-fx-border-color: transparent transparent " +
                        BORDER + " transparent;"
        );

        topBar.getChildren().add(
                createLogoBox()
        );

        return topBar;
    }

    private HBox createLogoBox() {

        Label logo = new Label("♨");

        logo.setStyle(
                "-fx-font-size: 32px;" +
                        "-fx-text-fill: " + GREEN + ";"
        );

        Label brandName = new Label(
                "Smart Food Delivery"
        );

        brandName.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + GREEN + ";"
        );

        HBox logoBox = new HBox(
                12,
                logo,
                brandName
        );

        logoBox.setAlignment(Pos.CENTER_LEFT);

        return logoBox;
    }

    // --------------------------------------------------
    // SIDEBAR
    // --------------------------------------------------

    private VBox createSidebar(Stage stage) {

        VBox sidebar = new VBox(10);

        sidebar.setPadding(
                new Insets(25, 12, 18, 12)
        );

        sidebar.setPrefWidth(190);
        sidebar.setMinWidth(190);

        sidebar.setStyle(
                "-fx-background-color: " + GREEN + ";"
        );

        homeButton = createMenuButton(
                "⌂",
                "Home",
                true
        );

        restaurantsButton = createMenuButton(
                "♜",
                "Restaurants",
                false
        );

        mealsButton = createMenuButton(
                "♨",
                "Meals",
                false
        );

        favoritesButton = createMenuButton(
                "♡",
                "Favorites",
                false
        );

        ordersButton = createMenuButton(
                "▤",
                "Orders",
                false
        );

        profileButton = createMenuButton(
                "♙",
                "Profile",
                false
        );

        homeButton.setOnAction(e -> {

            currentRestaurantName = null;

            selectMenu(homeButton);
            showHome();
        });

        restaurantsButton.setOnAction(e -> {

            currentRestaurantName = null;

            selectMenu(restaurantsButton);
            showRestaurants();
        });

        mealsButton.setOnAction(e -> {

            currentRestaurantName = null;

            selectMenu(mealsButton);
            showAllCategories();
        });

        favoritesButton.setOnAction(e -> {

            currentRestaurantName = null;

            selectMenu(favoritesButton);
            showFavorites();
        });

        ordersButton.setOnAction(e -> {

            currentRestaurantName = null;

            selectMenu(ordersButton);

            content.getChildren().clear();
            content.setPadding(new Insets(20));
            content.setSpacing(15);

            content.getChildren().add(
                    OrdersPage.createView()
            );
        });

        profileButton.setOnAction(e -> {

            currentRestaurantName = null;

            selectMenu(profileButton);

            content.getChildren().clear();

            content.setPadding(new Insets(10));
            content.setSpacing(0);

            content.getChildren().add(
                    ProfilePage.createView()
            );
        });

        Region spacer = new Region();

        VBox.setVgrow(
                spacer,
                Priority.ALWAYS
        );

        Label decoration = new Label(
                "♧\nGood Food\nBetter Mood"
        );

        decoration.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 17px;" +
                        "-fx-text-fill: " + CREAM + ";"
        );

        decoration.setPadding(
                new Insets(12)
        );

        logoutButton = createMenuButton(
                "↪",
                "Log Out",
                false
        );

        logoutButton.setOnAction(e -> {

            try {

                stage.close();

                Stage loginStage = new Stage();

                LoginFrame loginFrame =
                        new LoginFrame();

                loginFrame.start(loginStage);

            } catch (Exception ex) {

                showAlert(
                        "Error",
                        "Unable to open the login screen."
                );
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

        return sidebar;
    }

    private Button createMenuButton(
            String icon,
            String text,
            boolean selected) {

        Button button = new Button(
                icon + " " + text
        );

        button.setMaxWidth(
                Double.MAX_VALUE
        );

        button.setPrefHeight(48);

        button.setAlignment(
                Pos.CENTER_LEFT
        );

        button.setPadding(
                new Insets(0, 12, 0, 15)
        );

        setMenuStyle(
                button,
                selected
        );

        return button;
    }

    private void setMenuStyle(
            Button button,
            boolean selected) {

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

                setMenuStyle(
                        button,
                        false
                );
            }
        }

        setMenuStyle(
                selected,
                true
        );
    }

    // --------------------------------------------------
    // HOME
    // --------------------------------------------------

    private void showHome() {

        currentRestaurantName = null;

        content.getChildren().clear();

        content.setSpacing(18);
        content.setPadding(new Insets(20));

        content.getChildren().addAll(
                createBanner(),
                createCategoriesSection(),
                createPopularSection()
        );
    }

    // --------------------------------------------------
    // RESTAURANTS PAGE
    // --------------------------------------------------

    private void showRestaurants() {

        currentRestaurantName = null;

        content.getChildren().clear();

        content.setSpacing(14);

        content.setPadding(
                new Insets(18, 20, 18, 20)
        );

        HBox heading = new HBox(12);

        heading.setAlignment(
                Pos.CENTER_LEFT
        );

        Label headingIcon = new Label("♜");

        headingIcon.setStyle(
                "-fx-font-size: 24px;" +
                        "-fx-background-color: #e7dacc;" +
                        "-fx-background-radius: 14px;" +
                        "-fx-padding: 9px;"
        );

        VBox headingText = new VBox(3);

        Label title = createSectionTitle(
                "Restaurants"
        );

        Label subtitle = new Label(
                "Browse and order from your favorite restaurants"
        );

        subtitle.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        headingText.getChildren().addAll(
                title,
                subtitle
        );

        heading.getChildren().addAll(
                headingIcon,
                headingText
        );

        HBox searchRow = new HBox(10);

        searchRow.setAlignment(
                Pos.CENTER_LEFT
        );

        TextField search = new TextField();

        search.setPromptText(
                "⌕ Search for a restaurant..."
        );

        search.setPrefHeight(38);

        search.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 12px;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 12px;" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 0 12px;"
        );

        HBox.setHgrow(
                search,
                Priority.ALWAYS
        );

        Label openOnly = new Label(
                "● Restaurant availability is shown on each card"
        );

        openOnly.setWrapText(true);

        openOnly.setStyle(
                "-fx-background-color: #e3f1e8;" +
                        "-fx-text-fill: #31965c;" +
                        "-fx-background-radius: 15px;" +
                        "-fx-padding: 8px 10px;" +
                        "-fx-font-size: 10px;"
        );

        searchRow.getChildren().addAll(
                search,
                openOnly
        );

        GridPane grid = new GridPane();

        grid.setHgap(12);
        grid.setVgap(12);

        grid.setMaxWidth(
                Double.MAX_VALUE
        );

        for (int i = 0; i < 3; i++) {

            ColumnConstraints column =
                    new ColumnConstraints();

            column.setPercentWidth(33.333);

            column.setHgrow(
                    Priority.ALWAYS
            );

            column.setMinWidth(0);

            grid.getColumnConstraints().add(
                    column
            );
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
                        "margherita.png",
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
                        "salad.png",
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

            grid.add(
                    cards[i],
                    i % 3,
                    i / 3
            );

            GridPane.setHgrow(
                    cards[i],
                    Priority.ALWAYS
            );

            GridPane.setFillWidth(
                    cards[i],
                    true
            );
        }

        search.textProperty().addListener(
                (obs, oldValue, newValue) -> {

                    String query =
                            newValue.toLowerCase().trim();

                    for (VBox card : cards) {

                        String name =
                                card.getUserData()
                                        .toString()
                                        .toLowerCase();

                        boolean match =
                                name.contains(query);

                        card.setVisible(match);
                        card.setManaged(match);
                    }
                }
        );

        content.getChildren().addAll(
                heading,
                searchRow,
                grid
        );
    }

    private VBox createRestaurantCard(
            String name,
            String category,
            String rating,
            String deliveryTime,
            String imageFile,
            String icon) {

        VBox card = new VBox(5);

        card.setUserData(name);

        card.setPadding(
                new Insets(0, 0, 8, 0)
        );

        card.setMaxWidth(
                Double.MAX_VALUE
        );

        card.setMinWidth(0);

        card.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 15px;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 15px;"
        );

        StackPane imageArea =
                createRestaurantImageArea(
                        imageFile,
                        icon
                );

        boolean isOpen =
                ManagerDashboard.isRestaurantOpen(name);

        Label statusLabel = new Label(
                isOpen ? "● Open" : "● Closed"
        );

        statusLabel.setStyle(
                "-fx-background-color: " +
                        (isOpen ? "#31965c" : "#b64b47") + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 15px;" +
                        "-fx-padding: 4px 8px;" +
                        "-fx-font-size: 9px;" +
                        "-fx-font-weight: bold;"
        );

        StackPane.setAlignment(
                statusLabel,
                Pos.TOP_RIGHT
        );

        StackPane.setMargin(
                statusLabel,
                new Insets(7)
        );

        imageArea.getChildren().add(
                statusLabel
        );

        VBox details = new VBox(5);

        details.setPadding(
                new Insets(9, 9, 0, 9)
        );

        Label restaurantName =
                new Label(name);

        restaurantName.setWrapText(true);

        restaurantName.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        Label restaurantCategory =
                new Label(category);

        restaurantCategory.setWrapText(true);

        restaurantCategory.setStyle(
                "-fx-font-size: 10px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        HBox info = new HBox(6);

        info.setAlignment(
                Pos.CENTER_LEFT
        );

        Label ratingLabel =
                new Label("★ " + rating);

        ratingLabel.setStyle(
                "-fx-font-size: 10px;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        Label delivery = new Label(
                "♧ " + deliveryTime
        );

        delivery.setStyle(
                "-fx-font-size: 10px;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        info.getChildren().addAll(
                ratingLabel,
                delivery
        );

        details.getChildren().addAll(
                restaurantName,
                restaurantCategory,
                info,
                createViewMenuButton(name)
        );

        card.getChildren().addAll(
                imageArea,
                details
        );

        return card;
    }

    private Button createViewMenuButton(
            String restaurantName) {

        Button viewMenu = new Button(
                "View Menu ›"
        );

        viewMenu.setMaxWidth(
                Double.MAX_VALUE
        );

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

        viewMenu.setOnAction(
                e -> showRestaurantMenu(restaurantName)
        );

        return viewMenu;
    }

    // --------------------------------------------------
    // HOME BANNER
    // --------------------------------------------------

    private StackPane createBanner() {

        StackPane banner = new StackPane();

        banner.setPrefSize(740, 180);
        banner.setMinSize(740, 180);
        banner.setMaxSize(740, 180);

        InputStream stream =
                getClass().getResourceAsStream(
                        "/background.png"
                );

        if (stream != null) {

            Image image = new Image(stream);

            ImageView imageView =
                    new ImageView(image);

            imageView.setFitWidth(740);
            imageView.setFitHeight(180);

            imageView.setPreserveRatio(false);

            Rectangle clip =
                    new Rectangle(740, 180);

            clip.setArcWidth(16);
            clip.setArcHeight(16);

            imageView.setClip(clip);

            banner.getChildren().add(
                    imageView
            );
        }

        return banner;
    }

    // --------------------------------------------------
    // CATEGORIES SECTION
    // --------------------------------------------------

    private VBox createCategoriesSection() {

        VBox section = new VBox(9);

        HBox heading = new HBox();

        heading.setAlignment(
                Pos.CENTER_LEFT
        );

        Label title = createSectionTitle(
                "Available Categories"
        );

        heading.getChildren().add(title);

        Label subtitle = new Label(
                "Explore our delicious variety."
        );

        subtitle.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 12px;"
        );

        HBox cards = new HBox(12);

        cards.setAlignment(
                Pos.CENTER_LEFT
        );

        cards.getChildren().addAll(
                createCategoryCard(
                        "🍔", "Burgers",
                        "burgere.png", false
                ),
                createCategoryCard(
                        "🍕", "Pizza",
                        "margherita.png", false
                ),
                createCategoryCard(
                        "🍝", "Pasta",
                        "pasta.png", false
                ),
                createCategoryCard(
                        "🌯", "Shawarma",
                        "chicken.png", false
                ),
                createCategoryCard(
                        "☕", "Coffee",
                        "coffee.png", false
                )
        );

        section.getChildren().addAll(
                heading,
                subtitle,
                cards
        );

        return section;
    }

    private VBox createCategoryCard(
            String emoji,
            String name,
            String fileName,
            boolean clickable) {

        VBox card = new VBox(7);

        card.setAlignment(Pos.CENTER);

        card.setPadding(
                new Insets(10)
        );

        card.setPrefWidth(125);
        card.setMinWidth(115);

        card.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 14px;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 14px;" +
                        (clickable ? "-fx-cursor: hand;" : "")
        );

        ImageView image = createImage(
                fileName,
                75,
                48
        );

        if (image.getImage() != null) {

            card.getChildren().add(image);

        } else {

            Label emojiLabel = new Label(emoji);

            emojiLabel.setStyle(
                    "-fx-font-size: 34px;"
            );

            emojiLabel.setMinHeight(48);

            emojiLabel.setAlignment(
                    Pos.CENTER
            );

            card.getChildren().add(
                    emojiLabel
            );
        }

        Label label = new Label(name);

        label.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        card.getChildren().add(label);

        HBox.setHgrow(
                card,
                Priority.ALWAYS
        );

        if (clickable) {

            Label hint = new Label(
                    "View meals  ›"
            );

            hint.setStyle(
                    "-fx-font-size: 9px;" +
                            "-fx-text-fill: " + MUTED + ";"
            );

            card.getChildren().add(hint);

            card.setOnMouseClicked(
                    e -> showCategoryMeals(name)
            );

            card.setOnMouseEntered(e ->
                    card.setStyle(
                            "-fx-background-color: #fffdf9;" +
                                    "-fx-background-radius: 14px;" +
                                    "-fx-border-color: #a98b76;" +
                                    "-fx-border-width: 1.5px;" +
                                    "-fx-border-radius: 14px;" +
                                    "-fx-cursor: hand;"
                    )
            );

            card.setOnMouseExited(e ->
                    card.setStyle(
                            "-fx-background-color: " + WHITE + ";" +
                                    "-fx-background-radius: 14px;" +
                                    "-fx-border-color: " + BORDER + ";" +
                                    "-fx-border-radius: 14px;" +
                                    "-fx-cursor: hand;"
                    )
            );
        }

        return card;
    }

    // --------------------------------------------------
    // ALL CATEGORIES
    // --------------------------------------------------

    private void showAllCategories() {

        currentRestaurantName = null;

        content.getChildren().clear();

        content.setSpacing(15);
        content.setPadding(new Insets(20));

        Button back = createLightButton(
                "← Back to Home"
        );

        back.setOnAction(e -> {

            selectMenu(homeButton);
            showHome();
        });

        FlowPane cards = new FlowPane();

        cards.setHgap(18);
        cards.setVgap(18);

        cards.getChildren().addAll(
                createCategoryCard(
                        "🍔", "Burgers",
                        "burgere.png", true
                ),
                createCategoryCard(
                        "🍕", "Pizza",
                        "margherita.png", true
                ),
                createCategoryCard(
                        "🍝", "Pasta",
                        "pasta.png", true
                ),
                createCategoryCard(
                        "🌯", "Shawarma",
                        "chicken.png", true
                ),
                createCategoryCard(
                        "☕", "Coffee",
                        "coffee.png", true
                )
        );

        cards.getChildren().addAll(
                createCategoryCard(
                        "🥗", "Salads",
                        "salad.png", true
                ),
                createCategoryCard(
                        "🍰", "Desserts",
                        "desserts.png", true
                ),
                createCategoryCard(
                        "🥤", "Drinks",
                        "drinks.png", true
                ),
                createCategoryCard(
                        "🍟", "Fries & Sides",
                        "fries.png", true
                ),
                createCategoryCard(
                        "🍗", "Fried Chicken",
                        "fried_chicken.png", true
                ),
                createCategoryCard(
                        "🍣", "Sushi",
                        "sushi.png", true
                ),
                createCategoryCard(
                        "🥙", "Falafel",
                        "falafel.png", true
                ),
                createCategoryCard(
                        "🍳", "Breakfast",
                        "breakfast.png", true
                ),
                createCategoryCard(
                        "🍦", "Ice Cream",
                        "icecream.png", true
                ),
                createCategoryCard(
                        "🥪", "Sandwiches",
                        "sandwich.png", true
                )
        );

        Label subtitle = new Label(
                "Select a category to view available meals and prices."
        );

        subtitle.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        content.getChildren().addAll(
                back,
                createSectionTitle(
                        "Choose a Meal Category"
                ),
                subtitle,
                cards
        );
    }

    // --------------------------------------------------
    // CATEGORY MEALS
    // --------------------------------------------------

    private void showCategoryMeals(
            String categoryName) {

        currentRestaurantName = null;

        content.getChildren().clear();

        content.setSpacing(15);
        content.setPadding(new Insets(20));

        Button back = createLightButton(
                "← Back to Categories"
        );

        back.setOnAction(e -> {

            selectMenu(mealsButton);
            showAllCategories();
        });

        Label title = createSectionTitle(
                categoryName + " Menu"
        );

        Label subtitle = new Label(
                "Choose your favorite meal and add it to your order."
        );

        subtitle.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        FlowPane cards = new FlowPane();

        cards.setHgap(15);
        cards.setVgap(15);
        cards.setPrefWrapLength(720);

        switch (categoryName) {

            case "Burgers":

                cards.getChildren().addAll(
                        createPopularCard(
                                "Classic Burger",
                                "Beef, cheese & fresh vegetables",
                                "$5.00",
                                "burgere.png",
                                "Burger House"
                        ),
                        createPopularCard(
                                "Double Burger",
                                "Double beef with melted cheese",
                                "$7.00",
                                "burgere.png",
                                "Burger House"
                        ),
                        createPopularCard(
                                "Chicken Burger",
                                "Crispy chicken with special sauce",
                                "$6.00",
                                "fried_chicken.png",
                                "Burger House"
                        )
                );

                break;

            case "Pizza":

                cards.getChildren().addAll(
                        createPopularCard(
                                "Margherita Pizza",
                                "Tomato sauce, mozzarella & basil",
                                "$6.00",
                                "margherita.png",
                                "Pizza Land"
                        ),
                        createPopularCard(
                                "Pepperoni Pizza",
                                "Mozzarella and pepperoni",
                                "$7.50",
                                "Pizza.png",
                                "Pizza Land"
                        ),
                        createPopularCard(
                                "Vegetable Pizza",
                                "Fresh seasonal vegetables & cheese",
                                "$6.50",
                                "Pizza.png",
                                "Pizza Land"
                        )
                );

                break;

            case "Pasta":

                cards.getChildren().addAll(
                        createPopularCard(
                                "Pasta Alfredo",
                                "Creamy sauce with chicken",
                                "$5.50",
                                "pasta.png",
                                "Pasta Bella"
                        ),
                        createPopularCard(
                                "Pasta Bolognese",
                                "Pasta with rich tomato meat sauce",
                                "$6.50",
                                "pasta.png",
                                "Pasta Bella"
                        ),
                        createPopularCard(
                                "Chicken Pasta",
                                "Chicken, herbs & creamy sauce",
                                "$6.00",
                                "pasta.png",
                                "Pasta Bella"
                        )
                );

                break;

            case "Shawarma":

                cards.getChildren().addAll(
                        createPopularCard(
                                "Chicken Shawarma",
                                "Fresh chicken shawarma wrap",
                                "$4.00",
                                "chicken.png",
                                "Shawarma City"
                        ),
                        createPopularCard(
                                "Arabic Shawarma",
                                "Arabic-style shawarma with fries",
                                "$6.00",
                                "chicken.png",
                                "Shawarma City"
                        ),
                        createPopularCard(
                                "Shawarma Meal",
                                "Shawarma, fries & garlic sauce",
                                "$7.00",
                                "chicken.png",
                                "Shawarma City"
                        )
                );

                break;

            case "Coffee":

                cards.getChildren().addAll(
                        createPopularCard(
                                "Hot Coffee",
                                "Freshly brewed hot coffee",
                                "$2.50",
                                "coffee.png",
                                "The Coffee Spot"
                        ),
                        createPopularCard(
                                "Cappuccino",
                                "Espresso with steamed milk foam",
                                "$3.00",
                                "hot coffee.png",
                                "The Coffee Spot"
                        ),
                        createPopularCard(
                                "Iced Coffee",
                                "Chilled coffee served with ice",
                                "$3.50",
                                "hot coffee.png",
                                "The Coffee Spot"
                        )
                );

                break;

            case "Salads":

                cards.getChildren().addAll(
                        createPopularCard(
                                "Greek Salad",
                                "Cucumber, tomato, olives & feta",
                                "$4.50",
                                "salad.png",
                                "Green Bowl"
                        ),
                        createPopularCard(
                                "Caesar Salad",
                                "Lettuce, parmesan & Caesar dressing",
                                "$5.00",
                                "salad.png",
                                "Green Bowl"
                        )
                );

                break;

            case "Desserts":

                cards.getChildren().addAll(
                        createPopularCard(
                                "Chocolate Cake",
                                "Rich chocolate layered cake",
                                "$3.50",
                                "desserts.png",
                                "The Coffee Spot"
                        ),
                        createPopularCard(
                                "Cheesecake",
                                "Creamy cheesecake with berries",
                                "$4.00",
                                "desserts.png",
                                "The Coffee Spot"
                        )
                );

                break;

            case "Drinks":

                cards.getChildren().addAll(
                        createPopularCard(
                                "Fresh Orange Juice",
                                "Freshly squeezed oranges",
                                "$2.50",
                                "drinks.png",
                                "The Coffee Spot"
                        ),
                        createPopularCard(
                                "Soft Drink",
                                "Chilled soft drink",
                                "$1.50",
                                "drinks.png",
                                "The Coffee Spot"
                        )
                );

                break;

            case "Fries & Sides":

                cards.getChildren().addAll(
                        createPopularCard(
                                "French Fries",
                                "Golden crispy potato fries",
                                "$2.50",
                                "fries.png",
                                "Burger House"
                        ),
                        createPopularCard(
                                "Garlic Bread",
                                "Toasted bread with garlic",
                                "$3.00",
                                "fries.png",
                                "Pizza Land"
                        )
                );

                break;

            case "Fried Chicken":

                cards.getChildren().add(
                        createPopularCard(
                                "Crispy Chicken",
                                "Spicy crispy fried chicken",
                                "$6.00",
                                "fried_chicken.png",
                                "Burger House"
                        )
                );

                break;

            case "Sushi":

                cards.getChildren().add(
                        createPopularCard(
                                "Salmon Sushi",
                                "Fresh salmon sushi roll",
                                "$8.00",
                                "sushi.png",
                                "Green Bowl"
                        )
                );

                break;

            case "Falafel":

                cards.getChildren().add(
                        createPopularCard(
                                "Falafel Plate",
                                "Falafel with salad and tahini",
                                "$4.00",
                                "falafel.png",
                                "Green Bowl"
                        )
                );

                break;

            case "Breakfast":

                cards.getChildren().add(
                        createPopularCard(
                                "Morning Breakfast",
                                "Eggs, cheese, bread & tea",
                                "$5.00",
                                "breakfast.png",
                                "The Coffee Spot"
                        )
                );

                break;

            case "Ice Cream":

                cards.getChildren().add(
                        createPopularCard(
                                "Vanilla Ice Cream",
                                "Classic vanilla ice cream",
                                "$2.50",
                                "icecream.png",
                                "The Coffee Spot"
                        )
                );

                break;

            case "Sandwiches":

                cards.getChildren().add(
                        createPopularCard(
                                "Chicken Sandwich",
                                "Chicken with fresh vegetables",
                                "$4.50",
                                "sandwich.png",
                                "Burger House"
                        )
                );

                break;

            default:
                break;
        }

        // Show manager-added dishes in their category,
        // while preserving their restaurant association.
        for (ManagerDashboard.MealItem item :
                ManagerDashboard.customMenuItems) {

            if (item.getCategory() == null ||
                    !item.getCategory().equalsIgnoreCase(
                            categoryName)) {

                continue;
            }

            String restaurantName =
                    item.getRestaurantName();

            if (restaurantName == null ||
                    !ManagerDashboard.restaurantStatuses
                            .containsKey(restaurantName)) {

                continue;
            }

            String imgFile =
                    getImageForCategory(
                            item.getCategory()
                    );

            cards.getChildren().add(
                    createPopularCard(
                            item.getName(),
                            "From " + restaurantName,
                            String.format(
                                    Locale.US,
                                    "$%.2f",
                                    item.getPrice()
                            ),
                            imgFile,
                            restaurantName
                    )
            );
        }

        content.getChildren().addAll(
                back,
                title,
                subtitle,
                cards
        );
    }

    // --------------------------------------------------
    // CATEGORY IMAGES
    // --------------------------------------------------

    private String getImageForCategory(
            String category) {

        if (category == null) {
            return "icecream.png";
        }

        switch (category) {

            case "Burgers":
                return "burgere.png";

            case "Pizza":
                return "margherita.png";

            case "Pasta":
                return "pasta.png";

            case "Shawarma":
                return "chicken.png";

            case "Coffee":
                return "coffee.png";

            case "Salads":
                return "salad.png";

            case "Desserts":
                return "desserts.png";

            case "Drinks":
                return "drinks.png";

            case "Fries & Sides":
                return "fries.png";

            case "Fried Chicken":
                return "fried_chicken.png";

            case "Sushi":
                return "sushi.png";

            case "Falafel":
                return "falafel.png";

            case "Breakfast":
                return "breakfast.png";

            case "Ice Cream":
                return "icecream.png";

            case "Sandwiches":
                return "sandwich.png";

            default:
                return "icecream.png";
        }
    }

    // --------------------------------------------------
    // POPULAR MEALS
    // --------------------------------------------------

    private VBox createPopularSection() {

        VBox section = new VBox(10);

        Label title = createSectionTitle(
                "Popular Meals"
        );

        Label subtitle = new Label(
                "Most ordered meals by our customers."
        );

        subtitle.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 12px;"
        );

        FlowPane cards = new FlowPane();

        cards.setHgap(15);
        cards.setVgap(15);
        cards.setPrefWrapLength(720);

        cards.getChildren().addAll(
                createPopularCard(
                        "Classic Burger",
                        "Beef, cheese & fresh vegetables",
                        "$5.00",
                        "burgere.png",
                        "Burger House"
                ),
                createPopularCard(
                        "Margherita Pizza",
                        "Tomato sauce, mozzarella & basil",
                        "$6.00",
                        "margherita.png",
                        "Pizza Land"
                ),
                createPopularCard(
                        "Pasta Alfredo",
                        "Creamy sauce with chicken",
                        "$5.50",
                        "pasta.png",
                        "Pasta Bella"
                ),
                createPopularCard(
                        "Chicken Shawarma",
                        "Fresh chicken shawarma wrap",
                        "$4.00",
                        "chicken.png",
                        "Shawarma City"
                ),
                createPopularCard(
                        "Hot Coffee",
                        "Freshly brewed hot coffee",
                        "$2.50",
                        "coffee.png",
                        "The Coffee Spot"
                )
        );

        section.getChildren().addAll(
                title,
                subtitle,
                cards
        );

        return section;
    }

    // --------------------------------------------------
    // ORIGINAL POPULAR CARD
    // Kept for compatibility with existing code.
    // --------------------------------------------------

    private VBox createPopularCard(
            String name,
            String description,
            String price,
            String imageFile) {

        return createPopularCard(
                name,
                description,
                price,
                imageFile,
                currentRestaurantName
        );
    }

    // --------------------------------------------------
    // POPULAR CARD WITH RESTAURANT SUPPORT
    // --------------------------------------------------

    private VBox createPopularCard(
            String name,
            String description,
            String price,
            String imageFile,
            String restaurantName) {

        VBox card = new VBox(8);

        card.setPadding(
                new Insets(10)
        );

        card.setPrefWidth(220);
        card.setMinWidth(220);

        card.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 14px;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 14px;"
        );

        ImageView image = createImage(
                imageFile,
                200,
                110
        );

        Label nameLabel = new Label(name);

        nameLabel.setWrapText(true);

        nameLabel.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        Label descLabel = new Label(
                description
        );

        descLabel.setWrapText(true);

        descLabel.setStyle(
                "-fx-font-size: 10px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );

        HBox footer = new HBox();

        footer.setAlignment(
                Pos.CENTER_LEFT
        );

        Label priceLabel = new Label(price);

        priceLabel.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        Button addBtn = new Button("+ Add");

        addBtn.setStyle(
                "-fx-background-color: " + GREEN + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 10px;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 4px 10px;"
        );

        // Identify the restaurant owning this meal.
        String owningRestaurant =
                restaurantName;

        // Display closed status on the meal card.
        if (owningRestaurant != null &&
                !ManagerDashboard.isRestaurantOpen(
                        owningRestaurant)) {

            Label closedLabel = new Label(
                    "● Restaurant Closed"
            );

            closedLabel.setStyle(
                    "-fx-text-fill: #b64b47;" +
                            "-fx-font-size: 10px;" +
                            "-fx-font-weight: bold;"
            );

            card.getChildren().add(
                    closedLabel
            );
        }

        addBtn.setOnAction(e -> {

            // Check the exact restaurant, not the
            // global availability of all restaurants.
            if (owningRestaurant != null &&
                    !ManagerDashboard.isRestaurantOpen(
                            owningRestaurant)) {

                showAlert(
                        "Restaurant Closed",
                        owningRestaurant +
                                " is currently closed.\n" +
                                "You cannot add meals from this restaurant."
                );

                return;
            }

            // Compatibility fallback for cards without
            // a specific restaurant association.
            if (owningRestaurant == null &&
                    !ManagerDashboard.isRestaurantCurrentlyOpen) {

                showAlert(
                        "Restaurant Closed",
                        "Restaurants are currently closed.\n" +
                                "You cannot add meals or place new orders."
                );

                return;
            }

            try {

                double amount = Double.parseDouble(
                        price.replace("$", "").trim()
                );

                OrdersPage.addMeal(name, amount, imageFile, owningRestaurant);

                showAlert(
                        "Success",
                        name + " added to your orders!"
                );

            } catch (NumberFormatException ex) {

                showAlert(
                        "Invalid Price",
                        "Unable to add this meal."
                );
            }
        });

        footer.getChildren().addAll(
                priceLabel,
                spacer,
                addBtn
        );

        card.getChildren().addAll(
                image,
                nameLabel,
                descLabel,
                footer
        );

        return card;
    }

    // --------------------------------------------------
    // RESTAURANT MENU
    // --------------------------------------------------

    private void showRestaurantMenu(
            String restaurantName) {

        currentRestaurantName = restaurantName;

        content.getChildren().clear();

        content.setSpacing(15);
        content.setPadding(new Insets(20));

        Button back = createLightButton(
                "← Back to Restaurants"
        );

        back.setOnAction(e -> {

            currentRestaurantName = null;

            selectMenu(restaurantsButton);
            showRestaurants();
        });

        Label title = createSectionTitle(
                restaurantName + " Menu"
        );

        boolean isOpen =
                ManagerDashboard.isRestaurantOpen(
                        restaurantName
                );

        Label statusLabel = new Label(
                isOpen
                        ? "● Open - Accepting Orders"
                        : "● Closed - Not Accepting Orders"
        );

        statusLabel.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " +
                        (isOpen ? "#438b58" : "#b64b47") + ";"
        );

        FlowPane cards = new FlowPane();

        cards.setHgap(15);
        cards.setVgap(15);
        cards.setPrefWrapLength(720);

        // Original Burger House dishes.
        if (restaurantName.equals(
                "Burger House")) {

            cards.getChildren().addAll(
                    createPopularCard(
                            "Classic Burger",
                            "Beef, cheese & fresh vegetables",
                            "$5.00",
                            "burgere.png",
                            restaurantName
                    ),
                    createPopularCard(
                            "Double Burger",
                            "Double beef with melted cheese",
                            "$7.00",
                            "burgere.png",
                            restaurantName
                    ),
                    createPopularCard(
                            "Chicken Burger",
                            "Crispy chicken with special sauce",
                            "$6.00",
                            "fried_chicken.png",
                            restaurantName
                    )
            );
        }

        // Built-in dishes for other restaurants.
        if (restaurantName.equals(
                "Pizza Land")) {

            cards.getChildren().addAll(
                    createPopularCard(
                            "Margherita Pizza",
                            "Tomato sauce, mozzarella & basil",
                            "$6.00",
                            "margherita.png",
                            restaurantName
                    ),
                    createPopularCard(
                            "Pepperoni Pizza",
                            "Mozzarella and pepperoni",
                            "$7.50",
                            "Pizza.png",
                            restaurantName
                    ),
                    createPopularCard(
                            "Vegetable Pizza",
                            "Fresh seasonal vegetables & cheese",
                            "$6.50",
                            "Pizza.png",
                            restaurantName
                    )
            );
        }

        if (restaurantName.equals(
                "Pasta Bella")) {

            cards.getChildren().addAll(
                    createPopularCard(
                            "Pasta Alfredo",
                            "Creamy sauce with chicken",
                            "$5.50",
                            "pasta.png",
                            restaurantName
                    ),
                    createPopularCard(
                            "Pasta Bolognese",
                            "Pasta with rich tomato meat sauce",
                            "$6.50",
                            "pasta.png",
                            restaurantName
                    ),
                    createPopularCard(
                            "Chicken Pasta",
                            "Chicken, herbs & creamy sauce",
                            "$6.00",
                            "pasta.png",
                            restaurantName
                    )
            );
        }

        if (restaurantName.equals(
                "Green Bowl")) {

            cards.getChildren().addAll(
                    createPopularCard(
                            "Greek Salad",
                            "Cucumber, tomato, olives & feta",
                            "$4.50",
                            "salad.png",
                            restaurantName
                    ),
                    createPopularCard(
                            "Caesar Salad",
                            "Lettuce, parmesan & Caesar dressing",
                            "$5.00",
                            "salad.png",
                            restaurantName
                    )
            );
        }

        if (restaurantName.equals(
                "The Coffee Spot")) {

            cards.getChildren().addAll(
                    createPopularCard(
                            "Hot Coffee",
                            "Freshly brewed hot coffee",
                            "$2.50",
                            "coffee.png",
                            restaurantName
                    ),
                    createPopularCard(
                            "Cappuccino",
                            "Espresso with steamed milk foam",
                            "$3.00",
                            "hot coffee.png",
                            restaurantName
                    ),
                    createPopularCard(
                            "Iced Coffee",
                            "Chilled coffee served with ice",
                            "$3.50",
                            "hot coffee.png",
                            restaurantName
                    )
            );
        }

        if (restaurantName.equals(
                "Shawarma City")) {

            cards.getChildren().addAll(
                    createPopularCard(
                            "Chicken Shawarma",
                            "Fresh chicken shawarma wrap",
                            "$4.00",
                            "chicken.png",
                            restaurantName
                    ),
                    createPopularCard(
                            "Arabic Shawarma",
                            "Arabic-style shawarma with fries",
                            "$6.00",
                            "chicken.png",
                            restaurantName
                    ),
                    createPopularCard(
                            "Shawarma Meal",
                            "Shawarma, fries & garlic sauce",
                            "$7.00",
                            "chicken.png",
                            restaurantName
                    )
            );
        }

        // Only show manager-added dishes for
        // the restaurant currently being viewed.
        for (ManagerDashboard.MealItem item :
                ManagerDashboard.customMenuItems) {

            if (!restaurantName.equals(
                    item.getRestaurantName())) {

                continue;
            }

            String imgFile =
                    getImageForCategory(
                            item.getCategory()
                    );

            cards.getChildren().add(
                    createPopularCard(
                            item.getName(),
                            "Custom added dish • " +
                                    item.getCategory(),
                            String.format(
                                    Locale.US,
                                    "$%.2f",
                                    item.getPrice()
                            ),
                            imgFile,
                            restaurantName
                    )
            );
        }

        if (cards.getChildren().isEmpty()) {

            Label empty = new Label(
                    "No dishes available for this restaurant yet."
            );

            empty.setStyle(
                    "-fx-font-size: 13px;" +
                            "-fx-text-fill: " + MUTED + ";"
            );

            cards.getChildren().add(
                    empty
            );
        }

        content.getChildren().addAll(
                back,
                title,
                statusLabel,
                cards
        );
    }

    // --------------------------------------------------
    // FAVORITES
    // --------------------------------------------------

    private void showFavorites() {

        currentRestaurantName = null;

        content.getChildren().clear();

        content.setSpacing(15);
        content.setPadding(new Insets(20));

        Label title = createSectionTitle(
                "My Favorites"
        );

        FlowPane cards = new FlowPane();

        cards.setHgap(15);
        cards.setVgap(15);

        if (favoriteMeals.isEmpty()) {

            cards.getChildren().add(
                    new Label(
                            "No favorite meals added yet."
                    )
            );

        } else {

            for (FavoriteMeal fav :
                    favoriteMeals.values()) {

                cards.getChildren().add(
                        createPopularCard(
                                fav.name,
                                fav.description,
                                fav.price,
                                fav.imageFile
                        )
                );
            }
        }

        content.getChildren().addAll(
                title,
                cards
        );
    }

    // --------------------------------------------------
    // SHARED UI HELPERS
    // --------------------------------------------------

    private Label createSectionTitle(
            String text) {

        Label label = new Label(text);

        label.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        return label;
    }

    private Button createLightButton(
            String text) {

        Button button = new Button(text);

        button.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-text-fill: " + TEXT + ";" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 10px;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-font-size: 11px;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 6px 12px;"
        );

        return button;
    }

    private void showAlert(
            String title,
            String message) {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}