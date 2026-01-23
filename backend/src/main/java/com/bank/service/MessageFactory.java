package com.bank.service;

import com.bank.dto.request.*;
import com.bank.model.Message;
import com.bank.model.enums.MessageType;
import com.bank.model.enums.OperationType;
import com.bank.model.enums.SeverityLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Factory service for creating standardized messages.
 * 
 * This service implements the factory pattern to create consistent
 * message objects for various operational scenarios in the banking system.
 * It ensures that all messages follow standardized formats and contain
 * appropriate metadata for their specific use cases.
 */
@Service
public class MessageFactory {

    private static final Logger logger = LoggerFactory.getLogger(MessageFactory.class);

    /**
     * Creates a standardized authentication message.
     * 
     * @param request the authentication message request
     * @return the created message
     */
    public Message createAuthenticationMessage(AuthenticationMessageRequest request) {
        logger.debug("Creating authentication message for user: {}, result: {}", 
                    request.getUsername(), request.getAuthenticationResult());
        
        String title;
        String content;
        SeverityLevel severity;
        
        switch (request.getAuthenticationResult()) {
            case SUCCESS:
                title = "Authentication Successful";
                content = String.format("User '%s' has been successfully authenticated.", request.getUsername());
                severity = SeverityLevel.SUCCESS;
                break;
            case FAILURE:
                title = "Authentication Failed";
                content = String.format("Authentication failed for user '%s'. %s", 
                        request.getUsername(), 
                        request.getFailureReason() != null ? request.getFailureReason() : "Invalid credentials.");
                severity = SeverityLevel.ERROR;
                break;
            case LOCKED:
                title = "Account Locked";
                content = String.format("User account '%s' has been locked due to multiple failed authentication attempts.", 
                        request.getUsername());
                severity = SeverityLevel.CRITICAL;
                break;
            case EXPIRED:
                title = "Credentials Expired";
                content = String.format("Credentials for user '%s' have expired and need to be renewed.", 
                        request.getUsername());
                severity = SeverityLevel.WARNING;
                break;
            default:
                title = "Authentication Status Unknown";
                content = String.format("Unknown authentication result for user '%s'.", request.getUsername());
                severity = SeverityLevel.WARNING;
        }
        
        Message message = new Message(MessageType.AUTHENTICATION, severity, OperationType.LOGIN, title, content);
        
        // Add metadata
        Map<String, String> metadata = new HashMap<>();
        metadata.put("username", request.getUsername());
        metadata.put("authenticationResult", request.getAuthenticationResult().toString());
        if (request.getAttemptCount() != null) {
            metadata.put("attemptCount", request.getAttemptCount().toString());
        }
        if (request.getIpAddress() != null) {
            metadata.put("ipAddress", request.getIpAddress());
        }
        if (request.getFailureReason() != null) {
            metadata.put("failureReason", request.getFailureReason());
        }
        
        message.setMetadata(metadata);
        message.setCorrelationId(UUID.randomUUID());
        
        return message;
    }

    /**
     * Creates a standardized authorization message.
     * 
     * @param request the authorization message request
     * @return the created message
     */
    public Message createAuthorizationMessage(AuthorizationMessageRequest request) {
        logger.debug("Creating authorization message for resource: {}, action: {}, result: {}", 
                    request.getResource(), request.getAction(), request.getAuthorizationResult());
        
        String title;
        String content;
        SeverityLevel severity;
        
        switch (request.getAuthorizationResult()) {
            case GRANTED:
                title = "Access Granted";
                content = String.format("Access granted to perform '%s' on resource '%s'.", 
                        request.getAction(), request.getResource());
                severity = SeverityLevel.SUCCESS;
                break;
            case DENIED:
                title = "Access Denied";
                content = String.format("Access denied to perform '%s' on resource '%s'. Insufficient permissions.", 
                        request.getAction(), request.getResource());
                severity = SeverityLevel.ERROR;
                break;
            case INSUFFICIENT_PRIVILEGES:
                title = "Insufficient Privileges";
                content = String.format("Insufficient privileges to perform '%s' on resource '%s'. Additional permissions required.", 
                        request.getAction(), request.getResource());
                severity = SeverityLevel.WARNING;
                break;
            default:
                title = "Authorization Status Unknown";
                content = String.format("Unknown authorization result for action '%s' on resource '%s'.", 
                        request.getAction(), request.getResource());
                severity = SeverityLevel.WARNING;
        }
        
        Message message = new Message(MessageType.AUTHORIZATION, severity, OperationType.LOGIN, title, content);
        
        // Add metadata
        Map<String, String> metadata = new HashMap<>();
        metadata.put("resource", request.getResource());
        metadata.put("action", request.getAction());
        metadata.put("authorizationResult", request.getAuthorizationResult().toString());
        if (request.getUserId() != null) {
            metadata.put("userId", request.getUserId().toString());
            message.setUserId(request.getUserId());
        }
        if (request.getRequiredPermissions() != null && !request.getRequiredPermissions().isEmpty()) {
            metadata.put("requiredPermissions", String.join(",", request.getRequiredPermissions()));
        }
        
        message.setMetadata(metadata);
        message.setCorrelationId(UUID.randomUUID());
        
        return message;
    }

    /**
     * Creates a standardized validation message.
     * 
     * @param request the validation message request
     * @return the created message
     */
    public Message createValidationMessage(ValidationMessageRequest request) {
        logger.debug("Creating validation message for field: {}, errors: {}", 
                    request.getFieldName(), request.getValidationErrors().size());
        
        String title = String.format("Validation Error: %s", request.getFieldName());
        
        String content = String.format("Validation failed for field '%s'. Errors: %s", 
                request.getFieldName(),
                request.getValidationErrors().stream()
                        .map(error -> String.format("%s (%s)", error.getErrorMessage(), error.getErrorCode()))
                        .collect(Collectors.joining(", ")));
        
        Message message = new Message(MessageType.VALIDATION, SeverityLevel.ERROR, OperationType.PROFILE_UPDATE, title, content);
        
        // Add metadata
        Map<String, String> metadata = new HashMap<>();
        metadata.put("fieldName", request.getFieldName());
        metadata.put("errorCount", String.valueOf(request.getValidationErrors().size()));
        if (request.getFormId() != null) {
            metadata.put("formId", request.getFormId());
        }
        
        // Add individual validation errors to metadata
        for (int i = 0; i < request.getValidationErrors().size(); i++) {
            ValidationMessageRequest.ValidationError error = request.getValidationErrors().get(i);
            metadata.put(String.format("error_%d_code", i), error.getErrorCode());
            metadata.put(String.format("error_%d_message", i), error.getErrorMessage());
            if (error.getRejectedValue() != null) {
                metadata.put(String.format("error_%d_rejectedValue", i), error.getRejectedValue());
            }
        }
        
        message.setMetadata(metadata);
        message.setCorrelationId(UUID.randomUUID());
        
        return message;
    }

    /**
     * Creates a standardized operation confirmation message.
     * 
     * @param request the operation confirmation message request
     * @return the created message
     */
    public Message createOperationConfirmationMessage(OperationConfirmationMessageRequest request) {
        logger.debug("Creating operation confirmation message for operation: {}, type: {}, status: {}", 
                    request.getOperationId(), request.getOperationType(), request.getStatus());
        
        String title;
        String content;
        SeverityLevel severity;
        
        switch (request.getStatus()) {
            case COMPLETED:
                title = String.format("%s Completed", formatOperationType(request.getOperationType()));
                content = String.format("Operation '%s' has been completed successfully.", 
                        formatOperationType(request.getOperationType()));
                severity = SeverityLevel.SUCCESS;
                break;
            case FAILED:
                title = String.format("%s Failed", formatOperationType(request.getOperationType()));
                content = String.format("Operation '%s' has failed to complete.", 
                        formatOperationType(request.getOperationType()));
                severity = SeverityLevel.ERROR;
                break;
            case PENDING:
                title = String.format("%s Pending", formatOperationType(request.getOperationType()));
                content = String.format("Operation '%s' is currently pending and will be processed shortly.", 
                        formatOperationType(request.getOperationType()));
                severity = SeverityLevel.INFO;
                break;
            case CANCELLED:
                title = String.format("%s Cancelled", formatOperationType(request.getOperationType()));
                content = String.format("Operation '%s' has been cancelled.", 
                        formatOperationType(request.getOperationType()));
                severity = SeverityLevel.WARNING;
                break;
            default:
                title = String.format("%s Status Unknown", formatOperationType(request.getOperationType()));
                content = String.format("Unknown status for operation '%s'.", 
                        formatOperationType(request.getOperationType()));
                severity = SeverityLevel.WARNING;
        }
        
        Message message = new Message(MessageType.OPERATION_CONFIRMATION, severity, request.getOperationType(), title, content);
        
        // Add metadata
        Map<String, String> metadata = new HashMap<>();
        metadata.put("operationId", request.getOperationId().toString());
        metadata.put("operationType", request.getOperationType().toString());
        metadata.put("operationStatus", request.getStatus().toString());
        if (request.getAmount() != null) {
            metadata.put("amount", request.getAmount().toString());
        }
        if (request.getCurrency() != null) {
            metadata.put("currency", request.getCurrency());
        }
        if (request.getAccountNumber() != null) {
            metadata.put("accountNumber", request.getAccountNumber());
        }
        if (request.getReferenceNumber() != null) {
            metadata.put("referenceNumber", request.getReferenceNumber());
        }
        
        message.setMetadata(metadata);
        message.setCorrelationId(UUID.randomUUID());
        
        return message;
    }

    /**
     * Creates a standardized entity state notification message.
     * 
     * @param request the entity state message request
     * @return the created message
     */
    public Message createEntityStateMessage(EntityStateMessageRequest request) {
        logger.debug("Creating entity state message for entity: {} ({}), state change: {}", 
                    request.getEntityId(), request.getEntityType(), request.getStateChange());
        
        String title = String.format("%s State Changed", formatEntityType(request.getEntityType()));
        
        String content = String.format("%s (ID: %s) state changed: %s. New state: %s", 
                formatEntityType(request.getEntityType()),
                request.getEntityId(),
                request.getStateChange(),
                request.getNewState());
        
        if (request.getPreviousState() != null) {
            content += String.format(" (Previous state: %s)", request.getPreviousState());
        }
        
        Message message = new Message(MessageType.ENTITY_STATE_NOTIFICATION, SeverityLevel.INFO, 
                determineOperationTypeFromEntity(request.getEntityType()), title, content);
        
        // Add metadata
        Map<String, String> metadata = new HashMap<>();
        metadata.put("entityType", request.getEntityType().toString());
        metadata.put("entityId", request.getEntityId().toString());
        metadata.put("newState", request.getNewState());
        metadata.put("stateChange", request.getStateChange());
        if (request.getPreviousState() != null) {
            metadata.put("previousState", request.getPreviousState());
        }
        if (request.getChangeReason() != null) {
            metadata.put("changeReason", request.getChangeReason());
        }
        if (request.getChangedBy() != null) {
            metadata.put("changedBy", request.getChangedBy().toString());
            message.setUserId(request.getChangedBy());
        }
        
        message.setMetadata(metadata);
        message.setCorrelationId(UUID.randomUUID());
        
        return message;
    }

    /**
     * Formats operation type for display.
     */
    private String formatOperationType(OperationType operationType) {
        return operationType.toString().replace("_", " ").toLowerCase()
                .replaceAll("\\b\\w", m -> m.group().toUpperCase());
    }

    /**
     * Formats entity type for display.
     */
    private String formatEntityType(EntityStateMessageRequest.EntityType entityType) {
        return entityType.toString().toLowerCase()
                .replaceAll("\\b\\w", m -> m.group().toUpperCase());
    }

    /**
     * Determines the appropriate operation type based on entity type.
     */
    private OperationType determineOperationTypeFromEntity(EntityStateMessageRequest.EntityType entityType) {
        switch (entityType) {
            case ACCOUNT:
                return OperationType.ACCOUNT_UPDATE;
            case TRANSACTION:
                return OperationType.TRANSACTION_PROCESSING;
            case USER:
                return OperationType.PROFILE_UPDATE;
            case CARD:
                return OperationType.ACCOUNT_UPDATE;
            case LOAN:
                return OperationType.ACCOUNT_UPDATE;
            default:
                return OperationType.PROFILE_UPDATE;
        }
    }
}