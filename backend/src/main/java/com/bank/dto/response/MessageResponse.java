package com.bank.dto.response;

import com.bank.model.enums.MessageStatus;
import com.bank.model.enums.MessageType;
import com.bank.model.enums.OperationType;
import com.bank.model.enums.SeverityLevel;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for message data.
 * 
 * This class represents the standardized response format for messages
 * returned by the API endpoints.
 */
public class MessageResponse {

    @JsonProperty("id")
    private UUID id;

    @JsonProperty("type")
    private MessageType type;

    @JsonProperty("severity")
    private SeverityLevel severity;

    @JsonProperty("operation")
    private OperationType operation;

    @JsonProperty("title")
    private String title;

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

    @JsonProperty("timestamp")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime timestamp;

    @JsonProperty("status")
    private MessageStatus status;

    // Constructors
    public MessageResponse() {}

    public MessageResponse(UUID id, MessageType type, SeverityLevel severity, OperationType operation,
                          String title, String content, LocalDateTime timestamp, MessageStatus status) {
        this.id = id;
        this.type = type;
        this.severity = severity;
        this.operation = operation;
        this.title = title;
        this.content = content;
        this.timestamp = timestamp;
        this.status = status;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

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

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public MessageStatus getStatus() {
        return status;
    }

    public void setStatus(MessageStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "MessageResponse{" +
                "id=" + id +
                ", type=" + type +
                ", severity=" + severity +
                ", operation=" + operation +
                ", title='" + title + '\'' +
                ", status=" + status +
                ", timestamp=" + timestamp +
                '}';
    }
}