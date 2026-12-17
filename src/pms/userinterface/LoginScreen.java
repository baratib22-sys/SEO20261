package pms.userinterface;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.awt.GraphicsEnvironment;
import pms.applogic.LoginManager;


/**
 * Interface (boundary) class: the login screen (JavaFX).
 * The window is created only when display() is called, so the same
 * class also works without a screen (used by the console tests).
 */
public class LoginScreen {

    private String username;
    private String password;
    private final LoginManager loginManager = new LoginManager();

    // JavaFX controls (null until display() is called)
    private Stage stage;
    private TextField usernameField;
    private PasswordField passwordField;
    private Label messageLabel;

    /** Opens the login window. */
    public void display() {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        Fx.run(this::buildWindow);
    }

    public void enterLoginData(String username, String password) {
        this.username = username;
        this.password = password;
    }

    /** Sends the entered data to LoginManager and shows the result. */
    public boolean submitLogin() {
        boolean ok = loginManager.login(username, password);
        if (!ok) {
            showMessage(loginManager.getMessage());
        }
        return ok;
    }

    public void showMessage(String message) {
        if (messageLabel != null) {
            messageLabel.setText(message);
        } else {
            System.out.println("[LoginScreen] " + message);
        }
    }

    // ---------- JavaFX window ----------

    private void buildWindow() {
        stage = new Stage();
        Label title = new Label("Project Management System");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        usernameField = new TextField();
        passwordField = new PasswordField();
        Button loginButton = new Button("Login");
        loginButton.setDefaultButton(true);          // Enter key = Login
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setOnAction(e -> onLoginClicked());
        messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: #b41e1e;");
        messageLabel.setWrapText(true);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(24, 32, 24, 32));
        grid.add(title, 0, 0, 2, 1);
        grid.add(new Label("Please log in to continue"), 0, 1, 2, 1);
        grid.addRow(2, new Label("Username:"), usernameField);
        grid.addRow(3, new Label("Password:"), passwordField);
        grid.add(loginButton, 0, 4, 2, 1);
        grid.add(messageLabel, 0, 5, 2, 1);

        stage.setTitle("Project Management System - Login");
        stage.setScene(new Scene(grid, 360, 270));
        stage.show();
    }

    /** Reads the fields, runs the login, and closes this window on success. */
    private void onLoginClicked() {
        enterLoginData(usernameField.getText().trim(), passwordField.getText());
        if (submitLogin()) {
            stage.close();
        } else {
            passwordField.clear();
        }
    }
}
