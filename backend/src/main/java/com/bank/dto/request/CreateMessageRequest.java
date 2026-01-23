package com.bank.dto.request;

import com.bank.model.enums.MessageType;
import com.bank.model.enums.OperationType;
import com.bank.model.enums.SeverityLevel;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for creating a new message.
 * 
 * This class represents the data required to create a message
 * for various operational scenarios in the banking system.
 */
public class CreateMessageRequest {

    @NotNull(message = "Message type is required")
    @JsonProperty("type")
    private MessageType type;

    @NotNull(message = "Severity level is required")
    @JsonProperty("severity")
    private SeverityLevel severity;

    @NotNull(message = "Operation type is required")
    @JsonProperty("operation")
    private OperationType operation;

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title cannot exceed 200 characters")
    @JsonProperty("title")
    private String title;

    @NotBlank(message = "Content is required")
    @Size(max = 1000, message = "Content cannot exceed 1000 characters")
    @JsonProperty("content")
    private String content;

    @JsonProperty("metadata")
    private Map<String, String> metadata;

    @JsonProperty("userId")
    private UUID userId;

    @JsonProperty("sessionId")
    private String sessionId;

    @JsonProperty("correlationId")
    private UUID correlationId;

    // Constructors
    public CreateMessageRequest() {}

    public CreateMessageRequest(MessageType type, SeverityLevel severity, OperationType operation,
                               String title, String content) {
        this.type = type;
        this.severity = severity;
        this.operation = operation;
        this.title = title;
        this.content = content;
    }

    // Getters and Setters
    public MessageType getType() {
        return type;
    }

    public void setType(MessageType type) {
        this.type = type;
    }

    public SeverityLevel getSeverity() {
        return severity;
    }

    public void setSeverity(SeverityLevel severity) {
        this.severity = severity;
    }

    public OperationType getOperation() {
        return operation;
    }

    public void setOperation(OperationType operation) {
        this.operation = operation;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, String> metadata) {
        this.metadata = metadata;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public UUID getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(UUID correlationId) {
        this.correlationId = correlationId;
    }

    @Override
    public String toString() {
        return "CreateMessageRequest{" +
                "type=" + type +
                ", severity=" + severity +
                ", operation=" + operation +
                ", title='" + title + '\'' +
                ", userId=" + userId +
                ", correlationId=" + correlationId +
                '}';
    }
}