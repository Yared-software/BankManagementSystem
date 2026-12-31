
package bankmanagement.service;

import bankmanagement.config.DatabaseConnection;
import bankmanagement.dao.AccountDAO;
import bankmanagement.dao.AccountRequestDAO;
import bankmanagement.dao.AccountTypeDAO;
import bankmanagement.dao.TransactionDAO;
import bankmanagement.dao.TransactionTypeDAO;

import bankmanagement.model.Account;
import bankmanagement.model.AccountRequest;
import bankmanagement.model.AccountType;
import bankmanagement.model.Transaction;
import bankmanagement.model.TransactionType;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class AccountService {

    private final AccountDAO accountDAO = new AccountDAO();
    private final AccountRequestDAO accountRequestDAO = new AccountRequestDAO();
    private final AccountTypeDAO accountTypeDAO = new AccountTypeDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final TransactionTypeDAO transactionTypeDAO = new TransactionTypeDAO();

    // 1. List pending account requests
    public List<AccountRequest> listPendingRequests() {
        return accountRequestDAO.findPendingRequests();
    }

    // 2. Retrieve one account request
    public AccountRequest getRequestDetails(Long requestId) {

        if (requestId == null || requestId <= 0) {
            throw new IllegalArgumentException("Invalid request ID.");
        }

        return accountRequestDAO.findById(requestId);
    }

    // 3. Reject a pending account request
    public void rejectAccountRequest(
            Long requestId,
            Long reviewerUserId,
            String rejectionReason) {

        if (requestId == null || requestId <= 0) {
            throw new IllegalArgumentException("Invalid request ID.");
        }

        if (reviewerUserId == null || reviewerUserId <= 0) {
            throw new IllegalArgumentException("Invalid reviewer ID.");
        }

        if (rejectionReason == null || rejectionReason.trim().isEmpty()
                || rejectionReason.trim().length() > 255) {
            throw new IllegalArgumentException(
                    "Rejection reason must contain 1 to 255 characters.");
        }

        AccountRequest request = accountRequestDAO.findById(requestId);

        if (request == null) {
            throw new IllegalArgumentException("Account request not found.");
        }

        if (!"PENDING".equals(request.getStatus())) {
            throw new IllegalStateException(
                    "Only pending requests can be rejected.");
        }

        boolean updated = accountRequestDAO.updateRequestStatus(
                requestId,
                "REJECTED",
                reviewerUserId,
                rejectionReason.trim()
        );

        if (!updated) {
            throw new IllegalStateException(
                    "Request rejection failed. It may no longer be pending.");
        }
    }

    // 4. Approve request and create bank account
    public Account approveAccountRequest(Long requestId, Long reviewerUserId) {

        if (requestId == null || requestId <= 0) {
            throw new IllegalArgumentException("Invalid request ID.");
        }

        if (reviewerUserId == null || reviewerUserId <= 0) {
            throw new IllegalArgumentException("Invalid reviewer ID.");
        }

        AccountRequest request = accountRequestDAO.findById(requestId);

        if (request == null) {
            throw new IllegalArgumentException("Account request not found.");
        }

        if (!"PENDING".equals(request.getStatus())) {
            throw new IllegalStateException(
                    "Only pending requests can be approved.");
        }

        AccountType accountType =
                accountTypeDAO.findById(request.getAccountTypeId());

        if (accountType == null || !accountType.isActive()) {
            throw new IllegalStateException("Account type is unavailable.");
        }

        BigDecimal deposit = request.getInitialDeposit();

        if (deposit == null ||
                deposit.compareTo(accountType.getMinimumOpeningDeposit()) < 0) {
            throw new IllegalArgumentException(
                    "Opening deposit is below the minimum.");
        }

        TransactionType depositType = null;

        if (deposit.compareTo(BigDecimal.ZERO) > 0) {

            depositType = transactionTypeDAO.findByCode("DEPOSIT");

            if (depositType == null) {
                throw new IllegalStateException(
                        "DEPOSIT transaction type not found.");
            }
        }

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                String accountNumber = "10" +
                        UUID.randomUUID().toString()
                                .replace("-", "")
                                .substring(0, 18)
                                .toUpperCase();

                Account account = new Account(
                        request.getCustomerId(),
                        request.getAccountTypeId(),
                        request.getRequestId(),
                        accountNumber,
                        deposit,
                        "ACTIVE",
                        LocalDateTime.now(),
                        reviewerUserId
                );

                if (!accountDAO.createAccount(con, account)) {
                    throw new SQLException("Failed to create bank account.");
                }

                // Only continue if the request was actually approved.
                boolean requestUpdated =
                        accountRequestDAO.updateRequestStatus(
                                con,
                                requestId,
                                "APPROVED",
                                reviewerUserId,
                                null
                        );

                if (!requestUpdated) {
                    throw new SQLException(
                            "Request approval failed. The request may no longer be pending.");
                }

                // Record opening deposit when greater than zero.
                if (deposit.compareTo(BigDecimal.ZERO) > 0) {

                    Transaction transaction = new Transaction(
                            account.getAccountId(),
                            depositType.getTransactionTypeId(),
                            deposit,
                            BigDecimal.ZERO,
                            deposit,
                            "DEP-" + UUID.randomUUID(),
                            null,
                            null,
                            "Initial account opening deposit",
                            reviewerUserId
                    );

                    transactionDAO.createTransaction(con, transaction);
                }

                con.commit();

                return account;

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Account approval failed: " + e.getMessage(), e);
        }
    }

    // 5. List all bank accounts
    public List<Account> listAllAccounts() {
        return accountDAO.findAll();
    }

    // 6. Retrieve one bank account
    public Account getAccountDetails(Long accountId) {

        if (accountId == null || accountId <= 0) {
            throw new IllegalArgumentException("Invalid account ID.");
        }

        Account account = accountDAO.findById(accountId);

        if (account == null) {
            throw new IllegalArgumentException("Account not found.");
        }

        return account;
    }

    // 7. Freeze an active account
    public void freezeAccount(Long accountId) {

        Account account = getAccountDetails(accountId);

        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalStateException(
                    "Only active accounts can be frozen.");
        }

        updateAccountStatus(accountId, "FROZEN");
    }

    // 8. Reactivate a frozen account
    public void reactivateAccount(Long accountId) {

        Account account = getAccountDetails(accountId);

        if (!"FROZEN".equals(account.getStatus())) {
            throw new IllegalStateException(
                    "Only frozen accounts can be reactivated.");
        }

        updateAccountStatus(accountId, "ACTIVE");
    }

    // 9. Close an account with zero balance
    public void closeAccount(Long accountId) {

        Account account = getAccountDetails(accountId);

        if ("CLOSED".equals(account.getStatus())) {
            throw new IllegalStateException("Account is already closed.");
        }

        if (account.getBalance() == null ||
                account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalStateException(
                    "Account balance must be zero before closing.");
        }

        updateAccountStatus(accountId, "CLOSED");
    }

    // Shared database operation for account status changes
    private void updateAccountStatus(Long accountId, String newStatus) {

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                boolean updated = accountDAO.updateAccountStatus(
                        con, accountId, newStatus
                );

                if (!updated) {
                    throw new SQLException(
                            "Could not update account status.");
                }

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Account status update failed: " + e.getMessage(), e);
        }
    }
}
