
package bankmanagement.dao;
import bankmanagement.config.DatabaseConnection;
import bankmanagement.model.Account;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Database operations for the accounts table. */
public class AccountDAO {

    private static final String SELECT_ACCOUNT =
            "SELECT account_id, customer_id, account_type_id, request_id, "
                    + "account_number, balance, status, opened_at, frozen_at, closed_at, "
                    + "created_by_user_id FROM accounts ";

    // Creates a new bank account.
    // Uses the caller's connection.
    public boolean createAccount(Connection con, Account account) {
        if (con == null || account == null
                || account.getCustomerId() == null
                || account.getAccountTypeId() == null
                || account.getRequestId() == null
                || isBlank(account.getAccountNumber())
                || account.getBalance() == null
                || account.getBalance().compareTo(BigDecimal.ZERO) < 0
                || (!"ACTIVE".equals(account.getStatus())
                && !"FROZEN".equals(account.getStatus())
                && !"CLOSED".equals(account.getStatus()))
                || account.getOpenedAt() == null
                || account.getCreatedByUserId() == null) {
            return false;
        }

        String sql = "INSERT INTO accounts (customer_id, account_type_id, request_id, "
                + "account_number, balance, status, opened_at, frozen_at, closed_at, "
                + "created_by_user_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt =
                     con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, account.getCustomerId());
            stmt.setLong(2, account.getAccountTypeId());
            stmt.setLong(3, account.getRequestId());
            stmt.setString(4, account.getAccountNumber());
            stmt.setBigDecimal(5, account.getBalance());
            stmt.setString(6, account.getStatus());
            stmt.setTimestamp(7, Timestamp.valueOf(account.getOpenedAt()));

            if (account.getFrozenAt() != null) {
                stmt.setTimestamp(8, Timestamp.valueOf(account.getFrozenAt()));
            } else {
                stmt.setNull(8, Types.TIMESTAMP);
            }

            if (account.getClosedAt() != null) {
                stmt.setTimestamp(9, Timestamp.valueOf(account.getClosedAt()));
            } else {
                stmt.setNull(9, Types.TIMESTAMP);
            }

            stmt.setLong(10, account.getCreatedByUserId());

            if (stmt.executeUpdate() != 1) {
                return false;
            }

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    account.setAccountId(keys.getLong(1));
                    return true;
                }
            }

        } catch (SQLException e) {
            System.err.println("Could not create account: " + e.getMessage());
        }

        return false;
    }

    // Finds an account using its ID.
    public Account findById(Long accountId) {
        if (accountId == null) {
            return null;
        }

        String sql = SELECT_ACCOUNT + "WHERE account_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setLong(1, accountId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapAccount(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("Could not find account by ID: " + e.getMessage());
        }

        return null;
    }

    // Finds an account using its account number.
    public Account findByAccountNumber(String accountNumber) {
        if (isBlank(accountNumber)) {
            return null;
        }

        String sql = SELECT_ACCOUNT + "WHERE account_number = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, accountNumber);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapAccount(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("Could not find account by number: " + e.getMessage());
        }

        return null;
    }

    // Finds all accounts belonging to a particular customer.
    public List<Account> findByCustomerId(Long customerId) {
        List<Account> accounts = new ArrayList<>();

        if (customerId == null) {
            return accounts;
        }

        String sql = SELECT_ACCOUNT + "WHERE customer_id = ? ORDER BY account_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setLong(1, customerId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    accounts.add(mapAccount(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Could not find customer accounts: " + e.getMessage());
        }

        return accounts;
    }

    // Finds all bank accounts.
    public List<Account> findAll() {
        List<Account> accounts = new ArrayList<>();

        String sql = SELECT_ACCOUNT + "ORDER BY account_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                accounts.add(mapAccount(rs));
            }

        } catch (SQLException e) {
            System.err.println("Could not retrieve accounts: " + e.getMessage());
        }

        return accounts;
    }

    // Updates an account balance.
    public boolean updateBalance(Connection con, Long accountId, BigDecimal newBalance) {

        // Reject invalid input, including negative balances.
        if (con == null || accountId == null || newBalance == null
                || newBalance.compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }

        String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";

        try (PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setBigDecimal(1, newBalance);
            stmt.setLong(2, accountId);

            return stmt.executeUpdate() == 1;

        } catch (SQLException e) {
            System.err.println("Could not update balance: " + e.getMessage());
            return false;
        }
    }

    // Updates account status and corresponding timestamps.
    // A CLOSED account cannot be changed again.
    public boolean updateAccountStatus(Connection con, Long accountId, String status) {
        if (con == null || accountId == null) {
            return false;
        }

        if (!"ACTIVE".equals(status) && !"FROZEN".equals(status)
                && !"CLOSED".equals(status)) {
            return false;
        }

        String sql = "UPDATE accounts SET status = ?, "
                + "frozen_at = CASE ? WHEN 'FROZEN' THEN CURRENT_TIMESTAMP "
                + "WHEN 'ACTIVE' THEN NULL ELSE frozen_at END, "
                + "closed_at = CASE ? WHEN 'CLOSED' "
                + "THEN COALESCE(closed_at, CURRENT_TIMESTAMP) ELSE closed_at END "
                + "WHERE account_id = ? AND status <> 'CLOSED'";

        try (PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setString(2, status);
            stmt.setString(3, status);
            stmt.setLong(4, accountId);

            return stmt.executeUpdate() == 1;

        } catch (SQLException e) {
            System.err.println("Could not update account status: " + e.getMessage());
            return false;
        }
    }

    // Checks whether a string is null or empty.
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    // Handles nullable database IDs.
    private Long getNullableLong(ResultSet rs, String column) throws SQLException {
        long value = rs.getLong(column);
        return rs.wasNull() ? null : value;
    }

    // Converts a database row into an Account object.
    private Account mapAccount(ResultSet rs) throws SQLException {
        Account account = new Account();

        account.setAccountId(rs.getLong("account_id"));
        account.setCustomerId(rs.getLong("customer_id"));
        account.setAccountTypeId(rs.getLong("account_type_id"));
        account.setRequestId(getNullableLong(rs, "request_id"));
        account.setAccountNumber(rs.getString("account_number"));
        account.setBalance(rs.getBigDecimal("balance"));
        account.setStatus(rs.getString("status"));
        account.setCreatedByUserId(getNullableLong(rs, "created_by_user_id"));

        Timestamp openedAt = rs.getTimestamp("opened_at");
        if (openedAt != null) {
            account.setOpenedAt(openedAt.toLocalDateTime());
        }

        Timestamp frozenAt = rs.getTimestamp("frozen_at");
        if (frozenAt != null) {
            account.setFrozenAt(frozenAt.toLocalDateTime());
        }

        Timestamp closedAt = rs.getTimestamp("closed_at");
        if (closedAt != null) {
            account.setClosedAt(closedAt.toLocalDateTime());
        }

        return account;
    }
}
