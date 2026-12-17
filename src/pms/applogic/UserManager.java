package pms.applogic;

import pms.database.DatabaseConnection;
import pms.database.UserAccount;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Control class for the "Manage Users" use case: adds, updates and
 * deletes users and changes user roles.
 */
public class UserManager {

    private static final List<String> ROLES = List.of("Admin", "Project Manager", "Team Member");

    private UserAccount userAccount;
    private String message = "";

    private static Connection con() {
        return DatabaseConnection.getInstance().getConnection();
    }

    /** Validates the user information (alternative flow 5.A). */
    private boolean validateUserData(UserAccount u, boolean passwordRequired) {
        if (u == null || isBlank(u.getUsername()) || isBlank(u.getRole())
                || (passwordRequired && isBlank(u.getPassword()))) {
            message = "Required information is missing. Please complete the fields.";
            return false;
        }
        if (!ROLES.contains(u.getRole())) {
            message = "Invalid role. Use: Admin, Project Manager or Team Member.";
            return false;
        }
        return true;
    }

    public boolean createUser(UserAccount user) {
        userAccount = user;
        if (!validateUserData(user, true)) {
            return false;
        }
        String sql = "INSERT INTO user_account (username, password, role, account_status) "
                   + "VALUES (?, ?, ?, 'ACTIVE')";
        try (PreparedStatement ps = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, UserAccount.hashPassword(user.getPassword()));
            ps.setString(3, user.getRole());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setUserId(keys.getInt(1));
                }
            }
            message = "User added successfully.";
            return true;
        } catch (SQLException e) {
            message = isDuplicate(e) ? "This username already exists."
                                     : "Database error: " + e.getMessage();
            return false;
        }
    }

    public boolean updateUser(UserAccount user) {
        userAccount = user;
        if (user == null || !userExists(user.getUserId())) {
            message = "The selected user does not exist.";          // alternative flow 3.A
            return false;
        }
        if (!validateUserData(user, false)) {
            return false;
        }
        boolean changePassword = !isBlank(user.getPassword());
        String sql = changePassword
                ? "UPDATE user_account SET username = ?, role = ?, password = ? WHERE user_id = ?"
                : "UPDATE user_account SET username = ?, role = ? WHERE user_id = ?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getRole());
            if (changePassword) {
                ps.setString(3, UserAccount.hashPassword(user.getPassword()));
                ps.setInt(4, user.getUserId());
            } else {
                ps.setInt(3, user.getUserId());
            }
            ps.executeUpdate();
            message = "User updated successfully.";
            return true;
        } catch (SQLException e) {
            message = isDuplicate(e) ? "This username already exists."
                                     : "Database error: " + e.getMessage();
            return false;
        }
    }

    public boolean deleteUser(int userId) {
        if (!userExists(userId)) {
            message = "The selected user does not exist.";          // alternative flow 3.A
            return false;
        }
        try {
            run("DELETE FROM user_account WHERE user_id = ?", userId);
            message = "User deleted successfully.";
            return true;
        } catch (SQLException e) {
            message = "Database error: " + e.getMessage();
            return false;
        }
    }

    public List<UserAccount> getAllUsers() {
        List<UserAccount> users = new ArrayList<>();
        String sql = "SELECT user_id, username, role, account_status FROM user_account ORDER BY user_id";
        try (Statement st = con().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                UserAccount u = new UserAccount();
                u.setUserId(rs.getInt("user_id"));
                u.setUsername(rs.getString("username"));
                u.setRole(rs.getString("role"));
                u.setAccountStatus(rs.getString("account_status"));
                users.add(u);          // the password hash is never loaded here
            }
        } catch (SQLException e) {
            throw new IllegalStateException("getAllUsers failed", e);
        }
        return users;
    }

    public boolean changeRole(int userId, String role) {
        if (!userExists(userId)) {
            message = "The selected user does not exist.";          // alternative flow 3.A
            return false;
        }
        if (isBlank(role) || !ROLES.contains(role)) {
            message = "Invalid role. Use: Admin, Project Manager or Team Member.";
            return false;
        }
        try (PreparedStatement ps = con().prepareStatement(
                "UPDATE user_account SET role = ? WHERE user_id = ?")) {
            ps.setString(1, role);
            ps.setInt(2, userId);
            ps.executeUpdate();
            message = "Role changed successfully.";
            return true;
        } catch (SQLException e) {
            message = "Database error: " + e.getMessage();
            return false;
        }
    }

    /** @return the result message of the last operation (shown by the form). */
    public String getMessage() {
        return message;
    }

    // ---------- private helpers ----------

    private boolean userExists(int userId) {
        try (PreparedStatement ps = con().prepareStatement(
                "SELECT 1 FROM user_account WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("userExists failed", e);
        }
    }

    private String usernameOf(int userId) throws SQLException {
        try (PreparedStatement ps = con().prepareStatement(
                "SELECT username FROM user_account WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : "";
            }
        }
    }

    private void run(String sql, int id) throws SQLException {
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private static boolean isDuplicate(SQLException e) {
        return e.getSQLState() != null && e.getSQLState().startsWith("23");
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
