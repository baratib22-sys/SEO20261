package pms;

import pms.applogic.UserManager;
import pms.database.UserAccount;
import pms.userinterface.LoginScreen;

import java.awt.GraphicsEnvironment;

/** Entry point of the Project Management System. */
public class Main {

    /** Creates the first Admin account if the system has no users yet. */
    public static void seedAdmin() {
        UserManager um = new UserManager();
        if (um.getAllUsers().isEmpty()) {
            um.createUser(new UserAccount("admin", "admin123", "Admin"));
            System.out.println("First run: Admin account created (admin / admin123).");
        }
    }

    public static void main(String[] args) {
        seedAdmin();
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("No screen found: run pms.tests.SystemFlowCheck instead.");
            return;
        }
        new LoginScreen().display();
    }
}
