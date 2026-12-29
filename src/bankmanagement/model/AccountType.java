package bankmanagement.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** A row of the account_types table. */
public class AccountType {

    private Long accountTypeId;
    private String typeCode;
    private String typeName;
    private BigDecimal minimumOpeningDeposit;
    private BigDecimal minimumBalance;
    private String description;
    private boolean isActive;
    private LocalDateTime createdAt;

    public AccountType() {
    }

    public AccountType(String typeCode,
                       String typeName,
                       BigDecimal minimumOpeningDeposit,
                       BigDecimal minimumBalance,
                       String description,
                       boolean isActive) {
        this.typeCode = typeCode;
        this.typeName = typeName;
        this.minimumOpeningDeposit = minimumOpeningDeposit;
        this.minimumBalance = minimumBalance;
        this.description = description;
        this.isActive = isActive;
    }

    public Long getAccountTypeId() {
        return accountTypeId;
    }

    public void setAccountTypeId(Long accountTypeId) {
        this.accountTypeId = accountTypeId;
    }

    public String getTypeCode() {
        return typeCode;
    }

    public void setTypeCode(String typeCode) {
        this.typeCode = typeCode;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public BigDecimal getMinimumOpeningDeposit() {
        return minimumOpeningDeposit;
    }

    public void setMinimumOpeningDeposit(BigDecimal minimumOpeningDeposit) {
        this.minimumOpeningDeposit = minimumOpeningDeposit;
    }

    public BigDecimal getMinimumBalance() {
        return minimumBalance;
    }

    public void setMinimumBalance(BigDecimal minimumBalance) {
        this.minimumBalance = minimumBalance;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "AccountType{"
                + "accountTypeId=" + accountTypeId
                + ", typeCode='" + typeCode + '\''
                + ", typeName='" + typeName + '\''
                + ", minimumOpeningDeposit=" + minimumOpeningDeposit
                + ", minimumBalance=" + minimumBalance
                + ", description='" + description + '\''
                + ", isActive=" + isActive
                + ", createdAt=" + createdAt
                + '}';
    }
}