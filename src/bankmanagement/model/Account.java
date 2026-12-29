package bankmanagement.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Represents one row of the accounts table. */
public class Account {

    private Long accountId;
    private Long customerId;
    private Long accountTypeId;
    private Long requestId;   // the approved account request
    private String accountNumber;
    private BigDecimal balance;
    private String status;          // ACTIVE, FROZEN or CLOSED
    private LocalDateTime openedAt;
    private LocalDateTime frozenAt;  // null if not frozen
    private LocalDateTime closedAt;  // null if not closed
    private Long createdByUserId;

    public Account() {
    }

    // For a new account: the database creates the ID
    public Account(Long customerId,
                   Long accountTypeId,
                   Long requestId,
                   String accountNumber,
                   BigDecimal balance,
                   String status,
                   LocalDateTime openedAt,
                   Long createdByUserId) {
        this.customerId = customerId;
        this.accountTypeId = accountTypeId;
        this.requestId = requestId;
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.status = status;
        this.openedAt = openedAt;
        this.createdByUserId = createdByUserId;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getAccountTypeId() {
        return accountTypeId;
    }

    public void setAccountTypeId(Long accountTypeId) {
        this.accountTypeId = accountTypeId;
    }

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getOpenedAt() {
        return openedAt;
    }

    public void setOpenedAt(LocalDateTime openedAt) {
        this.openedAt = openedAt;
    }

    public LocalDateTime getFrozenAt() {
        return frozenAt;
    }

    public void setFrozenAt(LocalDateTime frozenAt) {
        this.frozenAt = frozenAt;
    }

    public LocalDateTime getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(LocalDateTime closedAt) {
        this.closedAt = closedAt;
    }

    public Long getCreatedByUserId() {
        return createdByUserId;
    }

    public void setCreatedByUserId(Long createdByUserId) {
        this.createdByUserId = createdByUserId;
    }

    // The account number and balance are left out to keep them out of logs
    @Override
    public String toString() {
        return "Account{accountId=" + accountId
                + ", customerId=" + customerId
                + ", accountTypeId=" + accountTypeId
                + ", status='" + status + "'"
                + ", openedAt=" + openedAt
                + "}";
    }
}