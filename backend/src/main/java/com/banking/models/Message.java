package com.banking.models;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Enhanced Message model class supporting multiple operation types
 * Provides comprehensive support for authentication, authorization, validation,
 * operation confirmations, and entity state communications
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standardized message response structure for all API operations")
public class Message {
    
    @Schema(description = "Type of message response", 
            allowableValues = {"AUTHENTICATION", "AUTHORIZATION", "VALIDATION", "OPERATION_SUCCESS", "ENTITY_STATE", "SYSTEM_ERROR"})
    private MessageType messageType;
    
    @Schema(description = "Standardized message code for client-side handling", example = "AUTH_SUCCESS")
    private String code;
    
    @Schema(description = "Human-readable message description", example = "Authentication successful")
    private String message;
    
    @Schema(description = "Message generation timestamp")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime timestamp;
    
    @Schema(description = "Additional contextual information")
    private Map<String, Object> details;
    
    @Schema(description = "Request trace identifier for debugging")
    private String traceId;
    
    @Schema(description = "Response data payload")
    private Object data;
    
    // Default constructor
    public Message() {
        this.timestamp = LocalDateTime.now();
        this.traceId = UUID.randomUUID().toString();
    }
    
    // Constructor for basic message
    public Message(String message) {
        this();
        this.message = message;
    }
    
    // Constructor for typed message
    public Message(MessageType messageType, String code, String message) {
        this();
        this.messageType = messageType;
        this.code = code;
        this.message = message;
    }
    
    // Constructor with data
    public Message(MessageType messageType, String code, String message, Object data) {
        this(messageType, code, message);
        this.data = data;
    }
    
    // Static factory methods for common message types
    
    /**
     * Creates an authentication success message
     */
    public static Message authenticationSuccess(String message, Object data) {
        return new Message(MessageType.AUTHENTICATION, "AUTH_SUCCESS", message, data);
    }
    
    /**
     * Creates an authentication failure message
     */
    public static Message authenticationFailure(String code, String message) {
        return new Message(MessageType.AUTHENTICATION, code, message);
    }
    
    /**
     * Creates an authorization error message
     */
    public static Message authorizationError(String code, String message) {
        return new Message(MessageType.AUTHORIZATION, code, message);
    }
    
    /**
     * Creates a validation error message
     */
    public static Message validationError(String message, Map<String, Object> details) {
        Message msg = new Message(MessageType.VALIDATION, "VALIDATION_FAILED", message);
        msg.setDetails(details);
        return msg;
    }
    
    /**
     * Creates an operation success message
     */
    public static Message operationSuccess(String code, String message) {
        return new Message(MessageType.OPERATION_SUCCESS, code, message);
    }
    
    /**
     * Creates an operation success message with data
     */
    public static Message operationSuccess(String code, String message, Object data) {
        return new Message(MessageType.OPERATION_SUCCESS, code, message, data);
    }
    
    /**
     * Creates an entity creation message
     */
    public static Message entityCreated(String entityType, Object entityId) {
        Map<String, Object> data = Map.of(
            "entityType", entityType,
            "entityId", entityId
        );
        return new Message(MessageType.ENTITY_STATE, "ENTITY_CREATED", 
                          entityType + " created successfully", data);
    }
    
    /**
     * Creates an entity found message
     */
    public static Message entityFound(String entityType, Object data) {
        return new Message(MessageType.ENTITY_STATE, "ENTITY_FOUND", 
                          entityType + " retrieved successfully", data);
    }
    
    /**
     * Creates an entity not found message
     */
    public static Message entityNotFound(String entityType) {
        return new Message(MessageType.ENTITY_STATE, "ENTITY_NOT_FOUND", 
                          entityType + " not found");
    }
    
    /**
     * Creates an entity updated message
     */
    public static Message entityUpdated(String entityType) {
        return new Message(MessageType.ENTITY_STATE, "ENTITY_UPDATED", 
                          entityType + " updated successfully");
    }
    
    /**
     * Creates an entity deleted message
     */
    public static Message entityDeleted(String entityType) {
        return new Message(MessageType.ENTITY_STATE, "ENTITY_DELETED", 
                          entityType + " deleted successfully");
    }
    
    /**
     * Creates an entity conflict message
     */
    public static Message entityConflict(String entityType, String reason) {
        return new Message(MessageType.ENTITY_STATE, "ENTITY_ALREADY_EXISTS", 
                          entityType + " already exists: " + reason);
    }
    
    /**
     * Creates a system error message
     */
    public static Message systemError(String code, String message) {
        return new Message(MessageType.SYSTEM_ERROR, code, message);
    }
    
    /**
     * Creates an entities list message for paginated responses
     */
    public static Message entitiesList(Object data) {
        return new Message(MessageType.ENTITY_STATE, "ENTITIES_RETRIEVED", 
                          "Entities retrieved successfully", data);
    }
    
    // Getters and Setters
    
    public MessageType getMessageType() {
        return messageType;
    }
    
    public void setMessageType(MessageType messageType) {
        this.messageType = messageType;
    }
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public Map<String, Object> getDetails() {
        return details;
    }
    
    public void setDetails(Map<String, Object> details) {
        this.details = details;
    }
    
    public String getTraceId() {
        return traceId;
    }
    
    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }
    
    public Object getData() {
        return data;
    }
    
    public void setData(Object data) {
        this.data = data;
    }
    
    @Override
    public String toString() {
        return "Message{" +
                "messageType=" + messageType +
                ", code='" + code + '\'' +
                ", message='" + message + '\'' +
                ", timestamp=" + timestamp +
                ", traceId='" + traceId + '\'' +
                '}';
    }
}