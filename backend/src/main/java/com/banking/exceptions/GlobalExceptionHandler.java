package com.banking.exceptions;

import com.banking.models.Message;
import com.banking.models.MessageType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global exception handler for consistent error message responses
 * Implements standardized Message responses for all error scenarios
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    /**
     * Handle validation errors
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Message> handleValidationErrors(MethodArgumentNotValidException ex) {
        logger.warn("Validation error: {}", ex.getMessage());
        
        Map<String, Object> errors = new HashMap<>();
        errors.put("errors", ex.getBindingResult().getFieldErrors().stream()
            .map(error -> Map.of(
                "field", error.getField(),
                "message", error.getDefaultMessage() != null ? error.getDefaultMessage() : "Invalid value",
                "rejectedValue", error.getRejectedValue() != null ? error.getRejectedValue().toString() : "null"
            ))
            .collect(Collectors.toList()));
        
        Message message = Message.validationError("Validation failed", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message);
    }
    
    /**
     * Handle authentication errors
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Message> handleAuthenticationException(AuthenticationException ex) {
        logger.warn("Authentication error: {}", ex.getMessage());
        
        String code = "AUTH_FAILED";
        String message = "Authentication failed";
        
        if (ex instanceof BadCredentialsException) {
            code = "AUTH_INVALID_CREDENTIALS";
            message = "Invalid username or password";
        }
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(Message.authenticationFailure(code, message));
    }
    
    /**
     * Handle authorization errors
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Message> handleAccessDeniedException(AccessDeniedException ex) {
        logger.warn("Access denied: {}", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(Message.authorizationError("AUTH_INSUFFICIENT_PERMISSIONS", 
                                           "Insufficient permissions to access this resource"));
    }
    
    /**
     * Handle method argument type mismatch
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Message> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        logger.warn("Type mismatch error: {}", ex.getMessage());
        
        Map<String, Object> details = Map.of(
            "parameter", ex.getName(),
            "value", ex.getValue() != null ? ex.getValue().toString() : "null",
            "expectedType", ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown"
        );
        
        Message message = Message.validationError(
            String.format("Invalid value for parameter '%s'", ex.getName()), 
            details
        );
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message);
    }
    
    /**
     * Handle malformed JSON requests
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Message> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        logger.warn("Malformed request body: {}", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(Message.validationError("Malformed JSON request", 
                                        Map.of("error", "Request body contains invalid JSON")));
    }
    
    /**
     * Handle illegal argument exceptions
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Message> handleIllegalArgument(IllegalArgumentException ex) {
        logger.warn("Illegal argument: {}", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(Message.validationError("Invalid request parameter", 
                                        Map.of("error", ex.getMessage())));
    }
    
    /**
     * Handle business rule violations
     */
    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<Message> handleBusinessRuleException(BusinessRuleException ex) {
        logger.warn("Business rule violation: {}", ex.getMessage());
        
        Message message = new Message(MessageType.VALIDATION, "BUSINESS_RULE_VIOLATION", ex.getMessage());
        if (ex.getDetails() != null) {
            message.setDetails(ex.getDetails());
        }
        
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(message);
    }
    
    /**
     * Handle entity not found exceptions
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Message> handleEntityNotFoundException(EntityNotFoundException ex) {
        logger.warn("Entity not found: {}", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Message.entityNotFound(ex.getEntityType()));
    }
    
    /**
     * Handle entity conflict exceptions
     */
    @ExceptionHandler(EntityConflictException.class)
    public ResponseEntity<Message> handleEntityConflictException(EntityConflictException ex) {
        logger.warn("Entity conflict: {}", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(Message.entityConflict(ex.getEntityType(), ex.getReason()));
    }
    
    /**
     * Handle runtime exceptions
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Message> handleRuntimeException(RuntimeException ex, WebRequest request) {
        logger.error("Runtime exception occurred: {}", ex.getMessage(), ex);
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Message.systemError("INTERNAL_SERVER_ERROR", "An unexpected error occurred"));
    }
    
    /**
     * Handle all other exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Message> handleGenericException(Exception ex, WebRequest request) {
        logger.error("Unexpected exception occurred: {}", ex.getMessage(), ex);
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Message.systemError("INTERNAL_SERVER_ERROR", "An unexpected system error occurred"));
    }
    
    /**
     * Custom exception for business rule violations
     */
    public static class BusinessRuleException extends RuntimeException {
        private final Map<String, Object> details;
        
        public BusinessRuleException(String message) {
            super(message);
            this.details = null;
        }
        
        public BusinessRuleException(String message, Map<String, Object> details) {
            super(message);
            this.details = details;
        }
        
        public Map<String, Object> getDetails() {
            return details;
        }
    }
    
    /**
     * Custom exception for entity not found scenarios
     */
    public static class EntityNotFoundException extends RuntimeException {
        private final String entityType;
        
        public EntityNotFoundException(String entityType, String message) {
            super(message);
            this.entityType = entityType;
        }
        
        public String getEntityType() {
            return entityType;
        }
    }
    
    /**
     * Custom exception for entity conflict scenarios
     */
    public static class EntityConflictException extends RuntimeException {
        private final String entityType;
        private final String reason;
        
        public EntityConflictException(String entityType, String reason) {
            super(String.format("%s conflict: %s", entityType, reason));
            this.entityType = entityType;
            this.reason = reason;
        }
        
        public String getEntityType() {
            return entityType;
        }
        
        public String getReason() {
            return reason;
        }
    }
}