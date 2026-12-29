package bankmanagement.dao;

import bankmanagement.config.DatabaseConnection;
import bankmanagement.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Database access for the customers table. */
public class CustomerDAO {

    private static final Logger LOGGER = Logger.getLogger(CustomerDAO.class.getName());

    private static final String SELECT_COLUMNS =
            "SELECT customer_id, user_id, full_name, phone, email, address, "
                    + "created_at, updated_at FROM customers ";

    /**
     * Inserts a customer and sets the generated ID on the object.
     * Profile fields may be null.
     *
     * @return false if the data is invalid or the insert fails (errors are logged)
     */
    public boolean createCustomer(Customer customer) {
        if (customer == null || !isValidId(customer.getUserId()) || !hasValidLengths(customer)) {
            LOGGER.warning("Customer not created: invalid data.");
            return false;
        }
        String sql = "INSERT INTO customers (user_id, full_name, phone, email, address) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, customer.getUserId());
            ps.setString(2, blankToNull(customer.getFullName()));
            ps.setString(3, blankToNull(customer.getPhone()));
            ps.setString(4, blankToNull(customer.getEmail()));
            ps.setString(5, blankToNull(customer.getAddress()));

            if (ps.executeUpdate() != 1) {
                return false;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    customer.setCustomerId(keys.getLong(1));
                }
            }
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not create customer", e);
            return false;
        }
    }

    /** Returns the user's customer row, or null if not found or on SQL error. */
    public Customer findByUserId(Long userId) {
        return findOne(SELECT_COLUMNS + "WHERE user_id = ?", userId);
    }

    /** Returns the customer, or null if not found or on SQL error. */
    public Customer findById(Long customerId) {
        return findOne(SELECT_COLUMNS + "WHERE customer_id = ?", customerId);
    }

    /**
     * Updates the four profile fields. Null or blank values are stored as NULL.
     *
     * @return true if the customer was found and updated
     */
    public boolean updateCustomer(Customer customer) {
        if (customer == null || !isValidId(customer.getCustomerId()) || !hasValidLengths(customer)) {
            LOGGER.warning("Customer not updated: invalid data.");
            return false;
        }
        String sql = "UPDATE customers SET full_name = ?, phone = ?, email = ?, address = ? "
                + "WHERE customer_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, blankToNull(customer.getFullName()));
            ps.setString(2, blankToNull(customer.getPhone()));
            ps.setString(3, blankToNull(customer.getEmail()));
            ps.setString(4, blankToNull(customer.getAddress()));
            ps.setLong(5, customer.getCustomerId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not update customer", e);
            return false;
        }
    }

    private Customer findOne(String sql, Long id) {
        if (!isValidId(id)) {
            return null;
        }
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapCustomer(rs) : null;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not find customer", e);
            return null;
        }
    }

    private Customer mapCustomer(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        customer.setCustomerId(rs.getLong("customer_id"));
        customer.setUserId(rs.getLong("user_id"));
        customer.setFullName(rs.getString("full_name"));
        customer.setPhone(rs.getString("phone"));
        customer.setEmail(rs.getString("email"));
        customer.setAddress(rs.getString("address"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        customer.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        customer.setUpdatedAt(updatedAt == null ? null : updatedAt.toLocalDateTime());
        return customer;
    }

    private boolean isValidId(Long id) {
        return id != null && id > 0;
    }

    private boolean hasValidLengths(Customer customer) {
        return fits(customer.getFullName(), 120)
                && fits(customer.getPhone(), 20)
                && fits(customer.getEmail(), 120)
                && fits(customer.getAddress(), 255);
    }

    private boolean fits(String value, int maxLength) {
        String normalized = blankToNull(value);
        return normalized == null || normalized.length() <= maxLength;
    }

    /** Trims a value and turns blank text into null (SQL NULL). */
    private String blankToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }
}