package pk1.PresentationLayer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import java.util.Locale;

public final class StyledAlert {
    private StyledAlert() {}

    public static void show(String title, String message) {
        String key = title.toLowerCase(Locale.ROOT);

        boolean success = key.equals("success")
                || key.equals("saved")
                || key.equals("assigned")
                || key.equals("released")
                || key.contains("successfully");

        boolean warning = !success && (
                key.contains("invalid")
                        || key.contains("required")
                        || key.contains("ineligible")
                        || key.contains("busy")
                        || key.contains("failed")
                        || key.contains("missing")
                        || key.contains("no available")
                        || key.contains("no assignment")
                        || key.contains("select driver")
                        || key.contains("assigned driver")
                        || key.contains("manual selection")
                        || key.contains("error")
        );
        Alert alert = new Alert(warning ? Alert.AlertType.WARNING : Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        style(alert, success ? "✓" : warning ? "!" : "i", success ? "#438b58" : warning ? "#b77932" : "#806655");
        alert.showAndWait();
    }

    public static void style(Alert alert) {
        style(alert, "?", "#806655");
    }

    private static void style(Alert alert, String symbol, String accent) {
        String title = alert.getTitle();
        String header = alert.getHeaderText();
        String message = alert.getContentText();
        Window owner = Window.getWindows().stream().filter(w -> w.isShowing() && w.isFocused()).findFirst().orElse(null);
        if (owner != null) alert.initOwner(owner);
        alert.initStyle(StageStyle.UNDECORATED);
        DialogPane pane = alert.getDialogPane();
        alert.setHeaderText(null);
        alert.setGraphic(null);
        pane.setStyle("-fx-background-color: #fff8f0; -fx-border-color: #b5a89e; -fx-border-width: 1; -fx-padding: 22; -fx-font-family: 'Segoe UI';");
        pane.setPrefWidth(440);
        Label brand = new Label("SMART FOOD DELIVERY");
        brand.setStyle("-fx-text-fill: #806655; -fx-font-size: 11px; -fx-font-weight: bold;");
        Label icon = new Label(symbol);
        icon.setAlignment(Pos.CENTER);
        icon.setMinSize(46,46);
        icon.setStyle("-fx-background-color: " + accent + "; -fx-background-radius: 50; -fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");
        Label heading = new Label(title == null ? "Notice" : title);
        heading.setWrapText(true);
        heading.setStyle("-fx-text-fill: #3b302a; -fx-font-size: 21px; -fx-font-weight: bold;");
        HBox top = new HBox(14, icon, heading);
        top.setAlignment(Pos.CENTER_LEFT);
        String bodyText = (header == null || header.isBlank() ? "" : header + "\n\n") + (message == null ? "" : message);
        Label body = new Label(bodyText);
        body.setWrapText(true);
        body.setMaxWidth(390);
        body.setStyle("-fx-text-fill: #2c221e; -fx-font-size: 14px; -fx-line-spacing: 5px;");
        Separator line = new Separator();
        VBox content = new VBox(15, brand, top, line, body);
        content.setPadding(new Insets(0,0,15,0));
        pane.setContent(content);
        for (ButtonType type : pane.getButtonTypes()) {
            Button button = (Button) pane.lookupButton(type);
            boolean secondary = type.getButtonData().isCancelButton();
            String base = "-fx-background-radius: 9; -fx-padding: 10 24; -fx-font-weight: bold; -fx-cursor: hand; -fx-text-fill: " + (secondary ? "#3b302a" : "white") + "; -fx-background-color: ";
            String normal = secondary ? "#eae0d5" : "#3b302a";
            button.setStyle(base + normal + ";");
            button.setOnMouseEntered(e -> button.setStyle(base + (secondary ? "#d6ccc2" : "#806655") + ";"));
            button.setOnMouseExited(e -> button.setStyle(base + normal + ";"));
        }
    }
}
