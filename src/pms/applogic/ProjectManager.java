package pms.applogic;

import pms.database.DatabaseConnection;
import pms.database.Project;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Control class for the "Manage Projects" use case. */
public class ProjectManager {

    private Project project;
    private String message = "";

    private static Connection con() {
        return DatabaseConnection.getInstance().getConnection();
    }

    public boolean createProject(Project project) {
        this.project = project;
        if (!validateProjectData(project)) {
            return false;
        }
        if (nameExists(project.getProjectName(), 0)) {                  // alternative flow 6.B
            message = "A project with the same name already exists. Choose a different name.";
            return false;
        }
        if (!project.saveProject()) {
            message = "The project could not be saved.";
            return false;
        }
        message = "Project added successfully.";
        return true;
    }

    public boolean updateProject(Project project) {
        this.project = project;
        if (!validateProjectData(project)) {
            return false;
        }
        if (nameExists(project.getProjectName(), project.getProjectId())) {
            message = "A project with the same name already exists. Choose a different name.";
            return false;
        }
        if (!project.updateProject()) {
            message = "The selected project does not exist.";
            return false;
        }
        message = "Project updated successfully.";
        return true;
    }

    public boolean deleteProject(int projectId) {
        try {
            try (PreparedStatement ps = con().prepareStatement("DELETE FROM project WHERE project_id = ?")) {
                ps.setInt(1, projectId);
                if (ps.executeUpdate() == 0) {
                    message = "The selected project does not exist.";
                    return false;
                }
            }
            message = "Project deleted successfully.";
            return true;
        } catch (SQLException e) {
            message = "Database error: " + e.getMessage();
            return false;
        }
    }

    /** Checks the project data (alternative flows 5.A and 6.A). */
    public boolean validateProjectData(Project p) {
        if (p == null || p.getProjectName() == null || p.getProjectName().isBlank()
                || p.getStartDate() == null || p.getDeadline() == null) {
            message = "Required information is missing. Please complete the fields.";
            return false;
        }
        if (p.getDeadline().isBefore(p.getStartDate())) {
            message = "The deadline is before the start date. Enter valid dates.";
            return false;
        }
        if (p.getBudget() < 0) {
            message = "The budget cannot be negative.";
            return false;
        }
        return true;
    }

    /** @return all projects (used to show the project list). */
    public List<Project> getAllProjects() {
        List<Project> list = new ArrayList<>();
        try (Statement st = con().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM project ORDER BY project_id")) {
            while (rs.next()) {
                Project p = new Project();
                p.setProjectId(rs.getInt("project_id"));
                p.setProjectName(rs.getString("project_name"));
                p.setDescription(rs.getString("description"));
                Date s = rs.getDate("start_date");
                Date d = rs.getDate("deadline");
                p.setStartDate(s == null ? null : s.toLocalDate());
                p.setDeadline(d == null ? null : d.toLocalDate());
                p.setBudget(rs.getDouble("budget"));
                p.setProgress(rs.getDouble("progress"));
                p.setStatus(rs.getString("status"));
                list.add(p);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("getAllProjects failed", e);
        }
        return list;
    }

    public String getMessage() {
        return message;
    }

    private boolean nameExists(String name, int exceptProjectId) {
        try (PreparedStatement ps = con().prepareStatement(
                "SELECT 1 FROM project WHERE LOWER(project_name) = LOWER(?) AND project_id <> ?")) {
            ps.setString(1, name);
            ps.setInt(2, exceptProjectId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("nameExists failed", e);
        }
    }
}
