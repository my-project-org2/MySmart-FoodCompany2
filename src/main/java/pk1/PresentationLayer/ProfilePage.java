package pk1.PresentationLayer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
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
import pk1.ServiceLayer.AuthService;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ProfilePage {

    private static final String DARK = "#3b302a";
    private static final String LIGHT = "#eae0d5";
    private static final String WHITE = "#fff8f0";
    private static final String TEXT = "#2c221e";
    private static final String MUTED = "#6e615b";
    private static final String BORDER = "#d6c8ba";

    private static Label displayedUsername;

    // Session-only data: no database
    private static final List<String> savedAddresses =
            new ArrayList<>();

    private static final List<String> savedPaymentMethods =
            new ArrayList<>();

    private static boolean orderNotifications = true;
    private static boolean promotionNotifications = false;

    private static String getUserName() {
        String name = LoginFrame.currentUsername;
        return name == null || name.trim().isEmpty()
                ? "Guest" : name;
    }

    private static String getUserEmail() {
        String email = LoginFrame.currentEmail;
        return email == null || email.trim().isEmpty()
                ? "No email available" : email;
    }

    // ================= MAIN VIEW =================

    public static Parent createView() {

        VBox root = new VBox(10);
        root.setPadding(new Insets(10));
        root.setAlignment(Pos.TOP_CENTER);
        root.setFillWidth(true);
        root.setMinSize(0, 0);
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        root.setStyle("-fx-background-color: " + LIGHT + ";");

        StackPane banner = createBanner();

        GridPane content = new GridPane();
        content.setHgap(10);
        content.setVgap(8);
        content.setAlignment(Pos.TOP_CENTER);
        content.setMinSize(0, 0);
        content.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        ColumnConstraints left = new ColumnConstraints();
        left.setPercentWidth(56);
        left.setHgrow(Priority.ALWAYS);
        left.setMinWidth(0);

        ColumnConstraints right = new ColumnConstraints();
        right.setPercentWidth(44);
        right.setHgrow(Priority.ALWAYS);
        right.setMinWidth(0);

        content.getColumnConstraints().addAll(left, right);

        VBox leftColumn = new VBox(9);
        leftColumn.setMaxWidth(Double.MAX_VALUE);
        leftColumn.getChildren().addAll(
                createProfileCard(),
                createAboutCard()
        );

        VBox rightColumn = new VBox(9);
        rightColumn.setMaxWidth(Double.MAX_VALUE);
        rightColumn.getChildren().addAll(
                createSettingsCard(),
                createLogoutButton()
        );

        content.add(leftColumn, 0, 0);
        content.add(rightColumn, 1, 0);

        GridPane.setHgrow(leftColumn, Priority.ALWAYS);
        GridPane.setHgrow(rightColumn, Priority.ALWAYS);

        root.getChildren().addAll(banner, content);

        return root;
    }

    // ================= BANNER =================

    private static StackPane createBanner() {

        StackPane banner = new StackPane();

        banner.setPrefWidth(700);
        banner.setMinWidth(0);
        banner.setMaxWidth(700);

        banner.setPrefHeight(145);
        banner.setMinHeight(135);
        banner.setMaxHeight(145);

        banner.setStyle(
                "-fx-background-color: " + DARK + ";" +
                        "-fx-background-radius: 15;"
        );

        ImageView background = loadImage("burgere.png");

        if (background != null) {

            Image image = background.getImage();

            background.setPreserveRatio(false);
            background.setSmooth(true);
            background.setManaged(false);
            background.setMouseTransparent(true);

            Runnable updateImage = () -> {

                double width = banner.getWidth();
                double height = banner.getHeight();

                if (width <= 0 || height <= 0) return;

                double imageWidth = image.getWidth();
                double imageHeight = image.getHeight();

                if (imageWidth <= 0 || imageHeight <= 0) return;

                double targetRatio = width / height;
                double imageRatio = imageWidth / imageHeight;

                double cropWidth = imageWidth;
                double cropHeight = imageHeight;

                if (imageRatio > targetRatio) {
                    cropWidth = imageHeight * targetRatio;
                } else {
                    cropHeight = imageWidth / targetRatio;
                }

                background.setViewport(new Rectangle2D(
                        (imageWidth - cropWidth) / 2,
                        (imageHeight - cropHeight) / 2,
                        cropWidth,
                        cropHeight
                ));

                background.setFitWidth(width);
                background.setFitHeight(height);
            };

            banner.widthProperty().addListener(
                    (obs, oldValue, newValue) -> updateImage.run()
            );

            banner.heightProperty().addListener(
                    (obs, oldValue, newValue) -> updateImage.run()
            );

            Rectangle imageClip = new Rectangle();

            imageClip.widthProperty().bind(
                    banner.widthProperty()
            );

            imageClip.heightProperty().bind(
                    banner.heightProperty()
            );

            imageClip.setArcWidth(20);
            imageClip.setArcHeight(20);

            background.setClip(imageClip);
            banner.getChildren().add(background);
        }

        Rectangle overlay = new Rectangle();

        overlay.widthProperty().bind(banner.widthProperty());
        overlay.heightProperty().bind(banner.heightProperty());

        overlay.setArcWidth(20);
        overlay.setArcHeight(20);
        overlay.setFill(Color.web(DARK, 0.45));
        overlay.setMouseTransparent(true);

        VBox bannerText = new VBox(5);
        bannerText.setAlignment(Pos.CENTER_LEFT);
        bannerText.setPadding(new Insets(15, 25, 15, 28));

        Label title = new Label("My Profile");
        title.setFont(Font.font("Serif", 25));
        title.setTextFill(Color.WHITE);
        title.setStyle("-fx-font-weight: bold;");

        Label subtitle = new Label(
                "Manage your account information"
        );

        subtitle.setFont(Font.font("Serif", 12));
        subtitle.setTextFill(Color.web("#fff4e9"));

        bannerText.getChildren().addAll(title, subtitle);

        StackPane.setAlignment(bannerText, Pos.CENTER_LEFT);

        banner.getChildren().addAll(overlay, bannerText);

        return banner;
    }

    // ================= PROFILE CARD =================

    private static VBox createProfileCard() {

        VBox card = new VBox(9);
        card.setPadding(new Insets(12));
        card.setMinWidth(0);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(cardStyle());

        HBox userInfo = new HBox(10);
        userInfo.setAlignment(Pos.CENTER_LEFT);

        StackPane avatar = createAvatar();

        VBox details = new VBox(4);
        details.setAlignment(Pos.CENTER_LEFT);

        displayedUsername = new Label(getUserName());
        displayedUsername.setFont(Font.font("Serif", 18));
        displayedUsername.setTextFill(Color.web(DARK));
        displayedUsername.setStyle("-fx-font-weight: bold;");

        Label email = new Label("✉   " + getUserEmail());
        email.setFont(Font.font("Serif", 10));
        email.setTextFill(Color.web(TEXT));
        email.setWrapText(true);

        details.getChildren().addAll(displayedUsername, email);
        HBox.setHgrow(details, Priority.ALWAYS);

        userInfo.getChildren().addAll(avatar, details);

        HBox statistics = new HBox(4);
        statistics.setAlignment(Pos.CENTER);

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

        VBox rating = createStat("★", "4.7", "Rating");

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
                new Separator(),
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
        outer.setFill(Color.web("#f0dfcf"));
        outer.setStroke(Color.web(BORDER));
        outer.setStrokeWidth(1.2);

        Circle head = new Circle(9);
        head.setFill(Color.web("#684737"));
        head.setTranslateY(-8);

        Ellipse body = new Ellipse(17, 13);
        body.setFill(Color.web("#684737"));
        body.setTranslateY(17);

        StackPane avatarImage = new StackPane(
                outer, body, head
        );

        Circle editCircle = new Circle(9);
        editCircle.setFill(Color.web(DARK));
        editCircle.setStroke(Color.WHITE);

        Label editIcon = new Label("✎");
        editIcon.setTextFill(Color.WHITE);
        editIcon.setFont(Font.font(9));

        StackPane editButton = new StackPane(
                editCircle, editIcon
        );

        editButton.setStyle("-fx-cursor: hand;");
        editButton.setOnMouseClicked(e -> editProfile());

        avatar.getChildren().addAll(
                avatarImage, editButton
        );

        StackPane.setAlignment(
                editButton, Pos.BOTTOM_RIGHT
        );

        return avatar;
    }

    // ================= STATISTICS =================

    private static VBox createStat(
            String icon,
            String number,
            String labelText) {

        VBox box = new VBox(2);
        box.setAlignment(Pos.CENTER);

        HBox top = new HBox(3);
        top.setAlignment(Pos.CENTER);

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(12));
        iconLabel.setTextFill(Color.web(DARK));

        Label numberLabel = new Label(number);
        numberLabel.setFont(Font.font("Serif", 13));
        numberLabel.setTextFill(Color.web(DARK));
        numberLabel.setStyle("-fx-font-weight: bold;");

        top.getChildren().addAll(iconLabel, numberLabel);

        Label label = new Label(labelText);
        label.setFont(Font.font("Serif", 10));
        label.setTextFill(Color.web(TEXT));

        box.getChildren().addAll(top, label);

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
        card.setPadding(new Insets(11, 13, 11, 13));
        card.setMinWidth(0);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(cardStyle());

        Label title = new Label("♡  About Me");
        title.setFont(Font.font("Serif", 13));
        title.setTextFill(Color.web(DARK));
        title.setStyle("-fx-font-weight: bold;");

        Label about = new Label("Food lover ♡");
        about.setFont(Font.font("Serif", 11));
        about.setTextFill(Color.web(TEXT));
        about.setPadding(new Insets(0, 0, 0, 15));

        card.getChildren().addAll(title, about);

        return card;
    }

    // ================= ACCOUNT SETTINGS =================

    private static VBox createSettingsCard() {

        VBox card = new VBox(0);
        card.setPadding(new Insets(9, 11, 7, 11));
        card.setMinWidth(0);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(cardStyle());

        Label title = new Label("⚙  Account Settings");
        title.setFont(Font.font("Serif", 13));
        title.setTextFill(Color.web(DARK));
        title.setStyle("-fx-font-weight: bold;");
        title.setPadding(new Insets(2, 0, 6, 0));

        card.getChildren().addAll(
                title,
                new Separator(),
                createSettingRow(
                        "✎", "Edit Profile",
                        ProfilePage::editProfile
                ),
                createSettingRow(
                        "♙", "Change Password",
                        ProfilePage::changePassword
                ),
                createSettingRow(
                        "⌖", "Delivery Addresses",
                        ProfilePage::deliveryAddresses
                ),
                createSettingRow(
                        "▰", "Payment Methods",
                        ProfilePage::paymentMethods
                ),
                createSettingRow(
                        "♧", "Notifications",
                        ProfilePage::notifications
                )
        );

        return card;
    }

    private static HBox createSettingRow(
            String icon,
            String text,
            Runnable action) {

        HBox row = new HBox(6);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(5, 2, 5, 2));
        row.setMinHeight(30);
        row.setMaxWidth(Double.MAX_VALUE);

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(11));
        iconLabel.setTextFill(Color.web(DARK));
        iconLabel.setMinWidth(16);

        Label title = new Label(text);
        title.setFont(Font.font("Serif", 10));
        title.setTextFill(Color.web(TEXT));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label arrow = new Label("›");
        arrow.setFont(Font.font(15));
        arrow.setTextFill(Color.web(DARK));

        row.getChildren().addAll(
                iconLabel, title, spacer, arrow
        );

        String normalStyle =
                "-fx-background-color: transparent;" +
                        "-fx-cursor: hand;" +
                        "-fx-border-color: transparent transparent " +
                        BORDER + " transparent;";

        String hoverStyle =
                "-fx-background-color: " + LIGHT + ";" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;";

        row.setStyle(normalStyle);

        row.setOnMouseClicked(e -> action.run());

        row.setOnMouseEntered(
                e -> row.setStyle(hoverStyle)
        );

        row.setOnMouseExited(
                e -> row.setStyle(normalStyle)
        );

        return row;
    }

    // ================= LOGOUT =================


    private static Button createLogoutButton() {

        Button logout = new Button("↪   Log Out");

        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setPrefHeight(42);
        logout.setFont(Font.font("Georgia", 13));

        logout.setStyle(
                "-fx-background-color: #3b302a;" +
                        "-fx-text-fill: #fff8f0;" +
                        "-fx-background-radius: 12;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"
        );

        logout.setOnAction(e -> {

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Log Out");
            dialog.setHeaderText(null);

            DialogPane pane = dialog.getDialogPane();

            pane.setStyle(
                    "-fx-background-color: #fff8f0;" +
                            "-fx-border-color: #d6c8ba;" +
                            "-fx-border-width: 1;"
            );

            pane.setPrefWidth(420);

            StackPane iconBox = new StackPane();
            iconBox.setPrefSize(65, 65);
            iconBox.setMaxSize(65, 65);

            Circle circle = new Circle(31);
            circle.setFill(Color.web("#f0e4d8"));

            Label icon = new Label("↪");
            icon.setFont(Font.font("Georgia", 31));
            icon.setTextFill(Color.web("#3b302a"));

            iconBox.getChildren().addAll(circle, icon);

            Label heading = new Label("Leaving so soon?");
            heading.setFont(Font.font("Georgia", 23));
            heading.setTextFill(Color.web("#3b302a"));
            heading.setStyle("-fx-font-weight: bold;");

            Label message = new Label(
                    "Are you sure you want to log out?\n" +
                            "We'll be here when you come back."
            );

            message.setFont(Font.font("Arial", 13));
            message.setTextFill(Color.web("#6e615b"));
            message.setTextAlignment(
                    javafx.scene.text.TextAlignment.CENTER
            );
            message.setAlignment(Pos.CENTER);
            message.setWrapText(true);

            VBox content = new VBox(16);
            content.setAlignment(Pos.CENTER);
            content.setPadding(new Insets(28, 25, 20, 25));

            content.getChildren().addAll(
                    iconBox,
                    heading,
                    message
            );

            pane.setContent(content);

            ButtonType confirmType = new ButtonType(
                    "Yes, Log Out",
                    ButtonBar.ButtonData.OK_DONE
            );

            ButtonType cancelType = new ButtonType(
                    "Cancel",
                    ButtonBar.ButtonData.CANCEL_CLOSE
            );

            pane.getButtonTypes().addAll(
                    cancelType,
                    confirmType
            );

            Button confirmButton =
                    (Button) pane.lookupButton(confirmType);

            confirmButton.setStyle(
                    "-fx-background-color: #3b302a;" +
                            "-fx-text-fill: white;" +
                            "-fx-background-radius: 10;" +
                            "-fx-font-size: 12px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-padding: 11 22;" +
                            "-fx-cursor: hand;"
            );

            Button cancelButton =
                    (Button) pane.lookupButton(cancelType);

            cancelButton.setStyle(
                    "-fx-background-color: #eae0d5;" +
                            "-fx-text-fill: #3b302a;" +
                            "-fx-background-radius: 10;" +
                            "-fx-font-size: 12px;" +
                            "-fx-padding: 11 22;" +
                            "-fx-cursor: hand;"
            );

            dialog.initOwner(logout.getScene().getWindow());

            dialog.showAndWait().ifPresent(result -> {

                if (result == confirmType) {

                    Stage stage = (Stage)
                            logout.getScene().getWindow();

                    try {
                        new LoginFrame().start(stage);
                    } catch (Exception ex) {
                        showMessage(
                                "Error",
                                "Unable to return to the login screen."
                        );
                    }
                }
            });
        });

        return logout;
    }


    // ================= EDIT PROFILE =================

    private static void editProfile() {

        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Edit Profile");
        dialog.setHeaderText(null);

        Label heading = dialogHeading("Edit Your Profile");

        Label subtitle = dialogSubtitle(
                "Update your personal information"
        );

        TextField nameField = new TextField(getUserName());
        nameField.setPromptText("Enter your username");
        styleInput(nameField);

        VBox content = new VBox(12,
                heading,
                subtitle,
                fieldLabel("Full Name"),
                nameField
        );

        content.setPadding(new Insets(20));
        dialog.getDialogPane().setContent(content);

        ButtonType save = new ButtonType(
                "Save Changes",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                save, ButtonType.CANCEL
        );

        styleDialog(dialog);

        Button saveButton = (Button)
                dialog.getDialogPane().lookupButton(save);

        saveButton.addEventFilter(
                javafx.event.ActionEvent.ACTION,
                event -> {

                    if (nameField.getText().trim().isEmpty()) {
                        showMessage(
                                "Invalid Name",
                                "Please enter a valid username."
                        );
                        event.consume();
                    }
                }
        );

        dialog.setResultConverter(button ->
                button == save
                        ? nameField.getText().trim()
                        : null
        );

        dialog.showAndWait().ifPresent(newName -> {

            AuthService.updateDisplayName(
                    LoginFrame.currentAccountType,
                    LoginFrame.currentEmail,
                    newName
            );

            LoginFrame.currentUsername = newName;

            if (displayedUsername != null) {
                displayedUsername.setText(newName);
            }

            showMessage(
                    "Profile Updated",
                    "Your name has been updated successfully!"
            );
        });
    }

    // ================= CHANGE PASSWORD =================

    private static void changePassword() {

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Change Password");
        dialog.setHeaderText(null);

        Label heading = dialogHeading("Change Password");

        Label subtitle = dialogSubtitle(
                "Keep your account secure"
        );

        PasswordField oldField = new PasswordField();
        oldField.setPromptText("Current password");

        PasswordField newField = new PasswordField();
        newField.setPromptText("At least 8 characters");

        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Repeat new password");

        styleInput(oldField);
        styleInput(newField);
        styleInput(confirmField);

        VBox content = new VBox(10,
                heading,
                subtitle,
                fieldLabel("Current Password"),
                oldField,
                fieldLabel("New Password"),
                newField,
                fieldLabel("Confirm Password"),
                confirmField
        );

        content.setPadding(new Insets(20));
        dialog.getDialogPane().setContent(content);

        ButtonType save = new ButtonType(
                "Save Changes",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                save, ButtonType.CANCEL
        );

        styleDialog(dialog);

        Button saveButton = (Button)
                dialog.getDialogPane().lookupButton(save);

        saveButton.addEventFilter(
                javafx.event.ActionEvent.ACTION,
                event -> {

                    if (oldField.getText().isEmpty()) {
                        showMessage(
                                "Invalid Password",
                                "Please enter your current password."
                        );
                        event.consume();
                        return;
                    }

                    if (newField.getText().length() < 8) {
                        showMessage(
                                "Invalid Password",
                                "New password must contain at least 8 characters."
                        );
                        event.consume();
                        return;
                    }

                    if (!newField.getText().equals(
                            confirmField.getText())) {

                        showMessage(
                                "Password Mismatch",
                                "New passwords do not match."
                        );

                        event.consume();
                        return;
                    }

                    boolean changed = AuthService.changePassword(
                            LoginFrame.currentAccountType,
                            LoginFrame.currentEmail,
                            oldField.getText(),
                            newField.getText()
                    );

                    if (!changed) {
                        showMessage(
                                "Incorrect Password",
                                "Current password is incorrect or the account is unavailable."
                        );
                        event.consume();
                    }
                }
        );

        dialog.showAndWait().ifPresent(result -> {

            if (result == save) {
                showMessage(
                        "Success",
                        "Password Changed Successfully!"
                );
            }
        });
    }

    // ================= DELIVERY ADDRESSES =================

    private static void deliveryAddresses() {

        manageTextEntries(
                "Delivery Addresses",
                "Enter delivery address",
                savedAddresses
        );
    }

    // ================= PAYMENT METHODS =================

    private static void paymentMethods() {

        manageTextEntries(
                "Payment Methods",
                "Payment method label (e.g. Cash on Delivery)",
                savedPaymentMethods
        );
    }

    // ================= ADD / REMOVE ENTRIES =================

    private static void manageTextEntries(
            String title,
            String placeholder,
            List<String> entries) {

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(null);

        Label heading = dialogHeading(title);

        Label subtitle = dialogSubtitle(
                "Add or remove your saved information"
        );

        ListView<String> list = new ListView<>();
        list.getItems().setAll(entries);
        list.setPrefHeight(170);

        list.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-border-color: " + BORDER + ";"
        );

        TextField input = new TextField();
        input.setPromptText(placeholder);
        styleInput(input);

        Button add = new Button("+ Add");
        Button remove = new Button("Remove Selected");

        styleActionButton(add, true);
        styleActionButton(remove, false);

        add.setOnAction(e -> {

            String value = input.getText().trim();

            if (value.isEmpty()) {
                showMessage(
                        "Empty Field",
                        "Please enter a value first."
                );
                return;
            }

            if (list.getItems().contains(value)) {
                showMessage(
                        "Duplicate Entry",
                        "This entry already exists."
                );
                return;
            }

            list.getItems().add(value);
            input.clear();
        });

        remove.setOnAction(e -> {

            int index = list.getSelectionModel()
                    .getSelectedIndex();

            if (index < 0) {
                showMessage(
                        "No Selection",
                        "Please select an entry to remove."
                );
                return;
            }

            list.getItems().remove(index);
        });

        HBox actions = new HBox(8, add, remove);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(12,
                heading,
                subtitle,
                list,
                fieldLabel("New Entry"),
                input,
                actions
        );

        content.setPadding(new Insets(20));
        dialog.getDialogPane().setContent(content);

        ButtonType save = new ButtonType(
                "Save Changes",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                save, ButtonType.CANCEL
        );

        styleDialog(dialog);

        dialog.showAndWait().ifPresent(result -> {

            if (result == save) {

                entries.clear();
                entries.addAll(list.getItems());

                showMessage(
                        "Saved Successfully",
                        "Your changes have been saved."
                );
            }
        });
    }

    // ================= NOTIFICATIONS =================

    private static void notifications() {

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Notification Settings");
        dialog.setHeaderText(null);

        Label heading = dialogHeading("Notifications");

        Label subtitle = dialogSubtitle(
                "Choose which notifications you want to receive"
        );

        CheckBox orders = new CheckBox(
                "Order and delivery notifications"
        );

        CheckBox promotions = new CheckBox(
                "Offers and promotions"
        );

        orders.setSelected(orderNotifications);
        promotions.setSelected(promotionNotifications);

        String checkStyle =
                "-fx-text-fill: " + DARK + ";" +
                        "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 13px;";

        orders.setStyle(checkStyle);
        promotions.setStyle(checkStyle);

        Label note = dialogSubtitle(
                "Preferences are saved for this session. " +
                        "No notification service is connected."
        );

        note.setWrapText(true);

        VBox content = new VBox(14,
                heading,
                subtitle,
                new Separator(),
                orders,
                promotions,
                note
        );

        content.setPadding(new Insets(20));
        dialog.getDialogPane().setContent(content);

        ButtonType save = new ButtonType(
                "Save Changes",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                save, ButtonType.CANCEL
        );

        styleDialog(dialog);

        dialog.showAndWait().ifPresent(result -> {

            if (result == save) {

                orderNotifications = orders.isSelected();
                promotionNotifications = promotions.isSelected();

                showMessage(
                        "Preferences Saved",
                        "Your notification preferences have been updated."
                );
            }
        });
    }

    // ================= DIALOG STYLING =================

    private static void styleDialog(Dialog<?> dialog) {

        DialogPane pane = dialog.getDialogPane();

        pane.setPrefWidth(440);

        pane.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-font-family: 'Serif';"
        );

        for (ButtonType type : pane.getButtonTypes()) {

            Button button = (Button)
                    pane.lookupButton(type);

            if (button == null) continue;

            boolean primary =
                    type.getButtonData() ==
                            ButtonBar.ButtonData.OK_DONE
                            || type.getButtonData() ==
                            ButtonBar.ButtonData.YES;

            styleActionButton(button, primary);
        }
    }

    private static void styleInput(TextInputControl field) {

        field.setPrefHeight(38);

        field.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-text-fill: " + TEXT + ";" +
                        "-fx-prompt-text-fill: " + MUTED + ";" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 9;" +
                        "-fx-font-size: 12px;"
        );
    }

    private static void styleActionButton(
            Button button,
            boolean primary) {

        button.setStyle(
                "-fx-background-color: " +
                        (primary ? DARK : LIGHT) + ";" +
                        "-fx-text-fill: " +
                        (primary ? WHITE : DARK) + ";" +
                        "-fx-background-radius: 12;" +
                        "-fx-padding: 8 18;" +
                        "-fx-font-family: 'Serif';" +
                        "-fx-font-size: 12px;" +
                        "-fx-cursor: hand;"
        );
    }

    private static Label dialogHeading(String text) {

        Label label = new Label(text);
        label.setFont(Font.font("Serif", 21));
        label.setTextFill(Color.web(DARK));
        label.setStyle("-fx-font-weight: bold;");

        return label;
    }

    private static Label dialogSubtitle(String text) {

        Label label = new Label(text);
        label.setFont(Font.font("Serif", 12));
        label.setTextFill(Color.web(MUTED));

        return label;
    }

    private static Label fieldLabel(String text) {

        Label label = new Label(text);

        label.setStyle(
                "-fx-text-fill: " + DARK + ";" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;"
        );

        return label;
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

            URL resource = ProfilePage.class.getResource(
                    "/" + fileName
            );

            if (resource == null) {
                return null;
            }

            Image image = new Image(
                    resource.toExternalForm()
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
            String message) {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        styleDialog(alert);
        alert.showAndWait();
    }
}