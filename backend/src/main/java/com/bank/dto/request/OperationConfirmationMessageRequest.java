package com.bank.dto.request;

import com.bank.model.enums.OperationType;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for creating operation confirmation messages.
 * 
 * This class represents the data required to create standardized
 * operation confirmation messages using the message factory pattern.
 */
public class OperationConfirmationMessageRequest {

    public enum OperationStatus {
        COMPLETED, FAILED, PENDING, CANCELLED
    }

    @NotNull(message = "Operation ID is required")
    @JsonProperty("operationId")
    private UUID operationId;

    @NotNull(message = "Operation type is required")
    @JsonProperty("operationType")
    private OperationType operationType;

    @NotNull(message = "Operation status is required")
    @JsonProperty("status")
    private OperationStatus status;

    @JsonProperty("amount")
    private BigDecimal amount;

    @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be a valid 3-letter ISO code")
    @JsonProperty("currency")
    private String currency;

    @JsonProperty("accountNumber")
    private String accountNumber;

    @JsonProperty("referenceNumber")
    private String referenceNumber;

    // Constructors
    public OperationConfirmationMessageRequest() {}

    public OperationConfirmationMessageRequest(UUID operationId, OperationType operationType, OperationStatus status) {
        this.operationId = operationId;
        this.operationType = operationType;
        this.status = status;
    }

    // Getters and Setters
    public UUID getOperationId() {
        return operationId;
    }

    public void setOperationId(UUID operationId) {
        this.operationId = operationId;
    }

    public OperationType getOperationType() {
        return operationType;
    }

    public void setOperationType(OperationType operationType) {
        this.operationType = operationType;
    }

    public OperationStatus getStatus() {
        return status;
    }

    public void setStatus(OperationStatus status) {
        this.status = status;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    @Override
    public String toString() {
        return "OperationConfirmationMessageRequest{" +
                "operationId=" + operationId +
                ", operationType=" + operationType +
                ", status=" + status +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", accountNumber='" + accountNumber + '\'' +
                ", referenceNumber='" + referenceNumber + '\'' +
                '}';
    }
}