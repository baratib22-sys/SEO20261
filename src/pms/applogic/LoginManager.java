package pms.applogic;

import pms.database.UserAccount;
import pms.userinterface.MainPage;

import java.util.HashMap;
import java.util.Map;

/** Control class for the "Login" use case. */
public class LoginManager {

    private static final int MAX_ATTEMPTS = 3;
    /** Failed login attempts per username (kept in memory). */
    private static final Map<String, Integer> failedAttempts = new HashMap<>();

    private UserAccount user;
    private String message = "";

    /**
     * Checks the entered data. On success the main page that matches the
     * user's role is opened.
     */
    public boolean login(String username, String password) {
        if (isBlank(username) || isBlank(password)) {                // alternative flow 3.A
            message = "Please enter the username and the password.";
            return false;
        }
        user = verifyUser(username, password);
        if (user == null) {
            return false;
        }
        message = "Login successful.";
        openMainPage(user.getRole());
        return true;
    }

    /** @return the verified UserAccount, or null if the login data is wrong. */
    public UserAccount verifyUser(String username, String password) {
        UserAccount candidate = new UserAccount();
        if (candidate.checkLogin(username, password)) {
            failedAttempts.remove(username);
            return candidate;
        }
        registerFailure(candidate, username);
        return null;
    }

    /** Opens the main page that matches the user's role. */
    public void openMainPage(String role) {
        MainPage page = new MainPage(user.getUserId(), user.getUsername(), role);
        page.showDashboard();
    }

    public UserAccount getUser() {
        return user;
    }

    public String getMessage() {
        return message;
    }

    private void registerFailure(UserAccount candidate, String username) {
        if (candidate.getUserId() == 0) {                            // unknown username
            message = "Invalid username or password.";
        } else if (!candidate.isActive()) {                          // already locked
            message = "This account is temporarily locked. Try again in " + UserAccount.LOCK_MINUTES + " minutes.";
        } else {                                                     // wrong password
            int attempts = failedAttempts.merge(username, 1, Integer::sum);
            if (attempts >= MAX_ATTEMPTS) {                          // alternative flow 4.B
                candidate.lockAccount();
                failedAttempts.remove(username);
                message = "Account locked for " + UserAccount.LOCK_MINUTES + " minutes after " + MAX_ATTEMPTS + " failed attempts.";
            } else {                                                 // alternative flow 4.A
                message = "Invalid username or password.";
            }
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
