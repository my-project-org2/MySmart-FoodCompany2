
package pk1;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.geometry.Rectangle2D;

import java.util.Optional;

public class ProfilePage {

    private static final String DARK = "#3b302a";
    private static final String LIGHT = "#eae0d5";
    private static final String WHITE = "#fff8f0";
    private static final String TEXT = "#2c221e";
    private static final String BORDER = "#d6c8ba";
    private static String getUserName() {
        return LoginFrame.currentUsername.isEmpty()
                ? "Guest"
                : LoginFrame.currentUsername;
    }

    private static String getUserEmail() {
        return LoginFrame.currentEmail.isEmpty()
                ? "No email available"
                : LoginFrame.currentEmail;
    }
    // ================= MAIN VIEW =================

    public static Parent createView() {

        VBox root = new VBox(10);

        root.setPadding(new Insets(10));
        root.setAlignment(Pos.TOP_CENTER);
        root.setFillWidth(true);

        root.setMinSize(0, 0);
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        root.setStyle(
                "-fx-background-color: " + LIGHT + ";"
        );

        // Banner

        StackPane banner = createBanner();

        // Main content: two equal responsive sections

        GridPane content = new GridPane();

        content.setHgap(10);
        content.setVgap(8);

        content.setAlignment(Pos.TOP_CENTER);

        content.setMinSize(0, 0);
        content.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        VBox.setVgrow(content, Priority.ALWAYS);

        // Left column: 56%

        ColumnConstraints leftConstraints =
                new ColumnConstraints();

        leftConstraints.setPercentWidth(56);
        leftConstraints.setHgrow(Priority.ALWAYS);
        leftConstraints.setFillWidth(true);
        leftConstraints.setMinWidth(0);

        // Right column: 44%

        ColumnConstraints rightConstraints =
                new ColumnConstraints();

        rightConstraints.setPercentWidth(44);
        rightConstraints.setHgrow(Priority.ALWAYS);
        rightConstraints.setFillWidth(true);
        rightConstraints.setMinWidth(0);

        content.getColumnConstraints().addAll(
                leftConstraints,
                rightConstraints
        );

        // Left column

        VBox leftColumn = new VBox(9);

        leftColumn.setAlignment(Pos.TOP_CENTER);
        leftColumn.setMinWidth(0);
        leftColumn.setMaxWidth(Double.MAX_VALUE);

        VBox profileCard = createProfileCard();
        VBox aboutCard = createAboutCard();

        leftColumn.getChildren().addAll(
                profileCard,
                aboutCard
        );

        // Right column

        VBox rightColumn = new VBox(9);

        rightColumn.setAlignment(Pos.TOP_CENTER);
        rightColumn.setMinWidth(0);
        rightColumn.setMaxWidth(Double.MAX_VALUE);

        VBox settingsCard = createSettingsCard();

        Button logout = createLogoutButton();

        rightColumn.getChildren().addAll(
                settingsCard,
                logout
        );

        // Add columns

        content.add(leftColumn, 0, 0);
        content.add(rightColumn, 1, 0);

        GridPane.setHgrow(leftColumn, Priority.ALWAYS);
        GridPane.setHgrow(rightColumn, Priority.ALWAYS);

        GridPane.setValignment(
                leftColumn,
                javafx.geometry.VPos.TOP
        );

        GridPane.setValignment(
                rightColumn,
                javafx.geometry.VPos.TOP
        );

        root.getChildren().addAll(
                banner,
                content
        );

        return root;
    }

    // ================= BANNER =================


    private static StackPane createBanner() {

        StackPane banner = new StackPane();

        banner.setPrefWidth(700);
        banner.setMinWidth(320);
        banner.setMaxWidth(700);

        banner.setPrefHeight(145);
        banner.setMinHeight(135);
        banner.setMaxHeight(145);

        ImageView background = loadImage("burgere.png");

        if (background != null) {

            Image image = background.getImage();

            background.setPreserveRatio(false);
            background.setSmooth(true);

            // Crop image without distorting its proportions
            Runnable updateImage = () -> {

                double width = banner.getWidth();
                double height = banner.getHeight();

                if (width <= 0 || height <= 0) return;

                double imageWidth = image.getWidth();
                double imageHeight = image.getHeight();

                double targetRatio = width / height;
                double imageRatio = imageWidth / imageHeight;

                double cropWidth = imageWidth;
                double cropHeight = imageHeight;

                if (imageRatio > targetRatio) {

                    cropWidth = imageHeight * targetRatio;

                } else {

                    cropHeight = imageWidth / targetRatio;
                }

                double x = (imageWidth - cropWidth) / 2;
                double y = (imageHeight - cropHeight) / 2;

                background.setViewport(
                        new Rectangle2D(
                                x,
                                y,
                                cropWidth,
                                cropHeight
                        )
                );

                background.setFitWidth(width);
                background.setFitHeight(height);
            };

            banner.widthProperty().addListener(
                    (obs, oldValue, newValue) -> updateImage.run()
            );

            banner.heightProperty().addListener(
                    (obs, oldValue, newValue) -> updateImage.run()
            );

            background.setMouseTransparent(true);

            Rectangle clip = new Rectangle();

            clip.widthProperty().bind(
                    banner.widthProperty()
            );

            clip.heightProperty().bind(
                    banner.heightProperty()
            );

            clip.setArcWidth(20);
            clip.setArcHeight(20);

            background.setClip(clip);

            banner.getChildren().add(background);

        } else {

            banner.setStyle(
                    "-fx-background-color: #79513e;" +
                            "-fx-background-radius: 20;"
            );
        }

        Rectangle overlay = new Rectangle();

        overlay.widthProperty().bind(
                banner.widthProperty()
        );

        overlay.heightProperty().bind(
                banner.heightProperty()
        );

        overlay.setFill(
                Color.web(DARK, 0.45)
        );

        overlay.setArcWidth(20);
        overlay.setArcHeight(20);

        VBox bannerText = new VBox(5);

        bannerText.setAlignment(
                Pos.CENTER_LEFT
        );

        bannerText.setPadding(
                new Insets(15, 25, 15, 28)
        );

        Label title = new Label("My Profile");

        title.setFont(
                Font.font("Serif", 25)
        );

        title.setTextFill(Color.WHITE);

        title.setStyle(
                "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Manage your account information"
        );

        subtitle.setFont(
                Font.font("Serif", 12)
        );

        subtitle.setTextFill(
                Color.web("#fff4e9")
        );

        bannerText.getChildren().addAll(
                title,
                subtitle
        );

        StackPane.setAlignment(
                bannerText,
                Pos.CENTER_LEFT
        );

        banner.getChildren().addAll(
                overlay,
                bannerText
        );

        return banner;
    }


    // ================= PROFILE CARD =================

    private static VBox createProfileCard() {

        VBox card = new VBox(9);

        card.setPadding(
                new Insets(12)
        );

        card.setMinWidth(0);
        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(cardStyle());

        HBox userInfo = new HBox(10);

        userInfo.setAlignment(
                Pos.CENTER_LEFT
        );

        StackPane avatar = createAvatar();

        VBox details = new VBox(4);

        details.setAlignment(
                Pos.CENTER_LEFT
        );

        Label name = new Label(getUserName());

        name.setFont(
                Font.font("Serif", 18)
        );

        name.setTextFill(
                Color.web(DARK)
        );

        name.setStyle(
                "-fx-font-weight: bold;"
        );

        Label email = new Label(
                "✉   " + getUserEmail()
        );

        email.setFont(
                Font.font("Serif", 10)
        );

        email.setTextFill(
                Color.web(TEXT)
        );

        email.setWrapText(true);

        details.getChildren().addAll(
                name,
                email
        );

        HBox.setHgrow(
                details,
                Priority.ALWAYS
        );

        userInfo.getChildren().addAll(
                avatar,
                details
        );

        Separator separator = new Separator();

        HBox statistics = new HBox(4);

        statistics.setAlignment(
                Pos.CENTER
        );

        VBox orders = createStat(
                "▣",
                String.valueOf(OrdersPage.getOrderCount()),
                "Orders"
        );

        VBox favorites = createStat(
                "♥",
                String.valueOf(DashBoard.getFavoriteCount()),
                "Favorites"
        );

        VBox rating = createStat(
                "★", "4.7", "Rating"
        );

        HBox.setHgrow(orders, Priority.ALWAYS);
        HBox.setHgrow(favorites, Priority.ALWAYS);
        HBox.setHgrow(rating, Priority.ALWAYS);

        statistics.getChildren().addAll(
                orders,
                createVerticalDivider(),
                favorites,
                createVerticalDivider(),
                rating
        );

        card.getChildren().addAll(
                userInfo,
                separator,
                statistics
        );

        return card;
    }

    // ================= AVATAR =================

    private static StackPane createAvatar() {

        StackPane avatar = new StackPane();

        avatar.setMinSize(65, 65);
        avatar.setPrefSize(65, 65);
        avatar.setMaxSize(65, 65);

        Circle outer = new Circle(32);

        outer.setFill(
                Color.web("#f0dfcf")
        );

        outer.setStroke(
                Color.web(BORDER)
        );

        outer.setStrokeWidth(1.2);

        Circle head = new Circle(9);

        head.setFill(
                Color.web("#684737")
        );

        head.setTranslateY(-8);

        Ellipse body = new Ellipse(17, 13);

        body.setFill(
                Color.web("#684737")
        );

        body.setTranslateY(17);

        StackPane avatarImage = new StackPane(
                outer,
                body,
                head
        );

        Circle editCircle = new Circle(9);

        editCircle.setFill(
                Color.web(DARK)
        );

        editCircle.setStroke(Color.WHITE);
        editCircle.setStrokeWidth(1);

        Label editIcon = new Label("✎");

        editIcon.setTextFill(Color.WHITE);

        editIcon.setFont(
                Font.font(9)
        );

        StackPane editButton = new StackPane(
                editCircle,
                editIcon
        );

        editButton.setOnMouseClicked(
                e -> editProfile()
        );

        avatar.getChildren().addAll(
                avatarImage,
                editButton
        );

        StackPane.setAlignment(
                editButton,
                Pos.BOTTOM_RIGHT
        );

        return avatar;
    }

    // ================= STATISTICS =================

    private static VBox createStat(
            String icon,
            String number,
            String labelText
    ) {

        VBox box = new VBox(2);

        box.setAlignment(
                Pos.CENTER
        );

        HBox top = new HBox(3);

        top.setAlignment(
                Pos.CENTER
        );

        Label iconLabel = new Label(icon);

        iconLabel.setFont(
                Font.font(12)
        );

        iconLabel.setTextFill(
                Color.web(DARK)
        );

        Label numberLabel = new Label(number);

        numberLabel.setFont(
                Font.font("Serif", 13)
        );

        numberLabel.setTextFill(
                Color.web(DARK)
        );

        numberLabel.setStyle(
                "-fx-font-weight: bold;"
        );

        top.getChildren().addAll(
                iconLabel,
                numberLabel
        );

        Label label = new Label(labelText);

        label.setFont(
                Font.font("Serif", 10)
        );

        label.setTextFill(
                Color.web(TEXT)
        );

        box.getChildren().addAll(
                top,
                label
        );

        return box;
    }

    private static Region createVerticalDivider() {

        Region divider = new Region();

        divider.setPrefWidth(1);
        divider.setMaxWidth(1);
        divider.setMinHeight(32);

        divider.setStyle(
                "-fx-background-color: " + BORDER + ";"
        );

        return divider;
    }

    // ================= ABOUT ME =================

    private static VBox createAboutCard() {

        VBox card = new VBox(5);

        card.setPadding(
                new Insets(11, 13, 11, 13)
        );

        card.setMinWidth(0);
        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(cardStyle());

        Label title = new Label(
                "❕  About Me"
        );

        title.setFont(
                Font.font("Serif", 13)
        );

        title.setTextFill(
                Color.web(DARK)
        );

        title.setStyle(
                "-fx-font-weight: bold;"
        );

        Label about = new Label(
                "Food lover ♡"
        );

        about.setFont(
                Font.font("Serif", 11)
        );

        about.setTextFill(
                Color.web(TEXT)
        );

        about.setPadding(
                new Insets(0, 0, 0, 15)
        );

        card.getChildren().addAll(
                title,
                about
        );

        return card;
    }

    // ================= ACCOUNT SETTINGS =================

    private static VBox createSettingsCard() {

        VBox card = new VBox(0);

        card.setPadding(
                new Insets(9, 11, 7, 11)
        );

        card.setMinWidth(0);
        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(cardStyle());

        Label title = new Label(
                "⚙  Account Settings"
        );

        title.setFont(
                Font.font("Serif", 13)
        );

        title.setTextFill(
                Color.web(DARK)
        );

        title.setStyle(
                "-fx-font-weight: bold;"
        );

        title.setPadding(
                new Insets(2, 0, 6, 0)
        );

        card.getChildren().add(title);
        card.getChildren().add(new Separator());

        card.getChildren().addAll(

                createSettingRow(
                        "♟",
                        "Edit Profile",
                        ProfilePage::editProfile
                ),

                createSettingRow(
                        "♙",
                        "Change Password",
                        ProfilePage::changePassword
                ),

                createSettingRow(
                        "●",
                        "Delivery Addresses",
                        ProfilePage::deliveryAddresses
                ),

                createSettingRow(
                        "▰",
                        "Payment Methods",
                        ProfilePage::paymentMethods
                ),

                createSettingRow(
                        "♟",
                        "Notifications",
                        ProfilePage::notifications
                )
        );

        return card;
    }

    private static HBox createSettingRow(
            String icon,
            String text,
            Runnable action
    ) {

        HBox row = new HBox(6);

        row.setAlignment(
                Pos.CENTER_LEFT
        );

        row.setPadding(
                new Insets(5, 2, 5, 2)
        );

        row.setMinHeight(30);
        row.setMaxWidth(Double.MAX_VALUE);

        Label iconLabel = new Label(icon);

        iconLabel.setFont(
                Font.font(11)
        );

        iconLabel.setTextFill(
                Color.web(DARK)
        );

        iconLabel.setMinWidth(16);

        Label title = new Label(text);

        title.setFont(
                Font.font("Serif", 10)
        );

        title.setTextFill(
                Color.web(TEXT)
        );

        title.setWrapText(true);

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        Label arrow = new Label("›");

        arrow.setFont(
                Font.font(15)
        );

        arrow.setTextFill(
                Color.web(DARK)
        );

        row.getChildren().addAll(
                iconLabel,
                title,
                spacer,
                arrow
        );

        row.setStyle(
                "-fx-cursor: hand;" +
                        "-fx-border-color: transparent transparent " +
                        BORDER + " transparent;"
        );

        row.setOnMouseClicked(
                e -> action.run()
        );

        row.setOnMouseEntered(e ->
                row.setStyle(
                        "-fx-background-color: " + LIGHT + ";" +
                                "-fx-cursor: hand;" +
                                "-fx-border-color: transparent transparent " +
                                BORDER + " transparent;"
                )
        );

        row.setOnMouseExited(e ->
                row.setStyle(
                        "-fx-background-color: transparent;" +
                                "-fx-cursor: hand;" +
                                "-fx-border-color: transparent transparent " +
                                BORDER + " transparent;"
                )
        );

        return row;
    }

    // ================= LOGOUT =================

    private static Button createLogoutButton() {

        Button logout = new Button(
                "⇥   Log Out"
        );

        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setPrefHeight(34);
        logout.setMinHeight(32);

        logout.setFont(
                Font.font("Serif", 12)
        );

        logout.setStyle(
                "-fx-background-color: " + DARK + ";" +
                        "-fx-text-fill: " + WHITE + ";" +
                        "-fx-background-radius: 16;" +
                        "-fx-cursor: hand;"
        );

        logout.setOnAction(e -> {

            Alert alert = new Alert(
                    Alert.AlertType.CONFIRMATION
            );

            alert.setTitle("Log Out");

            alert.setHeaderText(
                    "Are you sure you want to log out?"
            );

            alert.setContentText(
                    "You will return to the login page."
            );

            Optional<ButtonType> result =
                    alert.showAndWait();

            if (result.isPresent()
                    && result.get() == ButtonType.OK) {

                Scene scene = logout.getScene();

                if (scene != null
                        && scene.getWindow() instanceof Stage) {

                    Stage stage = (Stage) scene.getWindow();

                    try {

                        new LoginFrame().start(stage);

                    } catch (Exception ex) {

                        ex.printStackTrace();
                    }
                }
            }
        });

        return logout;
    }

    // ================= PROFILE ACTIONS =================

    private static void editProfile() {

        TextInputDialog nameDialog =
                new TextInputDialog("NAME");

        nameDialog.setTitle("Edit Profile");

        nameDialog.setHeaderText(
                "Edit your name"
        );

        nameDialog.setContentText("Name:");

        nameDialog.showAndWait().ifPresent(name ->

                showMessage(
                        "Profile",
                        "Your name entered: " + name +
                                "\nConnect this field to your user data to save it."
                )
        );
    }

    private static void changePassword() {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Change Password");

        PasswordField oldPassword = new PasswordField();

        oldPassword.setPromptText(
                "Current password"
        );

        PasswordField newPassword = new PasswordField();

        newPassword.setPromptText(
                "New password"
        );

        PasswordField confirmPassword = new PasswordField();

        confirmPassword.setPromptText(
                "Confirm new password"
        );

        VBox fields = new VBox(
                7,
                oldPassword,
                newPassword,
                confirmPassword
        );

        fields.setPadding(
                new Insets(10)
        );

        dialog.getDialogPane().setContent(fields);

        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK,
                ButtonType.CANCEL
        );

        dialog.showAndWait().ifPresent(result -> {

            if (result == ButtonType.OK) {

                if (newPassword.getText().isEmpty()
                        || !newPassword.getText().equals(
                        confirmPassword.getText())) {

                    showMessage(
                            "Error",
                            "Please enter matching new passwords."
                    );

                } else {

                    showMessage(
                            "Password",
                            "Password form completed. Connect it to your account data to save changes."
                    );
                }
            }
        });
    }

    private static void deliveryAddresses() {

        showMessage(
                "Delivery Addresses",
                "Your saved delivery addresses will appear here."
        );
    }

    private static void paymentMethods() {

        showMessage(
                "Payment Methods",
                "Your saved payment methods will appear here."
        );
    }

    private static void notifications() {

        showMessage(
                "Notifications",
                "Manage your order and delivery notifications here."
        );
    }

    // ================= HELPERS =================

    private static String cardStyle() {

        return
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 13;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 13;";
    }

    private static ImageView loadImage(String fileName) {

        try {

            if (ProfilePage.class.getResource(
                    "/" + fileName) == null) {

                return null;
            }

            Image image = new Image(
                    ProfilePage.class
                            .getResource("/" + fileName)
                            .toExternalForm()
            );

            ImageView view = new ImageView(image);

            view.setPreserveRatio(false);
            view.setSmooth(true);

            return view;

        } catch (Exception ex) {

            System.out.println(
                    "Image not found: " + fileName
            );

            return null;
        }
    }

    private static void showMessage(
            String title,
            String message
    ) {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
