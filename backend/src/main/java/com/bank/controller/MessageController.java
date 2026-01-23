package com.bank.controller;

import com.bank.dto.request.*;
import com.bank.dto.response.MessageListResponse;
import com.bank.dto.response.MessageResponse;
import com.bank.model.Message;
import com.bank.model.enums.MessageType;
import com.bank.model.enums.OperationType;
import com.bank.model.enums.SeverityLevel;
import com.bank.service.MessageFactory;
import com.bank.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for managing messages in the banking system.
 * 
 * This controller provides endpoints for creating, retrieving, and managing
 * messages across various operational scenarios including authentication,
 * authorization, validation, operation confirmations, and entity state notifications.
 */
@RestController
@RequestMapping("/messages")
@Tag(name = "Message Management", description = "Core message management operations")
@SecurityRequirement(name = "bearerAuth")
public class MessageController {

    private static final Logger logger = LoggerFactory.getLogger(MessageController.class);

    private final MessageService messageService;
    private final MessageFactory messageFactory;

    @Autowired
    public MessageController(MessageService messageService, MessageFactory messageFactory) {
        this.messageService = messageService;
        this.messageFactory = messageFactory;
    }

    @Operation(
        summary = "Create a new message response",
        description = "Creates a standardized message for various operation types including authentication, authorization, validation, and confirmations"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Message created successfully",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request - Invalid message data"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Authentication required"),
        @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<MessageResponse> createMessage(
            @Valid @RequestBody CreateMessageRequest request,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        // Set correlation ID for tracing
        if (correlationId != null) {
            MDC.put("correlationId", correlationId);
            if (request.getCorrelationId() == null) {
                request.setCorrelationId(UUID.fromString(correlationId));
            }
        } else {
            String generatedCorrelationId = UUID.randomUUID().toString();
            MDC.put("correlationId", generatedCorrelationId);
        }
        
        try {
            logger.info("Creating message: type={}, severity={}, operation={}", 
                       request.getType(), request.getSeverity(), request.getOperation());
            
            MessageResponse response = messageService.createMessage(request);
            
            logger.info("Message created successfully with ID: {}", response.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } finally {
            MDC.clear();
        }
    }

    @Operation(
        summary = "Retrieve messages",
        description = "Retrieves messages with optional filtering by type, severity, and operation"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Messages retrieved successfully",
                    content = @Content(schema = @Schema(implementation = MessageListResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request - Invalid query parameters"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Authentication required"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<MessageListResponse> getMessages(
            @Parameter(description = "Filter by message type")
            @RequestParam(required = false) MessageType type,
            
            @Parameter(description = "Filter by severity level")
            @RequestParam(required = false) SeverityLevel severity,
            
            @Parameter(description = "Filter by operation type")
            @RequestParam(required = false) OperationType operation,
            
            @Parameter(description = "Page number for pagination")
            @RequestParam(defaultValue = "0") @Min(0) int page,
            
            @Parameter(description = "Number of messages per page")
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        if (correlationId != null) {
            MDC.put("correlationId", correlationId);
        }
        
        try {
            logger.debug("Retrieving messages: type={}, severity={}, operation={}, page={}, size={}", 
                        type, severity, operation, page, size);
            
            MessageListResponse response = messageService.getMessages(type, severity, operation, page, size);
            
            logger.debug("Retrieved {} messages", response.getMessages().size());
            return ResponseEntity.ok(response);
            
        } finally {
            MDC.clear();
        }
    }

    @Operation(
        summary = "Get message by ID",
        description = "Retrieves a specific message by its unique identifier"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Message retrieved successfully",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
        @ApiResponse(responseCode = "404", description = "Message not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Authentication required"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/{messageId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<MessageResponse> getMessageById(
            @Parameter(description = "Unique identifier of the message")
            @PathVariable UUID messageId,
            
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        if (correlationId != null) {
            MDC.put("correlationId", correlationId);
        }
        
        try {
            logger.debug("Retrieving message by ID: {}", messageId);
            
            MessageResponse response = messageService.getMessageById(messageId);
            
            logger.debug("Message retrieved: {}", messageId);
            return ResponseEntity.ok(response);
            
        } finally {
            MDC.clear();
        }
    }

    @Operation(
        summary = "Create standardized authentication message",
        description = "Creates a standardized authentication response message using the message factory pattern"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Authentication message created successfully",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request - Invalid authentication data"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/factory/authentication")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MessageResponse> createAuthenticationMessage(
            @Valid @RequestBody AuthenticationMessageRequest request,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        if (correlationId != null) {
            MDC.put("correlationId", correlationId);
        }
        
        try {
            logger.info("Creating authentication message for user: {}, result: {}", 
                       request.getUsername(), request.getAuthenticationResult());
            
            Message message = messageFactory.createAuthenticationMessage(request);
            
            CreateMessageRequest createRequest = new CreateMessageRequest(
                message.getType(), message.getSeverity(), message.getOperation(),
                message.getTitle(), message.getContent()
            );
            createRequest.setMetadata(message.getMetadata());
            createRequest.setUserId(message.getUserId());
            createRequest.setCorrelationId(message.getCorrelationId());
            
            MessageResponse response = messageService.createMessage(createRequest);
            
            logger.info("Authentication message created with ID: {}", response.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } finally {
            MDC.clear();
        }
    }

    @Operation(
        summary = "Create standardized authorization message",
        description = "Creates a standardized authorization response message using the message factory pattern"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Authorization message created successfully",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request - Invalid authorization data"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/factory/authorization")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MessageResponse> createAuthorizationMessage(
            @Valid @RequestBody AuthorizationMessageRequest request,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        if (correlationId != null) {
            MDC.put("correlationId", correlationId);
        }
        
        try {
            logger.info("Creating authorization message for resource: {}, action: {}, result: {}", 
                       request.getResource(), request.getAction(), request.getAuthorizationResult());
            
            Message message = messageFactory.createAuthorizationMessage(request);
            
            CreateMessageRequest createRequest = new CreateMessageRequest(
                message.getType(), message.getSeverity(), message.getOperation(),
                message.getTitle(), message.getContent()
            );
            createRequest.setMetadata(message.getMetadata());
            createRequest.setUserId(message.getUserId());
            createRequest.setCorrelationId(message.getCorrelationId());
            
            MessageResponse response = messageService.createMessage(createRequest);
            
            logger.info("Authorization message created with ID: {}", response.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } finally {
            MDC.clear();
        }
    }

    @Operation(
        summary = "Create standardized validation message",
        description = "Creates a standardized validation error message using the message factory pattern"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Validation message created successfully",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request - Invalid validation data"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/factory/validation")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<MessageResponse> createValidationMessage(
            @Valid @RequestBody ValidationMessageRequest request,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        if (correlationId != null) {
            MDC.put("correlationId", correlationId);
        }
        
        try {
            logger.info("Creating validation message for field: {}, errors: {}", 
                       request.getFieldName(), request.getValidationErrors().size());
            
            Message message = messageFactory.createValidationMessage(request);
            
            CreateMessageRequest createRequest = new CreateMessageRequest(
                message.getType(), message.getSeverity(), message.getOperation(),
                message.getTitle(), message.getContent()
            );
            createRequest.setMetadata(message.getMetadata());
            createRequest.setUserId(message.getUserId());
            createRequest.setCorrelationId(message.getCorrelationId());
            
            MessageResponse response = messageService.createMessage(createRequest);
            
            logger.info("Validation message created with ID: {}", response.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } finally {
            MDC.clear();
        }
    }

    @Operation(
        summary = "Create standardized operation confirmation message",
        description = "Creates a standardized operation confirmation message using the message factory pattern"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Operation confirmation message created successfully",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request - Invalid operation data"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/factory/operation-confirmation")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<MessageResponse> createOperationConfirmationMessage(
            @Valid @RequestBody OperationConfirmationMessageRequest request,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        if (correlationId != null) {
            MDC.put("correlationId", correlationId);
        }
        
        try {
            logger.info("Creating operation confirmation message for operation: {}, type: {}, status: {}", 
                       request.getOperationId(), request.getOperationType(), request.getStatus());
            
            Message message = messageFactory.createOperationConfirmationMessage(request);
            
            CreateMessageRequest createRequest = new CreateMessageRequest(
                message.getType(), message.getSeverity(), message.getOperation(),
                message.getTitle(), message.getContent()
            );
            createRequest.setMetadata(message.getMetadata());
            createRequest.setUserId(message.getUserId());
            createRequest.setCorrelationId(message.getCorrelationId());
            
            MessageResponse response = messageService.createMessage(createRequest);
            
            logger.info("Operation confirmation message created with ID: {}", response.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } finally {
            MDC.clear();
        }
    }

    @Operation(
        summary = "Create entity state notification message",
        description = "Creates a message to notify about entity state changes in the banking system"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Entity state message created successfully",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request - Invalid entity state data"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/entity-state")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MessageResponse> createEntityStateMessage(
            @Valid @RequestBody EntityStateMessageRequest request,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        if (correlationId != null) {
            MDC.put("correlationId", correlationId);
        }
        
        try {
            logger.info("Creating entity state message for entity: {} ({}), state change: {}", 
                       request.getEntityId(), request.getEntityType(), request.getStateChange());
            
            Message message = messageFactory.createEntityStateMessage(request);
            
            CreateMessageRequest createRequest = new CreateMessageRequest(
                message.getType(), message.getSeverity(), message.getOperation(),
                message.getTitle(), message.getContent()
            );
            createRequest.setMetadata(message.getMetadata());
            createRequest.setUserId(message.getUserId());
            createRequest.setCorrelationId(message.getCorrelationId());
            
            MessageResponse response = messageService.createMessage(createRequest);
            
            logger.info("Entity state message created with ID: {}", response.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } finally {
            MDC.clear();
        }
    }
}