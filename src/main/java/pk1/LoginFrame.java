package pk1;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Line;
import javafx.stage.Stage;

public class LoginFrame extends Application {

    @Override
    public void start(Stage primaryStage) {
        HBox root = new HBox();
        root.setStyle("-fx-background-color: #3b302a;");
        root.setPrefSize(1000, 600);

        VBox leftPane = new VBox(20);
        leftPane.setAlignment(Pos.CENTER);
        leftPane.setPadding(new Insets(40));
        leftPane.setPrefWidth(500);

        Label brandTitle = new Label("MIDNIGHT ROAST");
        brandTitle.setStyle("-fx-font-family: 'serif'; -fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #e6dfd5;");

        Label brandSubtitle = new Label("SMART FOOD DELIVERY MANAGEMENT");
        brandSubtitle.setStyle("-fx-font-size: 10px; -fx-text-fill: #b5a89e; -fx-letter-spacing: 1px;");

        Label description = new Label("Fresh meals. Faster delivery.\nSmarter management.");
        description.setStyle("-fx-font-size: 13px; -fx-text-fill: #c5bba8; -fx-text-alignment: center;");
        description.setAlignment(Pos.CENTER);

        leftPane.getChildren().addAll(brandTitle, brandSubtitle, description);

        VBox rightPane = new VBox(14);
        rightPane.setAlignment(Pos.CENTER);
        rightPane.setPadding(new Insets(35));
        rightPane.setStyle("-fx-background-color: #d6ccc2; -fx-background-radius: 20px;");

        StackPane rightContainer = new StackPane(rightPane);
        rightContainer.setPadding(new Insets(30));
        HBox.setHgrow(rightContainer, Priority.ALWAYS);
        rightPane.setMaxWidth(440);
        rightPane.setMaxHeight(540);

        Label welcomeLabel = new Label("Welcome Back");
        welcomeLabel.setStyle("-fx-font-family: 'serif'; -fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c221e;");

        Label instructionLabel = new Label("Sign in to your account and manage\nyour food delivery system");
        instructionLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #6e615b; -fx-text-alignment: center;");

        TextField emailField = new TextField();
        emailField.setPromptText("Email or Phone Number");
        emailField.setStyle("-fx-background-color: #eae0d5; -fx-background-radius: 8px; -fx-padding: 10px; -fx-border-color: #b5a89e; -fx-border-radius: 8px; -fx-prompt-text-fill: #8c7d75;");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setStyle("-fx-background-color: #eae0d5; -fx-background-radius: 8px; -fx-padding: 10px; -fx-border-color: #b5a89e; -fx-border-radius: 8px; -fx-prompt-text-fill: #8c7d75;");

        CheckBox rememberMe = new CheckBox("Remember me");
        rememberMe.setStyle("-fx-text-fill: #5c4f48; -fx-font-size: 11px;");

        Hyperlink forgotPassword = new Hyperlink("Forgot password?");
        forgotPassword.setStyle("-fx-text-fill: #5c4f48; -fx-font-size: 11px; -fx-underline: false;");

        HBox optionsRow = new HBox(rememberMe, forgotPassword);
        optionsRow.setAlignment(Pos.CENTER_LEFT);
        optionsRow.setSpacing(120);

        Button loginButton = new Button("Log In  →");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setStyle("-fx-background-color: #3b302a; -fx-text-fill: #e6dfd5; -fx-font-weight: bold; -fx-background-radius: 20px; -fx-padding: 10px; -fx-cursor: hand;");

        loginButton.setOnAction(e -> {
            String userEmail = emailField.getText();
            System.out.println("Logging in with: " + userEmail);
        });

        Label orLabel = new Label("OR");
        orLabel.setStyle("-fx-text-fill: #8c7d75; -fx-font-size: 10px;");
        HBox separatorBox = new HBox(10, new Line(0, 0, 150, 0), orLabel, new Line(0, 0, 150, 0));
        separatorBox.setAlignment(Pos.CENTER);
        ((Line)separatorBox.getChildren().get(0)).setStroke(javafx.scene.paint.Color.web("#b5a89e"));
        ((Line)separatorBox.getChildren().get(2)).setStroke(javafx.scene.paint.Color.web("#b5a89e"));

        Button driverLoginButton = new Button("Login as Delivery Driver");
        driverLoginButton.setMaxWidth(Double.MAX_VALUE);
        driverLoginButton.setStyle("-fx-background-color: transparent; -fx-border-color: #8c7d75; -fx-border-radius: 20px; -fx-text-fill: #3b302a; -fx-font-weight: bold; -fx-padding: 8px; -fx-cursor: hand;");

        driverLoginButton.setOnAction(e -> {
            System.out.println("Redirecting to Driver view (driver.java)...");
        });

        HBox signupBox = new HBox(5);
        signupBox.setAlignment(Pos.CENTER);
        Label noAccount = new Label("New to Midnight Roast?");
        noAccount.setStyle("-fx-text-fill: #6e615b; -fx-font-size: 11px;");
        Hyperlink createAccountLink = new Hyperlink("Create an account");
        createAccountLink.setStyle("-fx-text-fill: #3b302a; -fx-font-weight: bold; -fx-font-size: 11px; -fx-underline: false;");
        signupBox.getChildren().addAll(noAccount, createAccountLink);

        rightPane.getChildren().addAll(
                welcomeLabel, instructionLabel,
                emailField, passwordField,
                optionsRow, loginButton,
                separatorBox, driverLoginButton,
                signupBox
        );

        root.getChildren().addAll(leftPane, rightContainer);

        Scene scene = new Scene(root);
        primaryStage.setTitle("Midnight Roast - Login");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}