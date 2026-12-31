package bankmanagement.service;

import bankmanagement.config.DatabaseConnection;
import bankmanagement.dao.AuditLogDAO;
import bankmanagement.dao.StaffDAO;
import bankmanagement.model.Staff;
import bankmanagement.model.User;
import bankmanagement.model.UserRole;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/** Staff management. Only active ADMIN users can use it. */
public class AdminStaffService {

    private final StaffDAO staffDAO = new StaffDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    private void requireAdmin(User currentUser) {
        if (currentUser == null
                || currentUser.getRole() != UserRole.ADMIN
                || !"ACTIVE".equals(currentUser.getStatus())) {
            throw new SecurityException(
                    "Access denied: Active administrator required.");
        }
    }

    public List<Staff> listStaff(User currentUser) {
        requireAdmin(currentUser);
        return staffDAO.getAllStaff();
    }

    public Staff getStaffDetails(User currentUser, Long staffId) {
        requireAdmin(currentUser);
        requireId(staffId);
        return staffDAO.getStaffById(staffId);
    }

    public List<Staff> searchStaff(User currentUser, String keyword) {
        requireAdmin(currentUser);
        if (isBlank(keyword)) {
            throw new IllegalArgumentException(
                    "Search keyword cannot be empty.");
        }
        return staffDAO.searchStaff(keyword.trim());
    }

    // Creates the login user, staff row and audit record together.
    public void createStaff(User currentUser, Staff staff,
                            String username, String password) {
        requireAdmin(currentUser);
        validate(staff);
        String name = clean(username, "Username", 50);
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must be at least 8 characters.");
        }
        String hash = hashPassword(password);

        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            boolean committed = false;
            try {
                staff.setUserId(insertStaffUser(con, name, hash));
                if (!staffDAO.addStaff(con, staff)) {
                    throw new SQLException("Staff record was not saved.");
                }
                auditLogDAO.log(con, currentUser.getUserId(),
                        "STAFF_CREATED", "USER", staff.getUserId());
                con.commit();
                committed = true;
            } finally {
                if (!committed) {
                    con.rollback();
                }
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException(
                        "Username or employee number already exists.");
            }
            throw new IllegalStateException(
                    "Could not add staff: " + e.getMessage(), e);
        }
    }

    public boolean updateStaff(User currentUser, Staff staff) {
        requireAdmin(currentUser);
        validate(staff);
        requireId(staff.getStaffId());
        boolean updated = staffDAO.updateStaff(staff);
        if (updated) {
            audit(currentUser, "STAFF_UPDATED", staff.getStaffId());
        }
        return updated;
    }

    public boolean deactivateStaff(User currentUser, Long staffId) {
        requireAdmin(currentUser);
        requireId(staffId);

        Staff existing = staffDAO.getStaffById(staffId);
        if (existing == null) {
            throw new IllegalArgumentException("Staff record was not found.");
        }
        if (String.valueOf(existing.getUserId())
                .equals(String.valueOf(currentUser.getUserId()))) {
            throw new IllegalStateException(
                    "You cannot deactivate your own account.");
        }
        if ("INACTIVE".equals(existing.getEmploymentStatus())) {
            throw new IllegalStateException(
                    "This staff member is already inactive.");
        }

        boolean done = staffDAO.deactivateStaff(staffId);
        if (done) {
            audit(currentUser, "STAFF_DEACTIVATED", staffId);
        }
        return done;
    }

    // TODO: replace with the authentication member's hashing method.
    private String hashPassword(String password) {
        throw new IllegalStateException(
                "Password hashing is not connected yet.");
    }

    private long insertStaffUser(Connection con, String username,
                                 String hash) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, role, status) "
                + "VALUES (?, ?, 'STAFF', 'ACTIVE')";
        try (PreparedStatement stmt = con.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, username);
            stmt.setString(2, hash);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("No user ID was returned.");
                }
                return keys.getLong(1);
            }
        }
    }

    // The change is already saved, so a logging failure is only reported.
    private void audit(User actor, String action, Long staffId) {
        try (Connection con = DatabaseConnection.getConnection()) {
            auditLogDAO.log(con, actor.getUserId(), action, "STAFF", staffId);
        } catch (SQLException e) {
            System.err.println("Audit log failed: " + e.getMessage());
        }
    }

    private void validate(Staff staff) {
        if (staff == null) {
            throw new IllegalArgumentException("Staff details are required.");
        }
        staff.setEmployeeNumber(
                clean(staff.getEmployeeNumber(), "Employee number", 30));
        staff.setDepartment(clean(staff.getDepartment(), "Department", 80));
        staff.setJobTitle(clean(staff.getJobTitle(), "Job title", 80));
    }

    private String clean(String value, String field, int max) {
        if (isBlank(value) || value.trim().length() > max) {
            throw new IllegalArgumentException(
                    field + " is required (max " + max + " characters).");
        }
        return value.trim();
    }

    private void requireId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid staff ID.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}