package com.bank.fileupload.entity;

import com.bank.fileupload.enums.AuditAction;
import com.bank.fileupload.enums.ContextType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing audit log entries for file upload operations.
 * Tracks all user actions for compliance and security monitoring.
 */
@Entity
@Table(name = "audit_logs", indexes = {
    @Index(name = "idx_audit_context", columnList = "context_type, context_id"),
    @Index(name = "idx_audit_user", columnList = "user_id"),
    @Index(name = "idx_audit_timestamp", columnList = "timestamp"),
    @Index(name = "idx_audit_action", columnList = "action"),
    @Index(name = "idx_audit_document", columnList = "document_id")
})
@EntityListeners(AuditingEntityListener.class)
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "audit_id")
    private UUID auditId;

    @Column(name = "document_id")
    private UUID documentId;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "context_type", nullable = false)
    private ContextType contextType;

    @NotNull
    @Column(name = "context_id", nullable = false)
    private UUID contextId;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false)
    private AuditAction action;

    @NotBlank
    @Size(max = 100)
    @Column(name = "user_id", nullable = false)
    private String userId;

    @CreatedDate
    @Column(name = "timestamp", nullable = false, updatable = false)
    private LocalDateTime timestamp;

    @NotBlank
    @Size(max = 45)
    @Column(name = "ip_address", nullable = false)
    private String ipAddress;

    @Size(max = 500)
    @Column(name = "user_agent")
    private String userAgent;

    @Size(max = 255)
    @Column(name = "session_id")
    private String sessionId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "details", columnDefinition = "jsonb")
    private Map<String, Object> details;

    @Size(max = 500)
    @Column(name = "result")
    private String result;

    @Column(name = "success")
    private Boolean success = true;

    @Size(max = 1000)
    @Column(name = "error_message")
    private String errorMessage;

    // Constructors
    public AuditLog() {}

    public AuditLog(ContextType contextType, UUID contextId, AuditAction action, 
                   String userId, String ipAddress) {
        this.contextType = contextType;
        this.contextId = contextId;
        this.action = action;
        this.userId = userId;
        this.ipAddress = ipAddress;
    }

    public AuditLog(UUID documentId, ContextType contextType, UUID contextId, 
                   AuditAction action, String userId, String ipAddress) {
        this.documentId = documentId;
        this.contextType = contextType;
        this.contextId = contextId;
        this.action = action;
        this.userId = userId;
        this.ipAddress = ipAddress;
    }

    // Getters and Setters
    public UUID getAuditId() {
        return auditId;
    }

    public void setAuditId(UUID auditId) {
        this.auditId = auditId;
    }

    public UUID getDocumentId() {
        return documentId;
    }

    public void setDocumentId(UUID documentId) {
        this.documentId = documentId;
    }

    public ContextType getContextType() {
        return contextType;
    }

    public void setContextType(ContextType contextType) {
        this.contextType = contextType;
    }

    public UUID getContextId() {
        return contextId;
    }

    public void setContextId(UUID contextId) {
        this.contextId = contextId;
    }

    public AuditAction getAction() {
        return action;
    }

    public void setAction(AuditAction action) {
        this.action = action;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Map<String, Object> getDetails() {
        return details;
    }

    public void setDetails(Map<String, Object> details) {
        this.details = details;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @Override
    public String toString() {
        return "AuditLog{" +
                "auditId=" + auditId +
                ", documentId=" + documentId +
                ", contextType=" + contextType +
                ", contextId=" + contextId +
                ", action=" + action +
                ", userId='" + userId + '\'' +
                ", timestamp=" + timestamp +
                ", success=" + success +
                '}';
    }
}