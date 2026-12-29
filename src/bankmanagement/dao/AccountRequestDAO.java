package bankmanagement.dao;

import bankmanagement.config.DatabaseConnection;
import bankmanagement.model.AccountRequest;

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

/** Database access for the account_requests table. */
public class AccountRequestDAO {

    private static final Logger LOGGER = Logger.getLogger(AccountRequestDAO.class.getName());

    /** Largest value that fits in DECIMAL(15,2). */
    private static final BigDecimal MAX_MONEY = new BigDecimal("9999999999999.99");

    private static final String SELECT_COLUMNS =
            "SELECT request_id, customer_id, account_type_id, initial_deposit, status, "
                    + "requested_at, reviewed_by_user_id, reviewed_at, rejection_reason "
                    + "FROM account_requests ";

    /**
     * Inserts a new request. MySQL sets the status (PENDING) and request time.
     * On success the generated ID and status are set on the object; call
     * findById if you also need requestedAt.
     *
     * @return false if the data is invalid or the insert fails, for example
     *         when the customer already has a pending request of this type
     */
    public boolean createRequest(AccountRequest request) {
        if (!isValidNewRequest(request)) {
            return false;
        }
        String sql = "INSERT INTO account_requests "
                + "(customer_id, account_type_id, initial_deposit) VALUES (?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, request.getCustomerId());
            ps.setLong(2, request.getAccountTypeId());
            ps.setBigDecimal(3, request.getInitialDeposit());

            if (ps.executeUpdate() != 1) {
                return false;
            }
            request.setStatus("PENDING");

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    request.setRequestId(keys.getLong(1));
                }
            }
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not create account request", e);
            return false;
        }
    }

    /** Returns the request, or null if not found or on SQL error. */
    public AccountRequest findById(Long requestId) {
        if (requestId == null) {
            return null;
        }
        String sql = SELECT_COLUMNS + "WHERE request_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRequest(rs) : null;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not find account request", e);
            return null;
        }
    }

    /** Returns a customer's requests, newest first. Empty if none or on SQL error. */
    public List<AccountRequest> findByCustomerId(Long customerId) {
        List<AccountRequest> requests = new ArrayList<>();
        if (customerId == null) {
            return requests;
        }
        String sql = SELECT_COLUMNS
                + "WHERE customer_id = ? ORDER BY requested_at DESC, request_id DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapRequest(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not list customer requests", e);
            return new ArrayList<>();
        }
        return requests;
    }

    /** Returns pending requests, oldest first. Empty if none or on SQL error. */
    public List<AccountRequest> findPendingRequests() {
        List<AccountRequest> requests = new ArrayList<>();
        String sql = SELECT_COLUMNS
                + "WHERE status = ? ORDER BY requested_at ASC, request_id ASC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "PENDING");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapRequest(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not list pending requests", e);
            return new ArrayList<>();
        }
        return requests;
    }

    /**
     * Changes a PENDING request to APPROVED, REJECTED or CANCELLED, using its
     * own connection.
     *
     * @return true only if exactly one row was updated
     */
    public boolean updateRequestStatus(Long requestId, String status,
                                       Long reviewedByUserId, String rejectionReason) {
        try (Connection con = DatabaseConnection.getConnection()) {
            return updateRequestStatus(con, requestId, status, reviewedByUserId, rejectionReason);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not update request status", e);
            return false;
        }
    }

    /**
     * Same status change on the caller's connection. This method never commits,
     * rolls back or closes it.
     *
     * @return false if the input is invalid or the request is not PENDING
     * @throws SQLException so that the service can roll back
     */
    public boolean updateRequestStatus(Connection con, Long requestId, String status,
                                       Long reviewedByUserId, String rejectionReason)
            throws SQLException {
        if (con == null || !isValidStatusChange(requestId, status, reviewedByUserId, rejectionReason)) {
            return false;
        }
        boolean cancelled = "CANCELLED".equals(status);
        boolean rejected = "REJECTED".equals(status);

        // "AND status = 'PENDING'" stops a request from being reviewed twice.
        String sql = "UPDATE account_requests SET status = ?, reviewed_by_user_id = ?, "
                + "reviewed_at = " + (cancelled ? "NULL" : "CURRENT_TIMESTAMP") + ", "
                + "rejection_reason = ? WHERE request_id = ? AND status = 'PENDING'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            setNullableLong(ps, 2, cancelled ? null : reviewedByUserId);
            ps.setString(3, rejected ? rejectionReason.trim() : null);
            ps.setLong(4, requestId);
            return ps.executeUpdate() == 1;
        }
    }

    private boolean isValidNewRequest(AccountRequest request) {
        if (request == null
                || request.getCustomerId() == null || request.getCustomerId() <= 0
                || request.getAccountTypeId() == null || request.getAccountTypeId() <= 0) {
            return false;
        }
        BigDecimal deposit = request.getInitialDeposit();
        return deposit != null
                && deposit.signum() >= 0
                && deposit.compareTo(MAX_MONEY) <= 0
                && deposit.stripTrailingZeros().scale() <= 2;
    }

    private boolean isValidStatusChange(Long requestId, String status,
                                        Long reviewedByUserId, String rejectionReason) {
        if (requestId == null || requestId <= 0) {
            return false;
        }
        if ("CANCELLED".equals(status)) {
            return true;
        }
        boolean hasReviewer = reviewedByUserId != null && reviewedByUserId > 0;
        if ("APPROVED".equals(status)) {
            return hasReviewer;
        }
        if ("REJECTED".equals(status)) {
            return hasReviewer
                    && rejectionReason != null
                    && !rejectionReason.trim().isEmpty()
                    && rejectionReason.trim().length() <= 255;
        }
        return false;
    }

    private void setNullableLong(PreparedStatement ps, int index, Long value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.BIGINT);
        } else {
            ps.setLong(index, value);
        }
    }

    private AccountRequest mapRequest(ResultSet rs) throws SQLException {
        AccountRequest request = new AccountRequest();
        request.setRequestId(rs.getLong("request_id"));
        request.setCustomerId(rs.getLong("customer_id"));
        request.setAccountTypeId(rs.getLong("account_type_id"));
        request.setInitialDeposit(rs.getBigDecimal("initial_deposit"));
        request.setStatus(rs.getString("status"));

        Timestamp requestedAt = rs.getTimestamp("requested_at");
        request.setRequestedAt(requestedAt == null ? null : requestedAt.toLocalDateTime());

        long reviewerId = rs.getLong("reviewed_by_user_id");
        request.setReviewedByUserId(rs.wasNull() ? null : reviewerId);

        Timestamp reviewedAt = rs.getTimestamp("reviewed_at");
        request.setReviewedAt(reviewedAt == null ? null : reviewedAt.toLocalDateTime());

        request.setRejectionReason(rs.getString("rejection_reason"));
        return request;
    }
}