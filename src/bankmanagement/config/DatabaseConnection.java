package bankmanagement.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/bank_management_system";

    // Change these two values to match your own local MySQL login
    private static final String USER = "root";
    private static final String PASSWORD = "you password";

    // The caller must close the returned connection
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}