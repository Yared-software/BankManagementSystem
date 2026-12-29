package bankmanagement.dao;

import bankmanagement.config.DatabaseConnection;
import bankmanagement.model.User;
import bankmanagement.model.UserRole;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

/** Database operations for the users table. */
public class UserDAO {

    // The password must already be hashed by the service layer
    public boolean registerUser(User user) {
        if (user == null || user.getRole() == null
                || isBlank(user.getUsername())
                || isBlank(user.getPasswordHash())
                || isBlank(user.getStatus())) {
            return false;
        }

        String sql = "INSERT INTO users (username, password_hash, role, status) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPasswordHash());
            stmt.setString(3, user.getRole().name());
            stmt.setString(4, user.getStatus());

            return stmt.executeUpdate() == 1;

        } catch (SQLException e) {
            System.err.println("Could not register user: " + e.getMessage());
            return false;
        }
    }

    // Returns null if the user is not found or a database error occurs
    public User findByUsername(String username) {
        if (isBlank(username)) {
            return null;
        }

        String sql = "SELECT user_id, username, password_hash, role, status, "
                + "created_at, updated_at, last_login_at "
                + "FROM users WHERE username = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Could not find user by username: " + e.getMessage());
        }
        return null;
    }

    // Returns null if the user is not found or a database error occurs
    public User findById(Long userId) {
        if (userId == null) {
            return null;
        }

        String sql = "SELECT user_id, username, password_hash, role, status, "
                + "created_at, updated_at, last_login_at "
                + "FROM users WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setLong(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Could not find user by ID: " + e.getMessage());
        }
        return null;
    }

    public boolean updateUserStatus(Long userId, String status) {
        if (userId == null || isBlank(status)) {
            return false;
        }

        String sql = "UPDATE users SET status = ? WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setLong(2, userId);

            return stmt.executeUpdate() == 1;

        } catch (SQLException e) {
            System.err.println("Could not update user status: " + e.getMessage());
            return false;
        }
    }

    // newPasswordHash must already be hashed by the service layer
    public boolean updatePasswordHash(Long userId, String newPasswordHash) {
        if (userId == null || isBlank(newPasswordHash)) {
            return false;
        }

        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, newPasswordHash);
            stmt.setLong(2, userId);

            return stmt.executeUpdate() == 1;

        } catch (SQLException e) {
            System.err.println("Could not update password: " + e.getMessage());
            return false;
        }
    }

    public boolean updateLastLogin(Long userId) {
        if (userId == null) {
            return false;
        }

        String sql = "UPDATE users SET last_login_at = CURRENT_TIMESTAMP "
                + "WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setLong(1, userId);

            return stmt.executeUpdate() == 1;

        } catch (SQLException e) {
            System.err.println("Could not update last login: " + e.getMessage());
            return false;
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    // Turns the current ResultSet row into a User object.
    // An invalid role throws IllegalArgumentException on purpose: it is a data error.
    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getLong("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(UserRole.valueOf(rs.getString("role")));
        user.setStatus(rs.getString("status"));
        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        user.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());

        // NULL until the user has logged in
        Timestamp lastLogin = rs.getTimestamp("last_login_at");
        if (lastLogin != null) {
            user.setLastLoginAt(lastLogin.toLocalDateTime());
        }
        return user;
    }
}