package com.bank.service;

import com.bank.dto.request.*;
import com.bank.model.Message;
import com.bank.model.enums.MessageType;
import com.bank.model.enums.OperationType;
import com.bank.model.enums.SeverityLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for MessageFactory.
 * 
 * This test class covers the message factory patterns for creating
 * standardized messages for various operational scenarios.
 */
@ExtendWith(MockitoExtension.class)
class MessageFactoryTest {

    @InjectMocks
    private MessageFactory messageFactory;

    private UUID userId;
    private UUID operationId;
    private UUID entityId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        operationId = UUID.randomUUID();
        entityId = UUID.randomUUID();
    }

    @Test
    void createAuthenticationMessage_ShouldCreateSuccessMessage_WhenAuthenticationSuccessful() {
        // Arrange
        AuthenticationMessageRequest request = new AuthenticationMessageRequest(
                AuthenticationMessageRequest.AuthenticationResult.SUCCESS,
                "john.doe"
        );
        request.setIpAddress("192.168.1.100");

        // Act
        Message result = messageFactory.createAuthenticationMessage(request);

        // Assert
        assertNotNull(result);
        assertEquals(MessageType.AUTHENTICATION, result.getType());
        assertEquals(SeverityLevel.SUCCESS, result.getSeverity());
        assertEquals(OperationType.LOGIN, result.getOperation());
        assertEquals("Authentication Successful", result.getTitle());
        assertTrue(result.getContent().contains("john.doe"));
        assertTrue(result.getContent().contains("successfully authenticated"));
        
        // Check metadata
        assertEquals("john.doe", result.getMetadata("username"));
        assertEquals("SUCCESS", result.getMetadata("authenticationResult"));
        assertEquals("192.168.1.100", result.getMetadata("ipAddress"));
        assertNotNull(result.getCorrelationId());
    }

    @Test
    void createAuthenticationMessage_ShouldCreateFailureMessage_WhenAuthenticationFailed() {
        // Arrange
        AuthenticationMessageRequest request = new AuthenticationMessageRequest(
                AuthenticationMessageRequest.AuthenticationResult.FAILURE,
                "jane.smith"
        );
        request.setFailureReason("Invalid password");
        request.setAttemptCount(3);
        request.setIpAddress("192.168.1.101");

        // Act
        Message result = messageFactory.createAuthenticationMessage(request);

        // Assert
        assertNotNull(result);
        assertEquals(MessageType.AUTHENTICATION, result.getType());
        assertEquals(SeverityLevel.ERROR, result.getSeverity());
        assertEquals("Authentication Failed", result.getTitle());
        assertTrue(result.getContent().contains("jane.smith"));
        assertTrue(result.getContent().contains("Invalid password"));
        
        // Check metadata
        assertEquals("jane.smith", result.getMetadata("username"));
        assertEquals("FAILURE", result.getMetadata("authenticationResult"));
        assertEquals("Invalid password", result.getMetadata("failureReason"));
        assertEquals("3", result.getMetadata("attemptCount"));
        assertEquals("192.168.1.101", result.getMetadata("ipAddress"));
    }

    @Test
    void createAuthenticationMessage_ShouldCreateLockedMessage_WhenAccountLocked() {
        // Arrange
        AuthenticationMessageRequest request = new AuthenticationMessageRequest(
                AuthenticationMessageRequest.AuthenticationResult.LOCKED,
                "bob.wilson"
        );

        // Act
        Message result = messageFactory.createAuthenticationMessage(request);

        // Assert
        assertNotNull(result);
        assertEquals(MessageType.AUTHENTICATION, result.getType());
        assertEquals(SeverityLevel.CRITICAL, result.getSeverity());
        assertEquals("Account Locked", result.getTitle());
        assertTrue(result.getContent().contains("bob.wilson"));
        assertTrue(result.getContent().contains("locked"));
    }

    @Test
    void createAuthorizationMessage_ShouldCreateGrantedMessage_WhenAccessGranted() {
        // Arrange
        AuthorizationMessageRequest request = new AuthorizationMessageRequest(
                AuthorizationMessageRequest.AuthorizationResult.GRANTED,
                "account:1234567890",
                "transfer"
        );
        request.setUserId(userId);
        request.setRequiredPermissions(Arrays.asList("TRANSFER_FUNDS", "ACCOUNT_ACCESS"));

        // Act
        Message result = messageFactory.createAuthorizationMessage(request);

        // Assert
        assertNotNull(result);
        assertEquals(MessageType.AUTHORIZATION, result.getType());
        assertEquals(SeverityLevel.SUCCESS, result.getSeverity());
        assertEquals("Access Granted", result.getTitle());
        assertTrue(result.getContent().contains("transfer"));
        assertTrue(result.getContent().contains("account:1234567890"));
        assertEquals(userId, result.getUserId());
        
        // Check metadata
        assertEquals("account:1234567890", result.getMetadata("resource"));
        assertEquals("transfer", result.getMetadata("action"));
        assertEquals("GRANTED", result.getMetadata("authorizationResult"));
        assertEquals(userId.toString(), result.getMetadata("userId"));
        assertEquals("TRANSFER_FUNDS,ACCOUNT_ACCESS", result.getMetadata("requiredPermissions"));
    }

    @Test
    void createAuthorizationMessage_ShouldCreateDeniedMessage_WhenAccessDenied() {
        // Arrange
        AuthorizationMessageRequest request = new AuthorizationMessageRequest(
                AuthorizationMessageRequest.AuthorizationResult.DENIED,
                "account:9876543210",
                "balance_inquiry"
        );

        // Act
        Message result = messageFactory.createAuthorizationMessage(request);

        // Assert
        assertNotNull(result);
        assertEquals(MessageType.AUTHORIZATION, result.getType());
        assertEquals(SeverityLevel.ERROR, result.getSeverity());
        assertEquals("Access Denied", result.getTitle());
        assertTrue(result.getContent().contains("balance_inquiry"));
        assertTrue(result.getContent().contains("account:9876543210"));
        assertTrue(result.getContent().contains("denied"));
    }

    @Test
    void createValidationMessage_ShouldCreateValidationErrorMessage() {
        // Arrange
        ValidationMessageRequest.ValidationError error1 = new ValidationMessageRequest.ValidationError(
                "EMAIL_INVALID", "Invalid email format", "invalid-email"
        );
        ValidationMessageRequest.ValidationError error2 = new ValidationMessageRequest.ValidationError(
                "EMAIL_REQUIRED", "Email is required"
        );
        
        ValidationMessageRequest request = new ValidationMessageRequest(
                "email",
                Arrays.asList(error1, error2)
        );
        request.setFormId("user-profile-form");

        // Act
        Message result = messageFactory.createValidationMessage(request);

        // Assert
        assertNotNull(result);
        assertEquals(MessageType.VALIDATION, result.getType());
        assertEquals(SeverityLevel.ERROR, result.getSeverity());
        assertEquals(OperationType.PROFILE_UPDATE, result.getOperation());
        assertEquals("Validation Error: email", result.getTitle());
        assertTrue(result.getContent().contains("email"));
        assertTrue(result.getContent().contains("Invalid email format"));
        
        // Check metadata
        assertEquals("email", result.getMetadata("fieldName"));
        assertEquals("2", result.getMetadata("errorCount"));
        assertEquals("user-profile-form", result.getMetadata("formId"));
        assertEquals("EMAIL_INVALID", result.getMetadata("error_0_code"));
        assertEquals("Invalid email format", result.getMetadata("error_0_message"));
        assertEquals("invalid-email", result.getMetadata("error_0_rejectedValue"));
        assertEquals("EMAIL_REQUIRED", result.getMetadata("error_1_code"));
        assertEquals("Email is required", result.getMetadata("error_1_message"));
    }

    @Test
    void createOperationConfirmationMessage_ShouldCreateCompletedMessage_WhenOperationCompleted() {
        // Arrange
        OperationConfirmationMessageRequest request = new OperationConfirmationMessageRequest(
                operationId,
                OperationType.TRANSFER,
                OperationConfirmationMessageRequest.OperationStatus.COMPLETED
        );
        request.setAmount(new BigDecimal("1500.00"));
        request.setCurrency("USD");
        request.setAccountNumber("1234567890");
        request.setReferenceNumber("TXN-2024-001");

        // Act
        Message result = messageFactory.createOperationConfirmationMessage(request);

        // Assert
        assertNotNull(result);
        assertEquals(MessageType.OPERATION_CONFIRMATION, result.getType());
        assertEquals(SeverityLevel.SUCCESS, result.getSeverity());
        assertEquals(OperationType.TRANSFER, result.getOperation());
        assertEquals("Transfer Completed", result.getTitle());
        assertTrue(result.getContent().contains("Transfer"));
        assertTrue(result.getContent().contains("completed successfully"));
        
        // Check metadata
        assertEquals(operationId.toString(), result.getMetadata("operationId"));
        assertEquals("TRANSFER", result.getMetadata("operationType"));
        assertEquals("COMPLETED", result.getMetadata("operationStatus"));
        assertEquals("1500.00", result.getMetadata("amount"));
        assertEquals("USD", result.getMetadata("currency"));
        assertEquals("1234567890", result.getMetadata("accountNumber"));
        assertEquals("TXN-2024-001", result.getMetadata("referenceNumber"));
    }

    @Test
    void createOperationConfirmationMessage_ShouldCreateFailedMessage_WhenOperationFailed() {
        // Arrange
        OperationConfirmationMessageRequest request = new OperationConfirmationMessageRequest(
                operationId,
                OperationType.PAYMENT,
                OperationConfirmationMessageRequest.OperationStatus.FAILED
        );

        // Act
        Message result = messageFactory.createOperationConfirmationMessage(request);

        // Assert
        assertNotNull(result);
        assertEquals(MessageType.OPERATION_CONFIRMATION, result.getType());
        assertEquals(SeverityLevel.ERROR, result.getSeverity());
        assertEquals(OperationType.PAYMENT, result.getOperation());
        assertEquals("Payment Failed", result.getTitle());
        assertTrue(result.getContent().contains("Payment"));
        assertTrue(result.getContent().contains("failed"));
    }

    @Test
    void createOperationConfirmationMessage_ShouldCreatePendingMessage_WhenOperationPending() {
        // Arrange
        OperationConfirmationMessageRequest request = new OperationConfirmationMessageRequest(
                operationId,
                OperationType.TRANSACTION_PROCESSING,
                OperationConfirmationMessageRequest.OperationStatus.PENDING
        );

        // Act
        Message result = messageFactory.createOperationConfirmationMessage(request);

        // Assert
        assertNotNull(result);
        assertEquals(MessageType.OPERATION_CONFIRMATION, result.getType());
        assertEquals(SeverityLevel.INFO, result.getSeverity());
        assertEquals("Transaction Processing Pending", result.getTitle());
        assertTrue(result.getContent().contains("pending"));
    }

    @Test
    void createEntityStateMessage_ShouldCreateStateChangeMessage() {
        // Arrange
        EntityStateMessageRequest request = new EntityStateMessageRequest(
                EntityStateMessageRequest.EntityType.ACCOUNT,
                entityId,
                "ACTIVE",
                "Account status updated to active"
        );
        request.setPreviousState("PENDING");
        request.setChangeReason("KYC verification completed");
        request.setChangedBy(userId);

        // Act
        Message result = messageFactory.createEntityStateMessage(request);

        // Assert
        assertNotNull(result);
        assertEquals(MessageType.ENTITY_STATE_NOTIFICATION, result.getType());
        assertEquals(SeverityLevel.INFO, result.getSeverity());
        assertEquals(OperationType.ACCOUNT_UPDATE, result.getOperation());
        assertEquals("Account State Changed", result.getTitle());
        assertTrue(result.getContent().contains(entityId.toString()));
        assertTrue(result.getContent().contains("Account status updated to active"));
        assertTrue(result.getContent().contains("ACTIVE"));
        assertTrue(result.getContent().contains("PENDING"));
        assertEquals(userId, result.getUserId());
        
        // Check metadata
        assertEquals("ACCOUNT", result.getMetadata("entityType"));
        assertEquals(entityId.toString(), result.getMetadata("entityId"));
        assertEquals("PENDING", result.getMetadata("previousState"));
        assertEquals("ACTIVE", result.getMetadata("newState"));
        assertEquals("Account status updated to active", result.getMetadata("stateChange"));
        assertEquals("KYC verification completed", result.getMetadata("changeReason"));
        assertEquals(userId.toString(), result.getMetadata("changedBy"));
    }

    @Test
    void createEntityStateMessage_ShouldHandleDifferentEntityTypes() {
        // Test TRANSACTION entity type
        EntityStateMessageRequest transactionRequest = new EntityStateMessageRequest(
                EntityStateMessageRequest.EntityType.TRANSACTION,
                entityId,
                "COMPLETED",
                "Transaction completed successfully"
        );

        Message transactionResult = messageFactory.createEntityStateMessage(transactionRequest);
        assertEquals(OperationType.TRANSACTION_PROCESSING, transactionResult.getOperation());
        assertEquals("Transaction State Changed", transactionResult.getTitle());

        // Test USER entity type
        EntityStateMessageRequest userRequest = new EntityStateMessageRequest(
                EntityStateMessageRequest.EntityType.USER,
                entityId,
                "VERIFIED",
                "User verification completed"
        );

        Message userResult = messageFactory.createEntityStateMessage(userRequest);
        assertEquals(OperationType.PROFILE_UPDATE, userResult.getOperation());
        assertEquals("User State Changed", userResult.getTitle());

        // Test CARD entity type
        EntityStateMessageRequest cardRequest = new EntityStateMessageRequest(
                EntityStateMessageRequest.EntityType.CARD,
                entityId,
                "ACTIVATED",
                "Card activated successfully"
        );

        Message cardResult = messageFactory.createEntityStateMessage(cardRequest);
        assertEquals(OperationType.ACCOUNT_UPDATE, cardResult.getOperation());
        assertEquals("Card State Changed", cardResult.getTitle());
    }

    @Test
    void createEntityStateMessage_ShouldHandleMinimalRequest() {
        // Arrange
        EntityStateMessageRequest request = new EntityStateMessageRequest(
                EntityStateMessageRequest.EntityType.LOAN,
                entityId,
                "APPROVED",
                "Loan application approved"
        );
        // No optional fields set

        // Act
        Message result = messageFactory.createEntityStateMessage(request);

        // Assert
        assertNotNull(result);
        assertEquals(MessageType.ENTITY_STATE_NOTIFICATION, result.getType());
        assertEquals(SeverityLevel.INFO, result.getSeverity());
        assertEquals("Loan State Changed", result.getTitle());
        assertTrue(result.getContent().contains("APPROVED"));
        assertFalse(result.getContent().contains("Previous state"));
        
        // Check that optional metadata is not present
        assertNull(result.getMetadata("previousState"));
        assertNull(result.getMetadata("changeReason"));
        assertNull(result.getMetadata("changedBy"));
        assertNull(result.getUserId());
    }
}