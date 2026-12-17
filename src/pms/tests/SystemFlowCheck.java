package pms.tests;

import pms.Main;
import pms.database.Project;
import pms.database.UserAccount;
import pms.userinterface.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Runs one scenario through ALL layers (UserInterface -> AppLogic -> DataBase)
 * to prove that the classes are linked correctly.
 */
public class SystemFlowCheck {

    public static void main(String[] args) {
        String tag = String.valueOf(System.currentTimeMillis() % 100000);
        Main.seedAdmin();

        step("1. Login (UC-1)");
        LoginScreen login = new LoginScreen();
        login.enterLoginData("admin", "wrong");
        login.submitLogin();
        login.enterLoginData("", "");
        login.submitLogin();
        login.enterLoginData("admin", "admin123");
        System.out.println("   login result: " + login.submitLogin());

        step("2. Manage Users (UC-6)");
        AdminForm admin = new AdminForm();
        admin.addUser(new UserAccount("pm" + tag, "pass123", "Project Manager"));
        admin.addUser(new UserAccount("sara" + tag, "pass123", "Team Member"));
        admin.addUser(new UserAccount("", "", "Team Member"));                // 5.A missing data
        admin.addUser(new UserAccount("pm" + tag, "x", "Team Member"));       // duplicate
        List<UserAccount> users = admin.showUsers();
        int memberId = users.get(users.size() - 1).getUserId();
        UserAccount ghost = new UserAccount("ghost", "", "Admin");
        ghost.setUserId(9999);
        admin.editUser(ghost);                                                 // 3.A not found
        admin.changeUserRole(memberId, "Team Member");

        step("3. Manage Projects (UC-3)");
        ProjectForm pf = new ProjectForm();
        pf.addProject("Website " + tag, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 1), 5000);
        pf.addProject("Bad dates", LocalDate.of(2026, 5, 1), LocalDate.of(2026, 3, 1), 100); // 6.A
        pf.addProject("Website " + tag, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 1), 5000); // 6.B
        List<Project> projects = pf.showProjects();
        int projectId = projects.get(projects.size() - 1).getProjectId();

        step("4. Account lock after 3 failed logins (UC-1, 4.B)");
        for (int i = 0; i < 4; i++) {
            LoginScreen l = new LoginScreen();
            l.enterLoginData("sara" + tag, "bad");
            l.submitLogin();
        }

        step("5. Delete user (UC-6)");
        admin.deleteUser(memberId);
        admin.deleteUser(memberId);                                               // already gone
    }

    private static void step(String title) {
        System.out.println("\n=== " + title + " ===");
    }
}
