package bankmanagement.utils;

import bankmanagement.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Run this to check your local database setup. */
public class TestConnection {

    public static void main(String[] args) {
        String sql = "SELECT type_name FROM account_types ORDER BY account_type_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.println("Connected to: " + con.getCatalog());
            while (rs.next()) {
                System.out.println("Account type: " + rs.getString("type_name"));
            }
        } catch (SQLException e) {
            System.err.println("Database test failed: " + e.getMessage());
        }
    }
}