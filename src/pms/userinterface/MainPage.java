package pms.userinterface;


import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.awt.GraphicsEnvironment;
import javafx.application.Platform;

/**
 * Interface (boundary) class: the main page that matches the user's role (JavaFX).
 * Role-based access: each role sees only its own menu.
 */
public class MainPage {

    private int userId;
    private String username;
    private String role;

    private Stage stage;

    public MainPage(int userId, String username, String role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
    }

    /** Shows the menu that is allowed for the user's role. */
    public void showDashboard() {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("[MainPage] Welcome " + username + " (" + role + ")");
            System.out.println("           Menu: " + String.join(" | ", menuFor(role)));
            return;
        }
        Fx.run(this::buildWindow);
    }

    public void showProjects() {
        new ProjectForm().display();
    }

    public void logout() {
        if (stage != null) {
            new LoginScreen().display();   // open first, so the application stays alive
            stage.close();
        } else {
            System.out.println("[MainPage] " + username + " logged out.");
        }
    }

    // ---------- JavaFX window ----------

    private static String[] menuFor(String role) {
        switch (role) {
            case "Admin":           return new String[] {"Manage Users"};
            case "Project Manager": return new String[] {"Manage Projects"};
            default:                return new String[0];
        }
    }

    private void buildWindow() {
        stage = new Stage();
        Label welcome = new Label("Welcome, " + username);
        welcome.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        VBox root = new VBox(10, welcome, new Label("Role: " + role));
        root.setPadding(new Insets(24, 32, 24, 32));
        for (String item : menuFor(role)) {
            root.getChildren().add(wideButton(item, () -> onMenuClicked(item)));
        }
        if (menuFor(role).length == 0) {
            root.getChildren().add(new Label("No functions are available for this role yet."));
        }
        root.getChildren().add(wideButton("Logout", this::logout));

        stage.setTitle("Project Management System - Main Page");
        stage.setScene(new Scene(root, 380, -1));
        stage.setOnCloseRequest(e -> Platform.runLater(Platform::exit));
        stage.show();
    }

    private Button wideButton(String text, Runnable action) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setOnAction(e -> action.run());
        return b;
    }

    private void onMenuClicked(String item) {
        if ("Manage Users".equals(item)) {
            new AdminForm().display();
        } else if ("Manage Projects".equals(item)) {
            new ProjectForm().display();
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION,
                    "\"" + item + "\" has no graphical screen in this version.");
            alert.initOwner(stage);
            alert.showAndWait();
        }
    }
}
