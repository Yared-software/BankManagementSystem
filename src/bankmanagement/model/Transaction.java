package bankmanagement.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Represents one row of the transactions table. */
public class Transaction {

    private Long transactionId;
    private Long accountId;
    private Long transactionTypeId;
    private BigDecimal amount;
    private BigDecimal balanceBefore;
    private BigDecimal balanceAfter;
    private String transactionReference;
    private String transferReference;   // null unless a transfer
    private Long relatedAccountId;       // null unless a transfer
    private String description;
    private Long performedByUserId;
    private LocalDateTime createdAt;

    public Transaction() {
    }

    // For a new record: the database creates the ID and timestamp
    public Transaction(Long accountId,
                       Long transactionTypeId,
                       BigDecimal amount,
                       BigDecimal balanceBefore,
                       BigDecimal balanceAfter,
                       String transactionReference,
                       String transferReference,
                       Long relatedAccountId,
                       String description,
                       Long performedByUserId) {
        this.accountId = accountId;
        this.transactionTypeId = transactionTypeId;
        this.amount = amount;
        this.balanceBefore = balanceBefore;
        this.balanceAfter = balanceAfter;
        this.transactionReference = transactionReference;
        this.transferReference = transferReference;
        this.relatedAccountId = relatedAccountId;
        this.description = description;
        this.performedByUserId = performedByUserId;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public Long getTransactionTypeId() {
        return transactionTypeId;
    }

    public void setTransactionTypeId(Long transactionTypeId) {
        this.transactionTypeId = transactionTypeId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getBalanceBefore() {
        return balanceBefore;
    }

    public void setBalanceBefore(BigDecimal balanceBefore) {
        this.balanceBefore = balanceBefore;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public void setBalanceAfter(BigDecimal balanceAfter) {
        this.balanceAfter = balanceAfter;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }

    public String getTransferReference() {
        return transferReference;
    }

    public void setTransferReference(String transferReference) {
        this.transferReference = transferReference;
    }

    public Long getRelatedAccountId() {
        return relatedAccountId;
    }

    public void setRelatedAccountId(Long relatedAccountId) {
        this.relatedAccountId = relatedAccountId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getPerformedByUserId() {
        return performedByUserId;
    }

    public void setPerformedByUserId(Long performedByUserId) {
        this.performedByUserId = performedByUserId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Amounts, balances and description are left out to keep them out of logs
    @Override
    public String toString() {
        return "Transaction{transactionId=" + transactionId
                + ", accountId=" + accountId
                + ", transactionTypeId=" + transactionTypeId
                + ", transactionReference='" + transactionReference + "'"
                + ", createdAt=" + createdAt
                + "}";
    }
}