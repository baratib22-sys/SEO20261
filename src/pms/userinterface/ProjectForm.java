package pms.userinterface;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import pms.applogic.ProjectManager;
import pms.database.Project;

import java.awt.GraphicsEnvironment;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

/** Interface (boundary) class: the project list and the project entry form (JavaFX). */
public class ProjectForm {

    private String projectName;
    private String description;
    private LocalDate startDate;
    private LocalDate deadline;
    private double budget;
    private int selectedProjectId;
    private final ProjectManager projectManager = new ProjectManager();

    // JavaFX controls (null until display() is called)
    private Stage stage;
    private TableView<Project> table;
    private TextField nameField;
    private TextField descriptionField;
    private TextField budgetField;
    private DatePicker startPicker;
    private DatePicker deadlinePicker;
    private Label statusLabel;

    /** Opens the Manage Projects window. */
    public void display() {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        Fx.run(() -> {
            buildWindow();
            showProjects();
        });
    }

    public boolean addProject(String name, LocalDate startDate, LocalDate deadline, double budget) {
        setProjectData(name, startDate, deadline, budget);
        return report(projectManager.createProject(currentProject()));
    }

    /** Updates the project with the given id using the data currently in the form. */
    public boolean editProject(int projectId) {
        Project p = currentProject();
        p.setProjectId(projectId);
        return report(projectManager.updateProject(p));
    }

    public boolean deleteProject(int projectId) {
        return report(projectManager.deleteProject(projectId));
    }

    public List<Project> showProjects() {
        List<Project> projects = projectManager.getAllProjects();
        if (table != null) {
            table.getItems().setAll(projects);
        } else {
            System.out.println("[ProjectForm] Projects:");
            for (Project p : projects) {
                System.out.println("   " + p);
            }
        }
        return projects;
    }

    public void setProjectData(String name, LocalDate startDate, LocalDate deadline, double budget) {
        this.projectName = name;
        this.startDate = startDate;
        this.deadline = deadline;
        this.budget = budget;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    private Project currentProject() {
        Project p = new Project(projectName, startDate, deadline, budget);
        p.setDescription(description);
        return p;
    }

    /** Shows the confirmation or the error message. */
    private boolean report(boolean ok) {
        String text = projectManager.getMessage();
        if (statusLabel != null) {
            showStatus(text, ok);
            if (ok) {
                clearForm();
                showProjects();
            }
        } else {
            System.out.println("[ProjectForm] " + (ok ? "OK: " : "ERROR: ") + text);
        }
        return ok;
    }

    private void showStatus(String text, boolean ok) {
        statusLabel.setStyle(ok ? "-fx-text-fill: #147828;" : "-fx-text-fill: #b41e1e;");
        statusLabel.setText(text);
    }

    // ---------- JavaFX window ----------

    private void buildWindow() {
        stage = new Stage();
        Label title = new Label("Manage Projects");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        column("ID", Project::getProjectId);
        column("Name", Project::getProjectName);
        column("Description", Project::getDescription);
        column("Start", Project::getStartDate);
        column("Deadline", Project::getDeadline);
        column("Budget", Project::getBudget);
        column("Status", Project::getStatus);
        table.getSelectionModel().selectedItemProperty().addListener((o, old, p) -> onRowSelected(p));
        VBox.setVgrow(table, Priority.ALWAYS);

        nameField = new TextField();
        descriptionField = new TextField();
        budgetField = new TextField();
        startPicker = new DatePicker();
        deadlinePicker = new DatePicker();

        GridPane fields = new GridPane();
        fields.setHgap(10);
        fields.setVgap(8);
        fields.addRow(0, new Label("Name:"), nameField, new Label("Budget:"), budgetField);
        fields.addRow(1, new Label("Start date:"), startPicker, new Label("Deadline:"), deadlinePicker);
        fields.addRow(2, new Label("Description:"));
        fields.add(descriptionField, 1, 2, 3, 1);

        HBox buttons = new HBox(8, button("Add", this::onAdd), button("Edit", this::onEdit),
                button("Delete", this::onDelete), button("Clear", this::clearForm));
        statusLabel = new Label();

        VBox root = new VBox(10, title, table, fields, buttons, statusLabel);
        root.setPadding(new Insets(16, 20, 16, 20));
        stage.setTitle("Project Management System - Manage Projects");
        stage.setScene(new Scene(root, 860, 560));
        stage.show();
    }

    private void column(String name, Function<Project, Object> getter) {
        TableColumn<Project, Object> c = new TableColumn<>(name);
        c.setCellValueFactory(x -> new ReadOnlyObjectWrapper<>(getter.apply(x.getValue())));
        table.getColumns().add(c);
    }

    private Button button(String text, Runnable action) {
        Button b = new Button(text);
        b.setOnAction(e -> action.run());
        return b;
    }

    /** Copies the selected table row into the form. */
    private void onRowSelected(Project p) {
        if (p == null) {
            return;
        }
        selectedProjectId = p.getProjectId();
        nameField.setText(p.getProjectName());
        descriptionField.setText(p.getDescription() == null ? "" : p.getDescription());
        startPicker.setValue(p.getStartDate());
        deadlinePicker.setValue(p.getDeadline());
        budgetField.setText(String.valueOf(p.getBudget()));
    }

    /** Reads the form into the fields of this class; false if the budget is not a number. */
    private boolean readForm() {
        double value = 0;
        String text = budgetField.getText().trim();
        try {
            value = text.isEmpty() ? 0 : Double.parseDouble(text);
        } catch (NumberFormatException e) {
            showStatus("The budget must be a number.", false);
            return false;
        }
        setProjectData(nameField.getText().trim(), startPicker.getValue(), deadlinePicker.getValue(), value);
        setDescription(descriptionField.getText().trim());
        return true;
    }

    private void onAdd() {
        if (readForm()) {
            report(projectManager.createProject(currentProject()));
        }
    }

    private void onEdit() {
        if (readForm()) {
            editProject(selectedProjectId);
        }
    }

    private void onDelete() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Delete the selected project?",
                ButtonType.YES, ButtonType.NO);
        alert.initOwner(stage);
        if (alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            deleteProject(selectedProjectId);
        }
    }

    private void clearForm() {
        selectedProjectId = 0;
        nameField.clear();
        descriptionField.clear();
        budgetField.clear();
        startPicker.setValue(null);
        deadlinePicker.setValue(null);
        table.getSelectionModel().clearSelection();
    }
}
