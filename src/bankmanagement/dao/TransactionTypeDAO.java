package bankmanagement.dao;

import bankmanagement.config.DatabaseConnection;
import bankmanagement.model.TransactionType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Read-only database access for the transaction_types reference table. */
public class TransactionTypeDAO {

    private static final Logger LOGGER = Logger.getLogger(TransactionTypeDAO.class.getName());

    private static final String SELECT_COLUMNS =
            "SELECT transaction_type_id, type_code, type_name, description "
                    + "FROM transaction_types ";

    /** Returns the transaction type, or null if not found or on SQL error. */
    public TransactionType findById(Long transactionTypeId) {
        if (transactionTypeId == null || transactionTypeId <= 0) {
            return null;
        }
        String sql = SELECT_COLUMNS + "WHERE transaction_type_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, transactionTypeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapTransactionType(rs) : null;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not find transaction type by ID", e);
            return null;
        }
    }

    /** Returns the transaction type, or null if blank, not found or on SQL error. */
    public TransactionType findByCode(String typeCode) {
        if (typeCode == null || typeCode.trim().isEmpty()) {
            return null;
        }
        String sql = SELECT_COLUMNS + "WHERE type_code = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, typeCode.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapTransactionType(rs) : null;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not find transaction type by code", e);
            return null;
        }
    }

    /** Returns all transaction types ordered by name. Empty if none or on SQL error. */
    public List<TransactionType> findAll() {
        List<TransactionType> types = new ArrayList<>();
        String sql = SELECT_COLUMNS + "ORDER BY type_name";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                types.add(mapTransactionType(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not list transaction types", e);
            return new ArrayList<>();
        }
        return types;
    }

    private TransactionType mapTransactionType(ResultSet rs) throws SQLException {
        TransactionType type = new TransactionType();
        type.setTransactionTypeId(rs.getLong("transaction_type_id"));
        type.setTypeCode(rs.getString("type_code"));
        type.setTypeName(rs.getString("type_name"));
        type.setDescription(rs.getString("description")); // null stays null
        return type;
    }
}