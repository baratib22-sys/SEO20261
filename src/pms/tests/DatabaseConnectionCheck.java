package pms.tests;

import pms.database.DatabaseConnection;
import java.sql.ResultSet;
import java.sql.Statement;

/** Quick manual check of the Singleton and the database connection. */
public class DatabaseConnectionCheck {
    public static void main(String[] args) throws Exception {
        DatabaseConnection a = DatabaseConnection.getInstance();
        DatabaseConnection b = DatabaseConnection.getInstance();
        System.out.println("Same object (Singleton)? " + (a == b));
        System.out.println("Connection open? " + !a.getConnection().isClosed());

        try (Statement st = a.getConnection().createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES "
               + "WHERE TABLE_SCHEMA = 'PUBLIC'")) {
            rs.next();
            System.out.println("Tables created: " + rs.getInt(1));
        }
        a.closeConnection();
    }
}
