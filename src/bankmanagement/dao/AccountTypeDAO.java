package bankmanagement.dao;

import bankmanagement.config.DatabaseConnection;
import bankmanagement.model.AccountType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Read-only database access for the account_types reference table. */
public class AccountTypeDAO {

    private static final Logger LOGGER = Logger.getLogger(AccountTypeDAO.class.getName());

    private static final String SELECT_COLUMNS =
            "SELECT account_type_id, type_code, type_name, minimum_opening_deposit, "
                    + "minimum_balance, description, is_active, created_at "
                    + "FROM account_types ";

    /** Returns the account type, or null if not found or on SQL error. */
    public AccountType findById(Long accountTypeId) {
        if (accountTypeId == null) {
            return null;
        }
        String sql = SELECT_COLUMNS + "WHERE account_type_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountTypeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapAccountType(rs) : null;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not find account type by ID", e);
            return null;
        }
    }

    /**
     * Finds an account type by its unique code, ignoring surrounding whitespace.
     * Returns null if the code is blank, not found, or on SQL error.
     */
    public AccountType findByCode(String typeCode) {
        if (typeCode == null || typeCode.trim().isEmpty()) {
            return null;
        }
        String sql = SELECT_COLUMNS + "WHERE type_code = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, typeCode.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapAccountType(rs) : null;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not find account type by code", e);
            return null;
        }
    }

    /** Returns active account types ordered by name. Empty if none or on SQL error. */
    public List<AccountType> findAllActive() {
        return findList(SELECT_COLUMNS + "WHERE is_active = 1 ORDER BY type_name");
    }

    /** Returns all account types ordered by name. Empty if none or on SQL error. */
    public List<AccountType> findAll() {
        return findList(SELECT_COLUMNS + "ORDER BY type_name");
    }

    /** Runs a query that has no parameters and maps every row. */
    private List<AccountType> findList(String sql) {
        List<AccountType> accountTypes = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                accountTypes.add(mapAccountType(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not list account types", e);
            return new ArrayList<>();
        }
        return accountTypes;
    }

    private AccountType mapAccountType(ResultSet rs) throws SQLException {
        AccountType accountType = new AccountType();
        accountType.setAccountTypeId(rs.getLong("account_type_id"));
        accountType.setTypeCode(rs.getString("type_code"));
        accountType.setTypeName(rs.getString("type_name"));
        accountType.setMinimumOpeningDeposit(rs.getBigDecimal("minimum_opening_deposit"));
        accountType.setMinimumBalance(rs.getBigDecimal("minimum_balance"));
        accountType.setDescription(rs.getString("description"));
        accountType.setActive(rs.getBoolean("is_active"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        accountType.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        return accountType;
    }
}