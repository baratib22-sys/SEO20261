package pms.userinterface;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.awt.GraphicsEnvironment;
import javafx.beans.property.ReadOnlyObjectWrapper;
import java.util.function.Function;
import pms.applogic.UserManager;
import pms.database.UserAccount;

import java.util.List;

/**
 * Interface (boundary) class: the screen used by the Admin to manage users (JavaFX).
 * The window is created only when display() is called, so the same class
 * also works without a screen (used by the console tests).
 */
public class AdminForm {

    private static final String[] ROLES = {"Admin", "Project Manager", "Team Member"};

    private int selectedUserId;
    private String selectedRole;
    private final UserManager userManager = new UserManager();

    // JavaFX controls (null until display() is called)
    private Stage stage;
    private TableView<UserAccount> table;
    private TextField usernameField;
    private PasswordField passwordField;
    private ComboBox<String> roleBox;
    private Label statusLabel;

    /** Opens the Manage Users window. */
    public void display() {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        Fx.run(() -> {
            buildWindow();
            showUsers();
        });
    }

    /** Loads the users from UserManager and shows them. */
    public List<UserAccount> showUsers() {
        List<UserAccount> users = userManager.getAllUsers();
        if (table != null) {
            table.getItems().setAll(users);
        } else {
            System.out.println("[AdminForm] Users:");
            for (UserAccount u : users) {
                System.out.println("   " + u.getUserId() + " | " + u.getUsername()
                        + " | " + u.getRole() + " | " + u.getAccountStatus());
            }
        }
        return users;
    }

    public boolean addUser(UserAccount user) {
        return report(userManager.createUser(user));
    }

    public boolean editUser(UserAccount user) {
        selectedUserId = user == null ? 0 : user.getUserId();
        return report(userManager.updateUser(user));
    }

    public boolean deleteUser(int userId) {
        selectedUserId = userId;
        return report(userManager.deleteUser(userId));
    }

    public boolean changeUserRole(int userId, String role) {
        selectedUserId = userId;
        selectedRole = role;
        return report(userManager.changeRole(userId, role));
    }

    /** Shows the confirmation or the error message. */
    private boolean report(boolean ok) {
        String text = userManager.getMessage();
        if (statusLabel != null) {
            statusLabel.setStyle(ok ? "-fx-text-fill: #147828;" : "-fx-text-fill: #b41e1e;");
            statusLabel.setText(text);
            if (ok) {
                clearForm();
                showUsers();
            }
        } else {
            System.out.println("[AdminForm] " + (ok ? "OK: " : "ERROR: ") + text);
        }
        return ok;
    }

    // ---------- JavaFX window ----------

    private void buildWindow() {
        stage = new Stage();
        Label title = new Label("Manage Users");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        addColumn("ID", UserAccount::getUserId);
        addColumn("Username", UserAccount::getUsername);
        addColumn("Role", UserAccount::getRole);
        addColumn("Status", UserAccount::getAccountStatus);
        table.getSelectionModel().selectedItemProperty().addListener((o, old, u) -> onRowSelected(u));
        VBox.setVgrow(table, Priority.ALWAYS);

        usernameField = new TextField();
        passwordField = new PasswordField();
        roleBox = new ComboBox<>();
        roleBox.getItems().addAll(ROLES);
        roleBox.getSelectionModel().selectFirst();

        GridPane fields = new GridPane();
        fields.setHgap(10);
        fields.setVgap(8);
        fields.addRow(0, new Label("Username:"), usernameField, new Label("Password:"), passwordField);
        fields.addRow(1, new Label("Role:"), roleBox);
        fields.add(new Label("(leave the password empty to keep it)"), 2, 1, 2, 1);

        HBox buttons = new HBox(8,
                button("Add", this::onAdd), button("Edit", this::onEdit),
                button("Delete", this::onDelete), button("Change Role", this::onChangeRole),
                button("Clear", this::clearForm));
        statusLabel = new Label();

        VBox root = new VBox(10, title, table, fields, buttons, statusLabel);
        root.setPadding(new Insets(16, 20, 16, 20));
        stage.setTitle("Project Management System - Manage Users");
        stage.setScene(new Scene(root, 720, 520));
        stage.show();
    }

    private <T> void addColumn(String name, Function<UserAccount, T> getter) {
        TableColumn<UserAccount, T> column = new TableColumn<>(name);
        column.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(getter.apply(c.getValue())));
        table.getColumns().add(column);
    }

    private Button button(String text, Runnable action) {
        Button b = new Button(text);
        b.setOnAction(e -> action.run());
        return b;
    }

    /** Copies the selected table row into the form. */
    private void onRowSelected(UserAccount u) {
        if (u == null) {
            return;
        }
        selectedUserId = u.getUserId();
        usernameField.setText(u.getUsername());
        roleBox.setValue(u.getRole());
        passwordField.clear();
    }

    private UserAccount formUser() {
        return new UserAccount(usernameField.getText().trim(), passwordField.getText(), roleBox.getValue());
    }

    private void onAdd() {
        addUser(formUser());
    }

    private void onEdit() {
        UserAccount u = formUser();
        u.setUserId(selectedUserId);
        editUser(u);
    }

    private void onDelete() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Delete the selected user?",
                ButtonType.YES, ButtonType.NO);
        alert.initOwner(stage);
        if (alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            deleteUser(selectedUserId);
        }
    }

    private void onChangeRole() {
        changeUserRole(selectedUserId, roleBox.getValue());
    }

    private void clearForm() {
        selectedUserId = 0;
        usernameField.clear();
        passwordField.clear();
        roleBox.getSelectionModel().selectFirst();
        table.getSelectionModel().clearSelection();
    }
}
