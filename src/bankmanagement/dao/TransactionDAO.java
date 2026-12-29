package bankmanagement.dao;

import bankmanagement.config.DatabaseConnection;
import bankmanagement.model.Transaction;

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
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Database access for the transactions table.
 * Transaction history is immutable, so there is no update or delete.
 */
public class TransactionDAO {

    private static final Logger LOGGER = Logger.getLogger(TransactionDAO.class.getName());

    /** Largest value that fits in DECIMAL(15,2). */
    private static final BigDecimal MAX_MONEY = new BigDecimal("9999999999999.99");

    private static final String SELECT_COLUMNS =
            "SELECT transaction_id, account_id, transaction_type_id, amount, "
                    + "balance_before, balance_after, transaction_reference, transfer_reference, "
                    + "related_account_id, description, performed_by_user_id, created_at "
                    + "FROM transactions ";

    /**
     * Inserts a transaction on the caller's connection. The caller commits,
     * rolls back and closes. The generated ID is set on the object.
     *
     * @throws IllegalArgumentException if the data is invalid
     * @throws SQLException if the insert fails
     */
    public void createTransaction(Connection con, Transaction transaction) throws SQLException {
        validate(con, transaction);

        String sql = "INSERT INTO transactions (account_id, transaction_type_id, amount, "
                + "balance_before, balance_after, transaction_reference, transfer_reference, "
                + "related_account_id, description, performed_by_user_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, transaction.getAccountId());
            ps.setLong(2, transaction.getTransactionTypeId());
            ps.setBigDecimal(3, transaction.getAmount());
            ps.setBigDecimal(4, transaction.getBalanceBefore());
            ps.setBigDecimal(5, transaction.getBalanceAfter());
            ps.setString(6, transaction.getTransactionReference());
            ps.setString(7, transaction.getTransferReference());
            setNullableLong(ps, 8, transaction.getRelatedAccountId());
            ps.setString(9, transaction.getDescription());
            setNullableLong(ps, 10, transaction.getPerformedByUserId());

            if (ps.executeUpdate() != 1) {
                throw new SQLException("Transaction was not inserted.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("No transaction ID was generated.");
                }
                transaction.setTransactionId(keys.getLong(1));
            }
        }
    }

    /** Returns the transaction, or null if not found or on SQL error. */
    public Transaction findById(Long transactionId) {
        if (transactionId == null) {
            return null;
        }
        String sql = SELECT_COLUMNS + "WHERE transaction_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, transactionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapTransaction(rs) : null;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not find transaction by ID", e);
            return null;
        }
    }

    /** Returns the transaction, or null if not found or on SQL error. */
    public Transaction findByReference(String reference) {
        if (isBlank(reference)) {
            return null;
        }
        String sql = SELECT_COLUMNS + "WHERE transaction_reference = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, reference);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapTransaction(rs) : null;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not find transaction by reference", e);
            return null;
        }
    }

    /** Returns the account's transactions, newest first. Empty if none or on SQL error. */
    public List<Transaction> findByAccountId(Long accountId) {
        List<Transaction> transactions = new ArrayList<>();
        if (accountId == null) {
            return transactions;
        }
        String sql = SELECT_COLUMNS
                + "WHERE account_id = ? ORDER BY created_at DESC, transaction_id DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapTransaction(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not list account transactions", e);
            return new ArrayList<>();
        }
        return transactions;
    }

    /** Returns the records of a transfer, ordered by ID. Empty if none or on SQL error. */
    public List<Transaction> findByTransferReference(String transferReference) {
        List<Transaction> transactions = new ArrayList<>();
        if (isBlank(transferReference)) {
            return transactions;
        }
        String sql = SELECT_COLUMNS + "WHERE transfer_reference = ? ORDER BY transaction_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, transferReference);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapTransaction(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not find transfer records", e);
            return new ArrayList<>();
        }
        return transactions;
    }

    private void validate(Connection con, Transaction t) {
        require(con != null, "Connection is required.");
        require(t != null, "Transaction is required.");
        require(t.getAccountId() != null && t.getAccountId() > 0, "Valid account ID is required.");
        require(t.getTransactionTypeId() != null && t.getTransactionTypeId() > 0,
                "Valid transaction type ID is required.");

        BigDecimal amount = t.getAmount();
        BigDecimal before = t.getBalanceBefore();
        BigDecimal after = t.getBalanceAfter();
        require(isValidMoney(amount) && amount.signum() > 0,
                "Amount must be positive, with at most 2 decimal places.");
        require(isValidMoney(before), "Invalid balance before.");
        require(isValidMoney(after), "Invalid balance after.");
        require(after.subtract(before).abs().compareTo(amount) == 0,
                "Balance change does not match the amount.");

        require(!isBlank(t.getTransactionReference())
                        && t.getTransactionReference().length() <= 50,
                "Transaction reference is required (maximum 50 characters).");

        String transferRef = t.getTransferReference();
        Long relatedId = t.getRelatedAccountId();
        require((transferRef == null) == (relatedId == null),
                "Transfer reference and related account must be given together.");
        if (transferRef != null) {
            require(!isBlank(transferRef) && transferRef.length() <= 36,
                    "Transfer reference must be 1 to 36 characters.");
            require(relatedId > 0, "Invalid related account ID.");
            require(!relatedId.equals(t.getAccountId()),
                    "Related account must be a different account.");
        }

        require(t.getDescription() == null || t.getDescription().length() <= 255,
                "Description is too long (maximum 255 characters).");
        require(t.getPerformedByUserId() == null || t.getPerformedByUserId() > 0,
                "Invalid user ID.");
    }

    /** Non-null, non-negative and storable in DECIMAL(15,2) without rounding. */
    private boolean isValidMoney(BigDecimal value) {
        return value != null
                && value.signum() >= 0
                && value.compareTo(MAX_MONEY) <= 0
                && value.stripTrailingZeros().scale() <= 2;
    }

    private void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    private void setNullableLong(PreparedStatement ps, int index, Long value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.BIGINT);
        } else {
            ps.setLong(index, value);
        }
    }

    private Long getNullableLong(ResultSet rs, String column) throws SQLException {
        long value = rs.getLong(column);
        return rs.wasNull() ? null : value;
    }

    private Transaction mapTransaction(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setTransactionId(rs.getLong("transaction_id"));
        t.setAccountId(rs.getLong("account_id"));
        t.setTransactionTypeId(rs.getLong("transaction_type_id"));
        t.setAmount(rs.getBigDecimal("amount"));
        t.setBalanceBefore(rs.getBigDecimal("balance_before"));
        t.setBalanceAfter(rs.getBigDecimal("balance_after"));
        t.setTransactionReference(rs.getString("transaction_reference"));
        t.setTransferReference(rs.getString("transfer_reference"));
        t.setRelatedAccountId(getNullableLong(rs, "related_account_id"));
        t.setDescription(rs.getString("description"));
        t.setPerformedByUserId(getNullableLong(rs, "performed_by_user_id"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        t.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        return t;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}