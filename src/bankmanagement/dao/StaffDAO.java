
package bankmanagement.dao;

import bankmanagement.config.DatabaseConnection;
import bankmanagement.model.Staff;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles database operations for staff records.
 */
public class StaffDAO {

    // 1. Add a new staff record using an existing user account.
    // The service layer supplies the connection when creating
    // both the user and staff records in one transaction.
    public boolean addStaff(Connection con, Staff staff)
            throws SQLException {

        if (con == null || !isValidStaff(staff)
                || staff.getUserId() == null) {
            return false;
        }

        String sql = "INSERT INTO staff "
                + "(user_id, employee_number, department, "
                + "job_title, employment_status, hired_at) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setLong(1, staff.getUserId());
            stmt.setString(2, staff.getEmployeeNumber());
            stmt.setString(3, staff.getDepartment());
            stmt.setString(4, staff.getJobTitle());
            stmt.setString(5, "ACTIVE");

            if (staff.getHiredAt() != null) {
                stmt.setDate(6, Date.valueOf(staff.getHiredAt()));
            } else {
                stmt.setNull(6, java.sql.Types.DATE);
            }

            return stmt.executeUpdate() == 1;
        }
    }

    // 2. Display all staff members.
    public List<Staff> getAllStaff() {

        List<Staff> staffList = new ArrayList<>();

        String sql = "SELECT staff_id, user_id, employee_number, "
                + "department, job_title, employment_status, hired_at "
                + "FROM staff ORDER BY staff_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                staffList.add(mapStaff(rs));
            }

        } catch (SQLException e) {
            System.err.println("Error retrieving staff: "
                    + e.getMessage());
        }

        return staffList;
    }

    // 3. Find staff using staff ID.
    public Staff getStaffById(Long staffId) {

        if (staffId == null) {
            return null;
        }

        String sql = "SELECT staff_id, user_id, employee_number, "
                + "department, job_title, employment_status, hired_at "
                + "FROM staff WHERE staff_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setLong(1, staffId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return mapStaff(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error finding staff: "
                    + e.getMessage());
        }

        return null;
    }

    // 4. Search staff by employee number, department or job title.
    public List<Staff> searchStaff(String keyword) {

        List<Staff> staffList = new ArrayList<>();

        if (isBlank(keyword)) {
            return staffList;
        }

        String sql = "SELECT staff_id, user_id, employee_number, "
                + "department, job_title, employment_status, hired_at "
                + "FROM staff "
                + "WHERE employee_number LIKE ? "
                + "OR department LIKE ? "
                + "OR job_title LIKE ? "
                + "ORDER BY staff_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            String searchValue = "%" + keyword.trim() + "%";

            stmt.setString(1, searchValue);
            stmt.setString(2, searchValue);
            stmt.setString(3, searchValue);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    staffList.add(mapStaff(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error searching staff: "
                    + e.getMessage());
        }

        return staffList;
    }

    // 5. Update permitted staff details.
    public boolean updateStaff(Staff staff) {

        if (staff == null || staff.getStaffId() == null
                || !isValidStaff(staff)) {
            return false;
        }

        String sql = "UPDATE staff SET employee_number = ?, "
                + "department = ?, job_title = ?, hired_at = ? "
                + "WHERE staff_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, staff.getEmployeeNumber());
            stmt.setString(2, staff.getDepartment());
            stmt.setString(3, staff.getJobTitle());

            if (staff.getHiredAt() != null) {
                stmt.setDate(4, Date.valueOf(staff.getHiredAt()));
            } else {
                stmt.setNull(4, java.sql.Types.DATE);
            }

            stmt.setLong(5, staff.getStaffId());

            return stmt.executeUpdate() == 1;

        } catch (SQLException e) {
            System.err.println("Error updating staff: "
                    + e.getMessage());
            return false;
        }
    }

    // 6. Deactivate staff and disable the related login account.
    // Both changes are committed together.
    public boolean deactivateStaff(Long staffId) {

        if (staffId == null) {
            return false;
        }

        String findUserSql =
                "SELECT user_id FROM staff WHERE staff_id = ?";

        String updateStaffSql =
                "UPDATE staff SET employment_status = 'INACTIVE' "
                + "WHERE staff_id = ?";

        String updateUserSql =
                "UPDATE users SET status = 'DISABLED' "
                + "WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                Long userId;

                try (PreparedStatement stmt =
                             con.prepareStatement(findUserSql)) {

                    stmt.setLong(1, staffId);

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        userId = rs.getLong("user_id");
                    }
                }

                try (PreparedStatement stmt =
                             con.prepareStatement(updateStaffSql)) {

                    stmt.setLong(1, staffId);

                    if (stmt.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                try (PreparedStatement stmt =
                             con.prepareStatement(updateUserSql)) {

                    stmt.setLong(1, userId);

                    if (stmt.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                con.commit();
                return true;

            } catch (SQLException e) {

                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.err.println("Error deactivating staff: "
                    + e.getMessage());
            return false;
        }
    }

    // Converts a database record into a Staff object.
    private Staff mapStaff(ResultSet rs) throws SQLException {

        Staff staff = new Staff();

        staff.setStaffId(rs.getLong("staff_id"));
        staff.setUserId(rs.getLong("user_id"));
        staff.setEmployeeNumber(rs.getString("employee_number"));
        staff.setDepartment(rs.getString("department"));
        staff.setJobTitle(rs.getString("job_title"));
        staff.setEmploymentStatus(
                rs.getString("employment_status"));

        Date hiredDate = rs.getDate("hired_at");

        if (hiredDate != null) {
            staff.setHiredAt(hiredDate.toLocalDate());
        }

        return staff;
    }

    // Checks required staff information.
    private boolean isValidStaff(Staff staff) {

        return staff != null
                && !isBlank(staff.getEmployeeNumber())
                && !isBlank(staff.getDepartment())
                && !isBlank(staff.getJobTitle());
    }

    private boolean isBlank(String value) {

        return value == null || value.trim().isEmpty();
    }
}

