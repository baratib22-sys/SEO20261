package pms.database;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;

/**
 * Entity class: stores the data of a system user and checks the
 * login credentials. Passwords are stored hashed (SHA-256 + salt).
 */
public class UserAccount {

    private int userId;
    private String username;
    private String password;
    private String role;
    private String accountStatus = "ACTIVE";

    public UserAccount() { }

    public UserAccount(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    private static Connection con() {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Looks the user up and loads its data (id, role, status) into this
     * object. Returns true only if the password is correct AND the
     * account is active.
     */
    public boolean checkLogin(String username, String password) {
        String sql = "SELECT user_id, username, password, role, account_status, locked_until "
                   + "FROM user_account WHERE username = ?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;               // username does not exist
                }
                this.userId = rs.getInt("user_id");
                this.username = rs.getString("username");
                this.password = rs.getString("password");   // stored hash
                this.role = rs.getString("role");
                this.accountStatus = rs.getString("account_status");
                java.sql.Timestamp until = rs.getTimestamp("locked_until");
                if (!isActive() && until != null && until.getTime() < System.currentTimeMillis()) {
                    unlockAccount();                                  // the temporary lock has ended
                }
                return isActive() && verifyPassword(password, this.password);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("checkLogin failed: " + e.getMessage(), e);
        }
    }

    /** @return the role of the user (Admin, Project Manager, Team Member). */
    public String getRole() {
        return role;
    }

    /** Saves a new (hashed) password for this user. */
    public boolean changePassword(String newPassword) {
        if (userId <= 0 || newPassword == null || newPassword.isBlank()) {
            return false;
        }
        String sql = "UPDATE user_account SET password = ? WHERE user_id = ?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            String hashed = hashPassword(newPassword);
            ps.setString(1, hashed);
            ps.setInt(2, userId);
            boolean ok = ps.executeUpdate() == 1;
            if (ok) {
                this.password = hashed;
            }
            return ok;
        } catch (SQLException e) {
            throw new IllegalStateException("changePassword failed", e);
        }
    }

    /** Locks the account for LOCK_MINUTES minutes (used after 3 failed login attempts). */
    public static final int LOCK_MINUTES = 5;

    public void lockAccount() {
        String sql = "UPDATE user_account SET account_status = 'LOCKED', locked_until = ? WHERE user_id = ?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setTimestamp(1, new java.sql.Timestamp(System.currentTimeMillis() + LOCK_MINUTES * 60_000L));
            ps.setInt(2, userId);
            ps.executeUpdate();
            this.accountStatus = "LOCKED";
        } catch (SQLException e) {
            throw new IllegalStateException("lockAccount failed", e);
        }
    }

    private void unlockAccount() {
        try (PreparedStatement ps = con().prepareStatement(
                "UPDATE user_account SET account_status = 'ACTIVE', locked_until = NULL WHERE user_id = ?")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
            this.accountStatus = "ACTIVE";
        } catch (SQLException e) {
            throw new IllegalStateException("unlockAccount failed", e);
        }
    }

    public boolean isActive() {
        return "ACTIVE".equals(accountStatus);
    }

    // ---------- password helpers ----------

    /** Returns "salt:hash" (both Base64) for the given plain password. */
    public static String hashPassword(String plain) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt) + ":"
             + Base64.getEncoder().encodeToString(sha256(salt, plain));
    }

    private static boolean verifyPassword(String plain, String stored) {
        if (plain == null || stored == null || !stored.contains(":")) {
            return false;
        }
        String[] parts = stored.split(":");
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expected = Base64.getDecoder().decode(parts[1]);
        return MessageDigest.isEqual(expected, sha256(salt, plain));
    }

    private static byte[] sha256(byte[] salt, String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            return md.digest(plain.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    // ---------- getters and setters ----------
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }
    public String getAccountStatus() { return accountStatus; }
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }
}
