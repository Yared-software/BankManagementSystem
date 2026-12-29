package bankmanagement.model;

/** A row of the transaction_types table. */
public class TransactionType {

    private Long transactionTypeId;
    private String typeCode;
    private String typeName;
    private String description;

    public TransactionType() {
    }

    public TransactionType(String typeCode, String typeName, String description) {
        this.typeCode = typeCode;
        this.typeName = typeName;
        this.description = description;
    }

    public Long getTransactionTypeId() {
        return transactionTypeId;
    }

    public void setTransactionTypeId(Long transactionTypeId) {
        this.transactionTypeId = transactionTypeId;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "TransactionType{"
                + "transactionTypeId=" + transactionTypeId
                + ", typeCode='" + typeCode + '\''
                + ", typeName='" + typeName + '\''
                + ", description='" + description + '\''
                + '}';
    }
}