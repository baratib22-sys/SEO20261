package pms.database;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/** Entity class: stores the data of a project, and saves and updates it. */
public class Project {

    private int projectId;
    private String projectName;
    private String description;
    private LocalDate startDate;
    private LocalDate deadline;
    private double budget;
    private double progress;
    private String status = "Not Started";

    public Project() { }

    public Project(String projectName, LocalDate startDate, LocalDate deadline, double budget) {
        this.projectName = projectName;
        this.startDate = startDate;
        this.deadline = deadline;
        this.budget = budget;
    }

    private static Connection con() {
        return DatabaseConnection.getInstance().getConnection();
    }

    /** Inserts this project in the database and stores the generated id. */
    public boolean saveProject() {
        String sql = "INSERT INTO project (project_name, description, start_date, deadline, budget, progress, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, projectName);
            ps.setString(2, description);
            ps.setDate(3, startDate == null ? null : Date.valueOf(startDate));
            ps.setDate(4, deadline == null ? null : Date.valueOf(deadline));
            ps.setDouble(5, budget);
            ps.setDouble(6, progress);
            ps.setString(7, status);
            if (ps.executeUpdate() != 1) {
                return false;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    projectId = keys.getInt(1);
                }
            }
            return true;
        } catch (SQLException e) {
            System.err.println("saveProject failed: " + e.getMessage());
            return false;
        }
    }

    /** Updates the stored project that has the same projectId. */
    public boolean updateProject() {
        String sql = "UPDATE project SET project_name = ?, description = ?, start_date = ?, deadline = ?, budget = ? "
                   + "WHERE project_id = ?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setString(1, projectName);
            ps.setString(2, description);
            ps.setDate(3, startDate == null ? null : Date.valueOf(startDate));
            ps.setDate(4, deadline == null ? null : Date.valueOf(deadline));
            ps.setDouble(5, budget);
            ps.setInt(6, projectId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("updateProject failed: " + e.getMessage());
            return false;
        }
    }

    // ---------- getters and setters ----------
    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }
    public String getProjectName() { return projectName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public double getBudget() { return budget; }
    public void setBudget(double budget) { this.budget = budget; }
    public double getProgress() { return progress; }
    public void setProgress(double progress) { this.progress = progress; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "#" + projectId + " " + projectName + " (" + startDate + " -> " + deadline
             + ", budget " + budget + ", " + status + ", " + progress + "%)";
    }
}
