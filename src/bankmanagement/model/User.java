package bankmanagement.model;

import java.time.LocalDateTime;

/** Represents one row of the users table. */
public class User {

    private Long userId;
    private String username;
    private String passwordHash;
    private UserRole role;          // CUSTOMER, ADMIN or STAFF
    private String status;        // ACTIVE, LOCKED or DISABLED
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLoginAt;   // null until the first login

    public User() {
    }

    // For a new user: the database creates the ID and timestamps
    public User(String username, String passwordHash, UserRole role, String status) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.status = status;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public UserRole  getRole() {
        return role;
    }

    public void setRole(UserRole  role) {
        this.role = role;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(LocalDateTime lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }

    // The password hash is deliberately left out
    @Override
    public String toString() {
        return "User{userId=" + userId
                + ", username='" + username + "'"
                + ", role='" + role + "'"
                + ", status='" + status + "'"
                + ", createdAt=" + createdAt
                + ", updatedAt=" + updatedAt
                + ", lastLoginAt=" + lastLoginAt
                + "}";
    }
}