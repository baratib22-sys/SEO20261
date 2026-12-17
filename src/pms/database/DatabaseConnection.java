package pms.database;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Singleton class that gives the whole system ONE access point
 * to the database (Design Pattern: Singleton, Chapter 7).
 */
public class DatabaseConnection {

    /** Holds the only instance of this class. */
    private static DatabaseConnection instance = null;

    /** The real connection to the database. */
    private Connection connection;

    /** Private constructor: no code outside this class can call "new". */
    private DatabaseConnection() {
        try {
            Properties p = new Properties();
            try (InputStream in = DatabaseConnection.class
                    .getResourceAsStream("/db.properties")) {
                p.load(in);
            }
            connection = DriverManager.getConnection(
                    p.getProperty("db.url"),
                    p.getProperty("db.user"),
                    p.getProperty("db.password"));
            createTables();
        } catch (Exception e) {
            throw new IllegalStateException("Cannot connect to the database", e);
        }
    }

    /**
     * Creates the object only the first time it is requested.
     * synchronized: safe when several users access the system together.
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /** @return the shared connection used by the entity classes. */
    public Connection getConnection() {
        return connection;
    }

    /** Closes the connection when the system stops. */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error while closing connection: " + e.getMessage());
        }
    }

    /** Runs schema.sql so the tables exist on first start. */
    private void createTables() throws Exception {
        try (InputStream in = DatabaseConnection.class
                .getResourceAsStream("/schema.sql")) {
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            try (Statement st = connection.createStatement()) {
                for (String command : sql.split(";")) {
                    if (!command.isBlank()) {
                        st.execute(command);
                    }
                }
                // make sure old databases have the newer columns
                st.execute("ALTER TABLE user_account ADD COLUMN IF NOT EXISTS locked_until TIMESTAMP");
                st.execute("ALTER TABLE project ADD COLUMN IF NOT EXISTS description VARCHAR(500)");
            }
        }
    }
}
