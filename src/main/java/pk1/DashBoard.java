package pk1;

import javafx.animation.PauseTransition;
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
import javafx.util.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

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
    private static final Map<String, FavoriteMeal> favoriteMeals = new LinkedHashMap<>();
    private static class FavoriteMeal {
        String name;
        String description;
        String price;
        String imageFile;

        FavoriteMeal(String name, String description, String price, String imageFile) {
            this.name = name;
            this.description = description;
            this.price = price;
            this.imageFile = imageFile;
        }
    }
    public static int getFavoriteCount() {
        return favoriteMeals.size();
    }
    public void showDashboard(Stage stage) {

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + CREAM + ";");

        HBox topBar = createTopBar();
        VBox sidebar = createSidebar(stage);

        content = new VBox(18);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: " + CREAM + ";");

        // Connect Add More Items in OrdersPage to the Meals categories page.
        OrdersPage.setBackToMealsAction(() -> {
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

    private ImageView createImage(String fileName, double width, double height) {
        InputStream stream = getClass().getResourceAsStream("/" + fileName);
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

    // منطقة صورة المطعم: عرضها مرن حسب الكرت، والصورة بتتقص (crop) بدون تمطيط
    private StackPane createRestaurantImageArea(String imageFile, String icon) {
        final double h = 110;

        StackPane area = new StackPane();
        area.setMinSize(0, h);
        area.setPrefSize(0, h);
        area.setMaxHeight(h);
        area.setMaxWidth(Double.MAX_VALUE);

        // قص الزوايا العلوية فقط
        Rectangle clip = new Rectangle();
        clip.setArcWidth(30);
        clip.setArcHeight(30);
        clip.widthProperty().bind(area.widthProperty());
        clip.setHeight(h + 20);
        area.setClip(clip);

        InputStream stream = getClass().getResourceAsStream("/" + imageFile);
        if (stream != null) {
            Image image = new Image(stream);
            ImageView iv = new ImageView(image);
            iv.setSmooth(true);
            iv.setPreserveRatio(false);
            iv.fitWidthProperty().bind(area.widthProperty());
            iv.setFitHeight(h);

            Runnable crop = () -> {
                double w = area.getWidth();
                if (w <= 0) return;
                double imgW = image.getWidth();
                double imgH = image.getHeight();
                double target = w / h;
                if (imgW / imgH > target) {
                    double vw = imgH * target;
                    iv.setViewport(new Rectangle2D((imgW - vw) / 2, 0, vw, imgH));
                } else {
                    double vh = imgW / target;
                    iv.setViewport(new Rectangle2D(0, (imgH - vh) / 2, imgW, vh));
                }
            };
            area.widthProperty().addListener((o, a, b) -> crop.run());
            crop.run();

            area.getChildren().add(iv);
        } else {
            Label fallback = new Label(icon);
            fallback.setStyle("-fx-font-size: 40px;");
            area.getChildren().add(fallback);
        }

        return area;
    }

    private HBox createTopBar() {
        HBox topBar = new HBox(20);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10, 25, 10, 25));
        topBar.setStyle(
                "-fx-background-color: " + CREAM + ";" +
                        "-fx-border-color: transparent transparent " + BORDER + " transparent;"
        );
        topBar.getChildren().add(createLogoBox());
        return topBar;
    }

    private HBox createLogoBox() {
        Label logo = new Label("♨");
        logo.setStyle("-fx-font-size: 32px; -fx-text-fill: " + GREEN + ";");

        Label brandName = new Label("Smart Food Delivery");
        brandName.setStyle(
                "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + GREEN + ";"
        );

        HBox logoBox = new HBox(12, logo, brandName);
        logoBox.setAlignment(Pos.CENTER_LEFT);
        return logoBox;
    }

    private VBox createSidebar(Stage stage) {
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(25, 12, 18, 12));
        sidebar.setPrefWidth(190);
        sidebar.setMinWidth(190);
        sidebar.setStyle("-fx-background-color: " + GREEN + ";");

        homeButton = createMenuButton("⌂", "Home", true);
        restaurantsButton = createMenuButton("♜", "Restaurants", false);
        mealsButton = createMenuButton("♨", "Meals", false);
        favoritesButton = createMenuButton("♡", "Favorites", false);
        ordersButton = createMenuButton("▤", "Orders", false);
        profileButton = createMenuButton("♙", "Profile", false);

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
            showAllCategories();
        });

        favoritesButton.setOnAction(e -> {
            selectMenu(favoritesButton);
            showFavorites();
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
                // Handled gracefully
            }
        });

        sidebar.getChildren().addAll(
                homeButton, restaurantsButton, mealsButton,
                favoritesButton, ordersButton, profileButton,
                spacer, decoration, logoutButton
        );

        return sidebar;
    }

    private Button createMenuButton(String icon, String text, boolean selected) {
        Button button = new Button(icon + " " + text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(48);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(0, 12, 0, 15));
        setMenuStyle(button, selected);
        return button;
    }

    private void setMenuStyle(Button button, boolean selected) {
        button.setStyle(
                "-fx-background-color: " + (selected ? "#71594b" : "transparent") + ";" +
                        "-fx-text-fill: " + WHITE + ";" +
                        "-fx-font-size: 14px;" +
                        "-fx-background-radius: 12px;" +
                        "-fx-cursor: hand;"
        );
    }

    private void selectMenu(Button selected) {
        Button[] buttons = {
                homeButton, restaurantsButton, mealsButton,
                favoritesButton, ordersButton, profileButton, logoutButton
        };
        for (Button button : buttons) {
            if (button != null) {
                setMenuStyle(button, false);
            }
        }
        setMenuStyle(selected, true);
    }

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
        Label subtitle = new Label("Browse and order from your favorite restaurants");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";");

        headingText.getChildren().addAll(title, subtitle);
        heading.getChildren().addAll(headingIcon, headingText);

        HBox searchRow = new HBox(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        TextField search = new TextField();
        search.setPromptText("⌕ Search for a restaurant...");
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

        // ليبل يبين إنه المعروض هو المطاعم المفتوحة فقط
        Label openOnly = new Label("● Showing open restaurants only");
        openOnly.setMinWidth(Region.USE_PREF_SIZE);
        openOnly.setStyle(
                "-fx-background-color: #e3f1e8;" +
                        "-fx-text-fill: #31965c;" +
                        "-fx-background-radius: 15px;" +
                        "-fx-padding: 8px 14px;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;"
        );

        searchRow.getChildren().addAll(search, openOnly);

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
                createRestaurantCard("Burger House", "Burgers • Fast Food", "4.7", "25 - 35 min", "burgere.png", "🍔"),
                createRestaurantCard("Pizza Land", "Pizza • Italian", "4.5", "30 - 45 min", "margherita.png", "🍕"),
                createRestaurantCard("Pasta Bella", "Pasta • Italian", "4.6", "25 - 40 min", "pasta.png", "🍝"),
                createRestaurantCard("Green Bowl", "Healthy • Salads", "4.8", "20 - 35 min", "salad.png", "🥗"),
                createRestaurantCard("The Coffee Spot", "Coffee • Desserts", "4.4", "15 - 30 min", "coffee.png", "☕"),
                createRestaurantCard("Shawarma City", "Shawarma • Middle Eastern", "4.6", "20 - 35 min", "chicken.png", "🌯")
        };

        for (int i = 0; i < cards.length; i++) {
            grid.add(cards[i], i % 3, i / 3);
            GridPane.setHgrow(cards[i], Priority.ALWAYS);
            GridPane.setFillWidth(cards[i], true);
        }

        search.textProperty().addListener((obs, oldValue, newValue) -> {
            String query = newValue.toLowerCase().trim();
            for (VBox card : cards) {
                String name = card.getUserData().toString().toLowerCase();
                boolean match = name.contains(query);
                card.setVisible(match);
                card.setManaged(match);
            }
        });

        content.getChildren().addAll(heading, searchRow, grid);
    }

    private VBox createRestaurantCard(String name, String category, String rating,
                                      String deliveryTime, String imageFile, String icon) {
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

        StackPane imageArea = createRestaurantImageArea(imageFile, icon);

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

        VBox details = new VBox(5);
        details.setPadding(new Insets(9, 9, 0, 9));

        Label restaurantName = new Label(name);
        restaurantName.setWrapText(true);
        restaurantName.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");

        Label restaurantCategory = new Label(category);
        restaurantCategory.setWrapText(true);
        restaurantCategory.setStyle("-fx-font-size: 10px; -fx-text-fill: " + MUTED + ";");

        HBox info = new HBox(6);
        info.setAlignment(Pos.CENTER_LEFT);

        Label ratingLabel = new Label("★ " + rating);
        ratingLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: " + TEXT + ";");

        Label delivery = new Label("♧ " + deliveryTime);
        delivery.setStyle("-fx-font-size: 10px; -fx-text-fill: " + TEXT + ";");

        info.getChildren().addAll(ratingLabel, delivery);
        details.getChildren().addAll(restaurantName, restaurantCategory, info, createViewMenuButton(name));
        card.getChildren().addAll(imageArea, details);

        return card;
    }

    private Button createViewMenuButton(String restaurantName) {
        Button viewMenu = new Button("View Menu ›");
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
        viewMenu.setOnAction(e -> showRestaurantMenu(restaurantName));
        return viewMenu;
    }

    private void showRestaurantMenu(String restaurantName) {
        content.getChildren().clear();
        content.setSpacing(15);

        Button back = createLightButton("← Back to Restaurants");
        back.setOnAction(e -> showRestaurants());

        Label title = createSectionTitle(restaurantName + " Menu");

        FlowPane cards = new FlowPane();
        cards.setHgap(15);
        cards.setVgap(15);

        switch (restaurantName) {

            case "Burger House":
                cards.getChildren().addAll(
                        createPopularCard("Classic Burger", "Beef, cheese & fresh vegetables", "$5.00", "burgere.png"),
                        createPopularCard("Double Burger", "Double beef with melted cheese", "$7.00", "burgere.png"),
                        createPopularCard("Chicken Burger", "Crispy chicken with special sauce", "$6.00", "fried_chicken.png"),
                        createPopularCard("French Fries", "Golden crispy potato fries", "$2.50", "fries.png"),
                        createPopularCard("Chicken Sandwich", "Chicken with fresh vegetables", "$4.50", "sandwich.png")
                );
                break;

            case "Pizza Land":
                cards.getChildren().addAll(
                        createPopularCard("Margherita Pizza", "Tomato sauce, mozzarella & basil", "$6.00", "margherita.png"),
                        createPopularCard("Pepperoni Pizza", "Mozzarella and pepperoni", "$7.50", "Pizza.png"),
                        createPopularCard("Vegetable Pizza", "Fresh vegetables & cheese", "$6.50", "Pizza.png"),
                        createPopularCard("Garlic Bread", "Toasted bread with garlic", "$3.00", "fries.png"),
                        createPopularCard("Soft Drink", "Chilled soft drink", "$1.50", "drinks.png")
                );
                break;

            case "Pasta Bella":
                cards.getChildren().addAll(
                        createPopularCard("Pasta Alfredo", "Creamy pasta with chicken", "$5.50", "pasta.png"),
                        createPopularCard("Pasta Bolognese", "Pasta with tomato meat sauce", "$6.50", "pasta.png"),
                        createPopularCard("Chicken Pasta", "Chicken, herbs & creamy sauce", "$6.00", "pasta.png"),
                        createPopularCard("Greek Salad", "Cucumber, tomato, olives & feta", "$4.50", "salad.png"),
                        createPopularCard("Chocolate Cake", "Rich chocolate layered cake", "$3.50", "desserts.png")
                );
                break;

            case "Green Bowl":
                cards.getChildren().addAll(
                        createPopularCard("Greek Salad", "Cucumber, tomato, olives & feta", "$4.50", "salad.png"),
                        createPopularCard("Caesar Salad", "Lettuce, parmesan & Caesar dressing", "$5.00", "salad.png"),
                        createPopularCard("Chicken Salad", "Fresh salad with grilled chicken", "$6.00", "salad.png"),
                        createPopularCard("Fresh Orange Juice", "Freshly squeezed oranges", "$2.50", "drinks.png"),
                        createPopularCard("Falafel Plate", "Falafel with salad and tahini", "$4.00", "falafel.png")
                );
                break;

            case "The Coffee Spot":
                cards.getChildren().addAll(
                        createPopularCard("Hot Coffee", "Freshly brewed hot coffee", "$2.50", "coffee.png"),
                        createPopularCard("Cappuccino", "Espresso with steamed milk foam", "$3.00", "hot coffee.png"),
                        createPopularCard("Iced Coffee", "Chilled coffee served with ice", "$3.50", "hot coffee.png"),
                        createPopularCard("Cheesecake", "Creamy cheesecake with berries", "$4.00", "desserts.png"),
                        createPopularCard("Vanilla Ice Cream", "Classic vanilla ice cream", "$2.50", "icecream.png")
                );
                break;

            case "Shawarma City":
                cards.getChildren().addAll(
                        createPopularCard("Chicken Shawarma", "Fresh chicken shawarma wrap", "$4.00", "chicken.png"),
                        createPopularCard("Arabic Shawarma", "Arabic-style shawarma with fries", "$6.00", "chicken.png"),
                        createPopularCard("Shawarma Meal", "Shawarma, fries & garlic sauce", "$7.00", "chicken.png"),
                        createPopularCard("Falafel Sandwich", "Falafel, hummus & vegetables", "$2.50", "falafel.png"),
                        createPopularCard("French Fries", "Golden crispy potato fries", "$2.50", "fries.png")
                );
                break;

            default:
                Label empty = new Label("No meals available for this restaurant.");
                cards.getChildren().add(empty);
                break;
        }

        // الوجبات التي أضافها المدير
        for (ManagerDashboard.MealItem item : ManagerDashboard.customMenuItems) {
            cards.getChildren().add(
                    createCustomMealCard(item.getName(), item.getPrice())
            );
        }

        content.getChildren().addAll(back, title, cards);
    }

    private StackPane createBanner() {
        StackPane banner = new StackPane();
        banner.setPrefSize(740, 180);
        banner.setMinSize(740, 180);
        banner.setMaxSize(740, 180);

        InputStream stream = getClass().getResourceAsStream("/background.png");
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

    private VBox createCategoriesSection() {
        VBox section = new VBox(9);

        HBox heading = new HBox();
        heading.setAlignment(Pos.CENTER_LEFT);
        Label title = createSectionTitle("Available Categories");

        heading.getChildren().add(title);

        Label subtitle = new Label("Explore our delicious variety.");
        subtitle.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 12px;");

        HBox cards = new HBox(12);
        cards.setAlignment(Pos.CENTER_LEFT);
        cards.getChildren().addAll(
                createCategoryCard("🍔", "Burgers", "burgere.png", false),
                createCategoryCard("🍕", "Pizza", "margherita.png", false),
                createCategoryCard("🍝", "Pasta", "pasta.png", false),
                createCategoryCard("🌯", "Shawarma", "chicken.png", false),
                createCategoryCard("☕", "Coffee", "coffee.png", false)
        );

        section.getChildren().addAll(heading, subtitle, cards);
        return section;
    }

    private VBox createCategoryCard(String emoji, String name, String fileName, boolean clickable) {
        VBox card = new VBox(7);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(10));
        card.setPrefWidth(125);
        card.setMinWidth(115);
        card.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 14px;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 14px;" +
                        (clickable ? "-fx-cursor: hand;" : "")
        );

        ImageView image = createImage(fileName, 75, 48);
        if (image.getImage() != null) {
            card.getChildren().add(image);
        } else {
            Label emojiLabel = new Label(emoji);
            emojiLabel.setStyle("-fx-font-size: 34px;");
            emojiLabel.setMinHeight(48);
            emojiLabel.setAlignment(Pos.CENTER);
            card.getChildren().add(emojiLabel);
        }

        Label label = new Label(name);
        label.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        card.getChildren().add(label);
        HBox.setHgrow(card, Priority.ALWAYS);

        // التفاعل مع التصنيف متاح فقط داخل صفحة Meals
        if (clickable) {
            Label hint = new Label("View meals  ›");
            hint.setStyle("-fx-font-size: 9px; -fx-text-fill: " + MUTED + ";");
            card.getChildren().add(hint);
            card.setOnMouseClicked(e -> showCategoryMeals(name));
            card.setOnMouseEntered(e -> card.setStyle(
                    "-fx-background-color: #fffdf9;" +
                            "-fx-background-radius: 14px;" +
                            "-fx-border-color: #a98b76;" +
                            "-fx-border-width: 1.5px;" +
                            "-fx-border-radius: 14px;" +
                            "-fx-cursor: hand;"
            ));
            card.setOnMouseExited(e -> card.setStyle(
                    "-fx-background-color: " + WHITE + ";" +
                            "-fx-background-radius: 14px;" +
                            "-fx-border-color: " + BORDER + ";" +
                            "-fx-border-radius: 14px;" +
                            "-fx-cursor: hand;"
            ));
        }

        return card;
    }

    private void showAllCategories() {
        content.getChildren().clear();
        content.setSpacing(15);

        Button back = createLightButton("← Back to Home");
        back.setOnAction(e -> {
            selectMenu(homeButton);
            showHome();
        });

        FlowPane cards = new FlowPane();
        cards.setHgap(18);
        cards.setVgap(18);

        // الأصناف الأساسية
        cards.getChildren().addAll(
                createCategoryCard("🍔", "Burgers", "burgere.png", true),
                createCategoryCard("🍕", "Pizza", "margherita.png", true),
                createCategoryCard("🍝", "Pasta", "pasta.png", true),
                createCategoryCard("🌯", "Shawarma", "chicken.png", true),
                createCategoryCard("☕", "Coffee", "coffee.png", true)
        );

        // الأصناف الإضافية
        cards.getChildren().addAll(
                createCategoryCard("🥗", "Salads", "salad.png", true),
                createCategoryCard("🍰", "Desserts", "desserts.png", true),
                createCategoryCard("🥤", "Drinks", "drinks.png", true),
                createCategoryCard("🍟", "Fries & Sides", "fries.png", true),
                createCategoryCard("🍗", "Fried Chicken", "fried_chicken.png", true),
                createCategoryCard("🍣", "Sushi", "sushi.png", true),
                createCategoryCard("🥙", "Falafel", "falafel.png", true),
                createCategoryCard("🍳", "Breakfast", "breakfast.png", true),
                createCategoryCard("🍦", "Ice Cream", "icecream.png", true),
                createCategoryCard("🥪", "Sandwiches", "sandwich.png", true)
        );

        Label subtitle = new Label("Select a category to view available meals and prices.");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";");
        content.getChildren().addAll(back, createSectionTitle("Choose a Meal Category"), subtitle, cards);
    }

    // عرض الوجبات وأسعارها عند اختيار تصنيف معين
    private void showCategoryMeals(String categoryName) {
        content.getChildren().clear();
        content.setSpacing(15);
        content.setPadding(new Insets(20));

        Button back = createLightButton("← Back to Categories");
        back.setOnAction(e -> {
            selectMenu(mealsButton);
            showAllCategories();
        });

        Label title = createSectionTitle(categoryName + " Menu");
        Label subtitle = new Label("Choose your favorite meal and add it to your order.");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";");

        FlowPane cards = new FlowPane();
        cards.setHgap(15);
        cards.setVgap(15);
        cards.setPrefWrapLength(720);

        switch (categoryName) {
            case "Burgers":
                cards.getChildren().addAll(
                        createPopularCard("Classic Burger", "Beef, cheese & fresh vegetables", "$5.00", "burgere.png"),
                        createPopularCard("Double Burger", "Double beef with melted cheese", "$7.00", "burgere.png"),
                        createPopularCard("Chicken Burger", "Crispy chicken with special sauce", "$6.00", "fried_chicken.png")
                );
                break;

            case "Pizza":
                cards.getChildren().addAll(
                        createPopularCard("Margherita Pizza", "Tomato sauce, mozzarella & basil", "$6.00", "margherita.png"),
                        createPopularCard("Pepperoni Pizza", "Mozzarella and pepperoni", "$7.50", "Pizza.png"),
                        createPopularCard("Vegetable Pizza", "Fresh seasonal vegetables & cheese", "$6.50", "Pizza.png")
                );
                break;

            case "Pasta":
                cards.getChildren().addAll(
                        createPopularCard("Pasta Alfredo", "Creamy sauce with chicken", "$5.50", "pasta.png"),
                        createPopularCard("Pasta Bolognese", "Pasta with rich tomato meat sauce", "$6.50", "pasta.png"),
                        createPopularCard("Chicken Pasta", "Chicken, herbs & creamy sauce", "$6.00", "pasta.png")
                );
                break;

            case "Shawarma":
                cards.getChildren().addAll(
                        createPopularCard("Chicken Shawarma", "Fresh chicken shawarma wrap", "$4.00", "chicken.png"),
                        createPopularCard("Arabic Shawarma", "Arabic-style shawarma with fries", "$6.00", "chicken.png"),
                        createPopularCard("Shawarma Meal", "Shawarma, fries & garlic sauce", "$7.00", "chicken.png")
                );
                break;

            case "Coffee":
                cards.getChildren().addAll(
                        createPopularCard("Hot Coffee", "Freshly brewed hot coffee", "$2.50", "coffee.png"),
                        createPopularCard("Cappuccino", "Espresso with steamed milk foam", "$3.00", "hot coffee.png"),
                        createPopularCard("Iced Coffee", "Chilled coffee served with ice", "$3.50", "hot coffee.png")
                );
                break;

            case "Salads":
                cards.getChildren().addAll(
                        createPopularCard("Greek Salad", "Cucumber, tomato, olives & feta", "$4.50", "salad.png"),
                        createPopularCard("Caesar Salad", "Lettuce, parmesan & Caesar dressing", "$5.00", "salad.png"),
                        createPopularCard("Chicken Salad", "Fresh salad with grilled chicken", "$6.00", "salad.png")
                );
                break;

            case "Desserts":
                cards.getChildren().addAll(
                        createPopularCard("Chocolate Cake", "Rich chocolate layered cake", "$3.50", "desserts.png"),
                        createPopularCard("Cheesecake", "Creamy cheesecake with berries", "$4.00", "desserts.png"),
                        createPopularCard("Brownie", "Warm chocolate brownie", "$3.00", "desserts.png")
                );
                break;

            case "Drinks":
                cards.getChildren().addAll(
                        createPopularCard("Fresh Orange Juice", "Freshly squeezed oranges", "$2.50", "drinks.png"),
                        createPopularCard("Lemon Mint", "Lemon juice with fresh mint", "$2.75", "drinks.png"),
                        createPopularCard("Soft Drink", "Chilled soft drink", "$1.50", "drinks.png")
                );
                break;

            case "Fries & Sides":
                cards.getChildren().addAll(
                        createPopularCard("French Fries", "Golden crispy potato fries", "$2.50", "fries.png"),
                        createPopularCard("Loaded Fries", "Fries with cheese sauce", "$4.00", "fries.png"),
                        createPopularCard("Onion Rings", "Crispy golden onion rings", "$3.00", "fries.png")
                );
                break;

            case "Fried Chicken":
                cards.getChildren().addAll(
                        createPopularCard("Crispy Chicken", "Crispy chicken pieces", "$5.50", "fried_chicken.png"),
                        createPopularCard("Chicken Strips", "Tender crispy chicken strips", "$5.00", "fried_chicken.png"),
                        createPopularCard("Chicken Meal", "Fried chicken with fries", "$7.00", "fried_chicken.png")
                );
                break;

            case "Sushi":
                cards.getChildren().addAll(
                        createPopularCard("Salmon Sushi", "Fresh salmon sushi rolls", "$8.00", "sushi.png"),
                        createPopularCard("California Roll", "Crab, avocado & cucumber", "$7.00", "sushi.png"),
                        createPopularCard("Mixed Sushi", "Assorted sushi selection", "$10.00", "sushi.png")
                );
                break;

            case "Falafel":
                cards.getChildren().addAll(
                        createPopularCard("Falafel Sandwich", "Falafel, hummus & vegetables", "$2.50", "falafel.png"),
                        createPopularCard("Falafel Plate", "Falafel with salad and tahini", "$4.00", "falafel.png"),
                        createPopularCard("Falafel Meal", "Falafel, fries & sauces", "$5.00", "falafel.png")
                );
                break;

            case "Breakfast":
                cards.getChildren().addAll(
                        createPopularCard("Classic Breakfast", "Eggs, cheese & fresh vegetables", "$5.00", "breakfast.png"),
                        createPopularCard("Pancakes", "Fluffy pancakes with syrup", "$4.50", "breakfast.png"),
                        createPopularCard("Omelette", "Egg omelette with vegetables", "$3.50", "breakfast.png")
                );
                break;

            case "Ice Cream":
                cards.getChildren().addAll(
                        createPopularCard("Vanilla Ice Cream", "Classic vanilla ice cream", "$2.50", "icecream.png"),
                        createPopularCard("Chocolate Ice Cream", "Rich chocolate flavor", "$2.50", "icecream.png"),
                        createPopularCard("Mixed Ice Cream", "Two scoops with toppings", "$3.50", "icecream.png")
                );
                break;

            case "Sandwiches":
                cards.getChildren().addAll(
                        createPopularCard("Club Sandwich", "Chicken, lettuce & toasted bread", "$5.00", "sandwich.png"),
                        createPopularCard("Tuna Sandwich", "Tuna, fresh vegetables & sauce", "$4.50", "sandwich.png"),
                        createPopularCard("Steak Sandwich", "Beef steak with special sauce", "$6.50", "sandwich.png")
                );
                break;

            default:
                Label empty = new Label("No meals available in this category yet.");
                empty.setStyle("-fx-font-size: 13px; -fx-text-fill: " + MUTED + ";");
                cards.getChildren().add(empty);
                break;
        }

        content.getChildren().addAll(back, title, subtitle, cards);
    }

    private VBox createPopularSection() {
        VBox section = new VBox(9);

        HBox heading = new HBox();
        heading.setAlignment(Pos.CENTER_LEFT);
        Label title = createSectionTitle("Most Ordered");

        heading.getChildren().add(title);

        HBox cards = new HBox(12);
        cards.setAlignment(Pos.CENTER_LEFT);

        cards.getChildren().addAll(
                createPopularDisplayCard("Grilled Chicken", "Chicken, rice & salad", "$6.50", "chicken.png"),
                createPopularDisplayCard("Pasta Alfredo", "Creamy pasta with chicken", "$5.50", "pasta.png"),
                createPopularDisplayCard("Chicken Shawarma", "Fresh shawarma wrap", "$4.00", "burgere.png"),
                createPopularDisplayCard("Margherita Pizza", "Tomato sauce & cheese", "$6.00", "margherita.png")
        );

        section.getChildren().addAll(heading, cards);
        return section;
    }

    // بطاقة عرض فقط للصفحة الرئيسية بدون زر إضافة إلى الطلب
    private VBox createPopularDisplayCard(String name, String description, String price, String fileName) {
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
        if (image.getImage() != null) card.getChildren().add(image);

        Label mealName = new Label(name);
        mealName.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: " + TEXT + ";");

        Label details = new Label(description);
        details.setWrapText(true);
        details.setStyle("-fx-font-size: 10px; -fx-text-fill: " + MUTED + ";");

        Label mealPrice = new Label(price);
        mealPrice.setStyle("-fx-font-weight: bold; -fx-text-fill: " + GREEN + ";");

        HBox bottom = new HBox(7);
        bottom.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button favorite = createFavoriteButton(
                name, description, price, fileName
        );

        bottom.getChildren().addAll(
                mealPrice, spacer, favorite
        );

        card.getChildren().addAll(mealName, details, bottom);
        return card;
    }

    private VBox createPopularCard(String name, String description, String price, String fileName) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(9));
        card.setPrefWidth(170);
        card.setMinWidth(170);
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
        mealName.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: " + TEXT + ";");

        Label details = new Label(description);
        details.setWrapText(true);
        details.setStyle("-fx-font-size: 10px; -fx-text-fill: " + MUTED + ";");

        HBox bottom = new HBox(7);
        bottom.setAlignment(Pos.CENTER_LEFT);
        bottom.setMinWidth(150);

        Label mealPrice = new Label(price);
        mealPrice.setStyle("-fx-font-weight: bold; -fx-text-fill: " + GREEN + ";");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button favorite = createFavoriteButton(
                name, description, price, fileName
        );

        Button add = createAddButton(name, price, fileName);

        // تحديث شكل القلب حسب حالة الوجبة: فارغ أو ممتلئ باللون الأحمر
        updateFavoriteButton(favorite, name);
        favorite.setMinSize(32, 32);
        favorite.setPrefSize(32, 32);

        // زر الإضافة إلى الطلب يبقى منفصلاً بجانب القلب
        add.setText("+");
        add.setMinSize(32, 32);
        add.setPrefSize(32, 32);
        add.setMaxSize(32, 32);

        bottom.getChildren().addAll(
                mealPrice, spacer, favorite, add
        );

        card.getChildren().addAll(mealName, details, bottom);

        return card;
    }

    // دالة خاصة لإنشاء كارد الوجبة المضافة يدوياً من المدير (بدون صورة نهائياً)
    private VBox createCustomMealCard(String name, double price) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(12));
        card.setPrefWidth(170);
        card.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 12px;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 12px;"
        );

        Label mealName = new Label(name);
        mealName.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: " + TEXT + ";");

        Label details = new Label("Added by Manager");
        details.setWrapText(true);
        details.setStyle("-fx-font-size: 10px; -fx-text-fill: " + MUTED + ";");

        HBox bottom = new HBox();
        bottom.setAlignment(Pos.CENTER_LEFT);

        String priceStr = String.format(java.util.Locale.US, "$%.2f", price);
        Label mealPrice = new Label(priceStr);
        mealPrice.setStyle("-fx-font-weight: bold; -fx-text-fill: " + GREEN + ";");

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
            OrdersPage.addMeal(name, price, null);
            flashAdded(add);
        });

        bottom.getChildren().addAll(mealPrice, spacer, add);
        card.getChildren().addAll(mealName, details, bottom);

        return card;
    }

    private Button createAddButton(String name, String price, String fileName) {
        Button add = new Button("+");

        // زر دائري واضح بعلامة زائد بيضاء بجانب القلب
        add.setMinSize(32, 32);
        add.setPrefSize(32, 32);
        add.setMaxSize(32, 32);
        add.setAlignment(Pos.CENTER);
        add.setPadding(Insets.EMPTY);
        add.setText("+");
        add.setStyle(
                "-fx-background-color: " + GREEN + ";" +
                        "-fx-text-fill: #ffffff;" +
                        "-fx-background-radius: 50%;" +
                        "-fx-border-radius: 50%;" +
                        "-fx-font-family: 'Arial';" +
                        "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 0;" +
                        "-fx-alignment: center;" +
                        "-fx-cursor: hand;"
        );

        add.setOnAction(e -> {
            double priceValue = Double.parseDouble(price.replace("$", "").trim());
            OrdersPage.addMeal(name, priceValue, fileName);
            flashAdded(add);
        });

        return add;
    }

    // يظهر ✓ لمدة قصيرة بعد الإضافة ثم يرجع الزر "+" وبضل شغال
    private void flashAdded(Button add) {
        add.setText("✓");
        PauseTransition pause = new PauseTransition(Duration.seconds(0.6));
        pause.setOnFinished(ev -> add.setText("+"));
        pause.play();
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

        // الأطباق الأساسية الثابتة
        cards.getChildren().addAll(
                createPopularCard("Grilled Chicken", "Chicken, rice & salad", "$6.50", "chicken.png"),
                createPopularCard("Pasta Alfredo", "Creamy pasta with chicken", "$5.50", "pasta.png"),
                createPopularCard("Chicken Shawarma", "Fresh shawarma wrap", "$4.00", "burgere.png"),
                createPopularCard("Margherita Pizza", "Tomato sauce & cheese", "$6.00", "margherita.png"),
                createPopularCard("Coffee", "Fresh hot coffee", "$2.50", "coffee.png")
        );

        // الأطباق المضافة من لوحة المدير (تظهر كبطاقات نصية مرتبة بدون صور)
        for (ManagerDashboard.MealItem item : ManagerDashboard.customMenuItems) {
            cards.getChildren().add(
                    createCustomMealCard(item.getName(), item.getPrice())
            );
        }

        content.getChildren().addAll(back, createSectionTitle("All Popular Meals"), cards);
    }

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
    private void toggleFavorite(String name, String description, String price,
                                String imageFile, Button favoriteButton) {

        if (favoriteMeals.containsKey(name)) {
            favoriteMeals.remove(name);
        } else {
            favoriteMeals.put(name,
                    new FavoriteMeal(name, description, price, imageFile));
        }

        updateFavoriteButton(favoriteButton, name);

        if (favoritesButton != null &&
                content != null &&
                !content.getChildren().isEmpty() &&
                favoritesButton.getStyle().contains("#71594b")) {
            showFavorites();
        }
    }

    private Button createFavoriteButton(String name, String description,
                                        String price, String imageFile) {

        Button favorite = new Button();

        favorite.setMinSize(32, 32);
        favorite.setPrefSize(32, 32);
        favorite.setMaxSize(32, 32);

        updateFavoriteButton(favorite, name);

        favorite.setOnAction(e ->
                toggleFavorite(name, description, price, imageFile, favorite)
        );

        return favorite;
    }

    private void updateFavoriteButton(Button button, String name) {
        boolean isFavorite = favoriteMeals.containsKey(name);

        // قلب فارغ قبل الإضافة، وقلب ممتلئ باللون الأحمر بعد الضغط
        button.setText(isFavorite ? "\u2665" : "\u2661");
        button.setMinSize(32, 32);
        button.setPrefSize(32, 32);
        button.setMaxSize(32, 32);

        button.setStyle(
                "-fx-background-color: #f2e9df;" +
                        "-fx-text-fill: " + (isFavorite ? "#d93650" : GREEN) + ";" +
                        "-fx-background-radius: 50%;" +
                        "-fx-font-family: 'Segoe UI Symbol';" +
                        "-fx-font-size: 21px;" +
                        "-fx-font-weight: normal;" +
                        "-fx-padding: 0;" +
                        "-fx-alignment: center;" +
                        "-fx-cursor: hand;"
        );
    }

    private void showFavorites() {
        content.getChildren().clear();
        content.setSpacing(15);
        content.setPadding(new Insets(20));

        Button back = createLightButton("← Back to Home");
        back.setOnAction(e -> {
            selectMenu(homeButton);
            showHome();
        });

        FlowPane cards = new FlowPane();
        cards.setHgap(15);
        cards.setVgap(15);

        if (favoriteMeals.isEmpty()) {
            Label empty = new Label("♡  You haven't added any favorite meals yet.");
            empty.setStyle(
                    "-fx-font-size: 14px;" +
                            "-fx-text-fill: " + MUTED + ";"
            );
            content.getChildren().addAll(
                    back,
                    createSectionTitle("My Favorite Meals"),
                    empty
            );
            return;
        }

        for (FavoriteMeal meal : favoriteMeals.values()) {
            cards.getChildren().add(
                    createPopularCard(
                            meal.name,
                            meal.description,
                            meal.price,
                            meal.imageFile
                    )
            );
        }

        content.getChildren().addAll(
                back,
                createSectionTitle("My Favorite Meals ♥"),
                cards
        );
    }
}

