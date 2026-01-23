package com.banking.models;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Unit tests for Message model class
 * Tests multiple operation type support as per functional requirements
 */
class MessageTest {
    
    @Test
    @DisplayName("Should create basic message with default values")
    void shouldCreateBasicMessage() {
        // Given
        String messageText = "Test message";
        
        // When
        Message message = new Message(messageText);
        
        // Then
        assertEquals(messageText, message.getMessage());
        assertNotNull(message.getTimestamp());
        assertNotNull(message.getTraceId());
        assertTrue(message.getTimestamp().isBefore(LocalDateTime.now().plusSeconds(1)));
    }
    
    @Test
    @DisplayName("Should create typed message with all parameters")
    void shouldCreateTypedMessage() {
        // Given
        MessageType messageType = MessageType.AUTHENTICATION;
        String code = "AUTH_SUCCESS";
        String messageText = "Authentication successful";
        Map<String, Object> data = Map.of("userId", "123", "token", "abc123");
        
        // When
        Message message = new Message(messageType, code, messageText, data);
        
        // Then
        assertEquals(messageType, message.getMessageType());
        assertEquals(code, message.getCode());
        assertEquals(messageText, message.getMessage());
        assertEquals(data, message.getData());
        assertNotNull(message.getTimestamp());
        assertNotNull(message.getTraceId());
    }
    
    @Test
    @DisplayName("Should create authentication success message")
    void shouldCreateAuthenticationSuccessMessage() {
        // Given
        String messageText = "Login successful";
        Map<String, Object> data = Map.of("token", "jwt-token", "expiresIn", 3600);
        
        // When
        Message message = Message.authenticationSuccess(messageText, data);
        
        // Then
        assertEquals(MessageType.AUTHENTICATION, message.getMessageType());
        assertEquals("AUTH_SUCCESS", message.getCode());
        assertEquals(messageText, message.getMessage());
        assertEquals(data, message.getData());
    }
    
    @Test
    @DisplayName("Should create authentication failure message")
    void shouldCreateAuthenticationFailureMessage() {
        // Given
        String code = "AUTH_INVALID_CREDENTIALS";
        String messageText = "Invalid username or password";
        
        // When
        Message message = Message.authenticationFailure(code, messageText);
        
        // Then
        assertEquals(MessageType.AUTHENTICATION, message.getMessageType());
        assertEquals(code, message.getCode());
        assertEquals(messageText, message.getMessage());
    }
    
    @Test
    @DisplayName("Should create authorization error message")
    void shouldCreateAuthorizationErrorMessage() {
        // Given
        String code = "AUTH_INSUFFICIENT_PERMISSIONS";
        String messageText = "Insufficient permissions";
        
        // When
        Message message = Message.authorizationError(code, messageText);
        
        // Then
        assertEquals(MessageType.AUTHORIZATION, message.getMessageType());
        assertEquals(code, message.getCode());
        assertEquals(messageText, message.getMessage());
    }
    
    @Test
    @DisplayName("Should create validation error message with details")
    void shouldCreateValidationErrorMessage() {
        // Given
        String messageText = "Validation failed";
        Map<String, Object> details = Map.of(
            "errors", Map.of(
                "username", "Username is required",
                "email", "Invalid email format"
            )
        );
        
        // When
        Message message = Message.validationError(messageText, details);
        
        // Then
        assertEquals(MessageType.VALIDATION, message.getMessageType());
        assertEquals("VALIDATION_FAILED", message.getCode());
        assertEquals(messageText, message.getMessage());
        assertEquals(details, message.getDetails());
    }
    
    @Test
    @DisplayName("Should create operation success message")
    void shouldCreateOperationSuccessMessage() {
        // Given
        String code = "OPERATION_COMPLETED";
        String messageText = "Operation completed successfully";
        
        // When
        Message message = Message.operationSuccess(code, messageText);
        
        // Then
        assertEquals(MessageType.OPERATION_SUCCESS, message.getMessageType());
        assertEquals(code, message.getCode());
        assertEquals(messageText, message.getMessage());
    }
    
    @Test
    @DisplayName("Should create operation success message with data")
    void shouldCreateOperationSuccessMessageWithData() {
        // Given
        String code = "TRANSACTION_CREATED";
        String messageText = "Transaction created successfully";
        Map<String, Object> data = Map.of("transactionId", "txn-123", "amount", 100.0);
        
        // When
        Message message = Message.operationSuccess(code, messageText, data);
        
        // Then
        assertEquals(MessageType.OPERATION_SUCCESS, message.getMessageType());
        assertEquals(code, message.getCode());
        assertEquals(messageText, message.getMessage());
        assertEquals(data, message.getData());
    }
    
    @Test
    @DisplayName("Should create entity created message")
    void shouldCreateEntityCreatedMessage() {
        // Given
        String entityType = "User";
        String entityId = "user-123";
        
        // When
        Message message = Message.entityCreated(entityType, entityId);
        
        // Then
        assertEquals(MessageType.ENTITY_STATE, message.getMessageType());
        assertEquals("ENTITY_CREATED", message.getCode());
        assertEquals("User created successfully", message.getMessage());
        
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) message.getData();
        assertEquals(entityType, data.get("entityType"));
        assertEquals(entityId, data.get("entityId"));
    }
    
    @Test
    @DisplayName("Should create entity found message")
    void shouldCreateEntityFoundMessage() {
        // Given
        String entityType = "User";
        Map<String, Object> entityData = Map.of("id", "123", "name", "John Doe");
        
        // When
        Message message = Message.entityFound(entityType, entityData);
        
        // Then
        assertEquals(MessageType.ENTITY_STATE, message.getMessageType());
        assertEquals("ENTITY_FOUND", message.getCode());
        assertEquals("User retrieved successfully", message.getMessage());
        assertEquals(entityData, message.getData());
    }
    
    @Test
    @DisplayName("Should create entity not found message")
    void shouldCreateEntityNotFoundMessage() {
        // Given
        String entityType = "User";
        
        // When
        Message message = Message.entityNotFound(entityType);
        
        // Then
        assertEquals(MessageType.ENTITY_STATE, message.getMessageType());
        assertEquals("ENTITY_NOT_FOUND", message.getCode());
        assertEquals("User not found", message.getMessage());
    }
    
    @Test
    @DisplayName("Should create entity updated message")
    void shouldCreateEntityUpdatedMessage() {
        // Given
        String entityType = "User";
        
        // When
        Message message = Message.entityUpdated(entityType);
        
        // Then
        assertEquals(MessageType.ENTITY_STATE, message.getMessageType());
        assertEquals("ENTITY_UPDATED", message.getCode());
        assertEquals("User updated successfully", message.getMessage());
    }
    
    @Test
    @DisplayName("Should create entity deleted message")
    void shouldCreateEntityDeletedMessage() {
        // Given
        String entityType = "User";
        
        // When
        Message message = Message.entityDeleted(entityType);
        
        // Then
        assertEquals(MessageType.ENTITY_STATE, message.getMessageType());
        assertEquals("ENTITY_DELETED", message.getCode());
        assertEquals("User deleted successfully", message.getMessage());
    }
    
    @Test
    @DisplayName("Should create entity conflict message")
    void shouldCreateEntityConflictMessage() {
        // Given
        String entityType = "User";
        String reason = "Username already exists";
        
        // When
        Message message = Message.entityConflict(entityType, reason);
        
        // Then
        assertEquals(MessageType.ENTITY_STATE, message.getMessageType());
        assertEquals("ENTITY_ALREADY_EXISTS", message.getCode());
        assertEquals("User already exists: Username already exists", message.getMessage());
    }
    
    @Test
    @DisplayName("Should create system error message")
    void shouldCreateSystemErrorMessage() {
        // Given
        String code = "INTERNAL_SERVER_ERROR";
        String messageText = "An unexpected error occurred";
        
        // When
        Message message = Message.systemError(code, messageText);
        
        // Then
        assertEquals(MessageType.SYSTEM_ERROR, message.getMessageType());
        assertEquals(code, message.getCode());
        assertEquals(messageText, message.getMessage());
    }
    
    @Test
    @DisplayName("Should create entities list message")
    void shouldCreateEntitiesListMessage() {
        // Given
        Map<String, Object> listData = Map.of(
            "content", Map.of("users", "list"),
            "totalElements", 100,
            "totalPages", 10,
            "currentPage", 0
        );
        
        // When
        Message message = Message.entitiesList(listData);
        
        // Then
        assertEquals(MessageType.ENTITY_STATE, message.getMessageType());
        assertEquals("ENTITIES_RETRIEVED", message.getCode());
        assertEquals("Entities retrieved successfully", message.getMessage());
        assertEquals(listData, message.getData());
    }
    
    @Test
    @DisplayName("Should maintain consistent timestamp format")
    void shouldMaintainConsistentTimestampFormat() {
        // Given & When
        Message message1 = new Message("Test message 1");
        Message message2 = new Message("Test message 2");
        
        // Then
        assertNotNull(message1.getTimestamp());
        assertNotNull(message2.getTimestamp());
        assertTrue(message1.getTimestamp().isBefore(message2.getTimestamp()) || 
                  message1.getTimestamp().isEqual(message2.getTimestamp()));
    }
    
    @Test
    @DisplayName("Should generate unique trace IDs")
    void shouldGenerateUniqueTraceIds() {
        // Given & When
        Message message1 = new Message("Test message 1");
        Message message2 = new Message("Test message 2");
        
        // Then
        assertNotNull(message1.getTraceId());
        assertNotNull(message2.getTraceId());
        assertNotEquals(message1.getTraceId(), message2.getTraceId());
    }
    
    @Test
    @DisplayName("Should support all message types from enum")
    void shouldSupportAllMessageTypesFromEnum() {
        // Test all enum values can be used
        for (MessageType type : MessageType.values()) {
            Message message = new Message(type, "TEST_CODE", "Test message");
            assertEquals(type, message.getMessageType());
        }
    }
    
    @Test
    @DisplayName("Should handle toString method properly")
    void shouldHandleToStringMethodProperly() {
        // Given
        Message message = new Message(MessageType.AUTHENTICATION, "AUTH_SUCCESS", "Login successful");
        
        // When
        String toString = message.toString();
        
        // Then
        assertNotNull(toString);
        assertTrue(toString.contains("AUTHENTICATION"));
        assertTrue(toString.contains("AUTH_SUCCESS"));
        assertTrue(toString.contains("Login successful"));
    }
}