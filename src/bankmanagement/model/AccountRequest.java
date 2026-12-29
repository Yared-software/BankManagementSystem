package bankmanagement.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** A row of the account_requests table. */
public class AccountRequest {

    private Long requestId;
    private Long customerId;
    private Long accountTypeId;
    private BigDecimal initialDeposit;
    private String status;
    private LocalDateTime requestedAt;
    private Long reviewedByUserId;
    private LocalDateTime reviewedAt;
    private String rejectionReason;

    public AccountRequest() {
    }

    /** A new request. Its status starts as PENDING, matching the database default. */
    public AccountRequest(Long customerId, Long accountTypeId, BigDecimal initialDeposit) {
        this.customerId = customerId;
        this.accountTypeId = accountTypeId;
        this.initialDeposit = initialDeposit;
        this.status = "PENDING";
    }

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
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

    public BigDecimal getInitialDeposit() {
        return initialDeposit;
    }

    public void setInitialDeposit(BigDecimal initialDeposit) {
        this.initialDeposit = initialDeposit;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(LocalDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }

    public Long getReviewedByUserId() {
        return reviewedByUserId;
    }

    public void setReviewedByUserId(Long reviewedByUserId) {
        this.reviewedByUserId = reviewedByUserId;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    @Override
    public String toString() {
        return "AccountRequest{"
                + "requestId=" + requestId
                + ", customerId=" + customerId
                + ", accountTypeId=" + accountTypeId
                + ", initialDeposit=" + initialDeposit
                + ", status='" + status + '\''
                + ", requestedAt=" + requestedAt
                + ", reviewedByUserId=" + reviewedByUserId
                + ", reviewedAt=" + reviewedAt
                + ", rejectionReason='" + rejectionReason + '\''
                + '}';
    }
}