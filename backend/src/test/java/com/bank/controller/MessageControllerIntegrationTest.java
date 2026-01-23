package com.bank.controller;

import com.bank.dto.request.CreateMessageRequest;
import com.bank.dto.request.AuthenticationMessageRequest;
import com.bank.dto.response.MessageResponse;
import com.bank.model.enums.MessageType;
import com.bank.model.enums.OperationType;
import com.bank.model.enums.SeverityLevel;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for MessageController.
 * 
 * This test class covers the complete request-response cycle for
 * message management endpoints, including authentication, validation,
 * and database interactions.
 */
@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@Transactional
class MessageControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "USER")
    void createMessage_ShouldReturnCreatedMessage_WhenValidRequest() throws Exception {
        // Arrange
        CreateMessageRequest request = new CreateMessageRequest(
                MessageType.AUTHENTICATION,
                SeverityLevel.SUCCESS,
                OperationType.LOGIN,
                "Login Successful",
                "User has been successfully authenticated."
        );
        request.setUserId(UUID.randomUUID());
        request.setCorrelationId(UUID.randomUUID());

        // Act & Assert
        mockMvc.perform(post("/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("X-Correlation-ID", UUID.randomUUID().toString()))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.type").value("AUTHENTICATION"))
                .andExpect(jsonPath("$.severity").value("SUCCESS"))
                .andExpect(jsonPath("$.operation").value("LOGIN"))
                .andExpect(jsonPath("$.title").value("Login Successful"))
                .andExpect(jsonPath("$.content").value("User has been successfully authenticated."))
                .andExpected(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.userId").value(request.getUserId().toString()))
                .andExpect(jsonPath("$.correlationId").value(request.getCorrelationId().toString()));
    }

    @Test
    @WithMockUser(roles = "USER")
    void createMessage_ShouldReturnBadRequest_WhenInvalidRequest() throws Exception {
        // Arrange - missing required fields
        CreateMessageRequest request = new CreateMessageRequest();
        request.setTitle(""); // Empty title
        // Missing type, severity, operation, content

        // Act & Assert
        mockMvc.perform(post("/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("Request validation failed"))
                .andExpect(jsonPath("$.validationErrors").isArray())
                .andExpect(jsonPath("$.validationErrors", hasSize(greaterThan(0))));
    }

    @Test
    void createMessage_ShouldReturnUnauthorized_WhenNotAuthenticated() throws Exception {
        // Arrange
        CreateMessageRequest request = new CreateMessageRequest(
                MessageType.AUTHENTICATION,
                SeverityLevel.SUCCESS,
                OperationType.LOGIN,
                "Login Successful",
                "User has been successfully authenticated."
        );

        // Act & Assert
        mockMvc.perform(post("/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getMessages_ShouldReturnPaginatedMessages_WhenValidRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/messages")
                        .param("page", "0")
                        .param("size", "10")
                        .header("X-Correlation-ID", UUID.randomUUID().toString()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.messages").isArray())
                .andExpect(jsonPath("$.totalElements").isNumber())
                .andExpect(jsonPath("$.totalPages").isNumber())
                .andExpect(jsonPath("$.currentPage").value(0))
                .andExpect(jsonPath("$.pageSize").value(10));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getMessages_ShouldReturnFilteredMessages_WhenFiltersApplied() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/messages")
                        .param("type", "AUTHENTICATION")
                        .param("severity", "SUCCESS")
                        .param("operation", "LOGIN")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.messages").isArray())
                .andExpect(jsonPath("$.currentPage").value(0))
                .andExpect(jsonPath("$.pageSize").value(20));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getMessages_ShouldReturnBadRequest_WhenInvalidPageSize() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/messages")
                        .param("page", "0")
                        .param("size", "150")) // Exceeds max page size
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getMessageById_ShouldReturnNotFound_WhenMessageDoesNotExist() throws Exception {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();

        // Act & Assert
        mockMvc.perform(get("/messages/{messageId}", nonExistentId)
                        .header("X-Correlation-ID", UUID.randomUUID().toString()))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("MESSAGE_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value(containsString(nonExistentId.toString())));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getMessageById_ShouldReturnBadRequest_WhenInvalidUUID() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/messages/{messageId}", "invalid-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("INVALID_PARAMETER_TYPE"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createAuthenticationMessage_ShouldReturnCreatedMessage_WhenValidRequest() throws Exception {
        // Arrange
        AuthenticationMessageRequest request = new AuthenticationMessageRequest(
                AuthenticationMessageRequest.AuthenticationResult.SUCCESS,
                "john.doe"
        );
        request.setIpAddress("192.168.1.100");

        // Act & Assert
        mockMvc.perform(post("/messages/factory/authentication")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("X-Correlation-ID", UUID.randomUUID().toString()))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.type").value("AUTHENTICATION"))
                .andExpect(jsonPath("$.severity").value("SUCCESS"))
                .andExpect(jsonPath("$.operation").value("LOGIN"))
                .andExpect(jsonPath("$.title").value("Authentication Successful"))
                .andExpect(jsonPath("$.content").value(containsString("john.doe")))
                .andExpect(jsonPath("$.content").value(containsString("successfully authenticated")));
    }

    @Test
    @WithMockUser(roles = "USER") // Not ADMIN role
    void createAuthenticationMessage_ShouldReturnForbidden_WhenInsufficientRole() throws Exception {
        // Arrange
        AuthenticationMessageRequest request = new AuthenticationMessageRequest(
                AuthenticationMessageRequest.AuthenticationResult.SUCCESS,
                "john.doe"
        );

        // Act & Assert
        mockMvc.perform(post("/messages/factory/authentication")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("ACCESS_DENIED"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createAuthenticationMessage_ShouldReturnBadRequest_WhenInvalidRequest() throws Exception {
        // Arrange - missing required fields
        AuthenticationMessageRequest request = new AuthenticationMessageRequest();
        // Missing authenticationResult and username

        // Act & Assert
        mockMvc.perform(post("/messages/factory/authentication")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.validationErrors").isArray())
                .andExpect(jsonPath("$.validationErrors", hasSize(greaterThan(0))));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createAuthenticationMessage_ShouldHandleFailureResult() throws Exception {
        // Arrange
        AuthenticationMessageRequest request = new AuthenticationMessageRequest(
                AuthenticationMessageRequest.AuthenticationResult.FAILURE,
                "jane.smith"
        );
        request.setFailureReason("Invalid password");
        request.setAttemptCount(3);
        request.setIpAddress("192.168.1.101");

        // Act & Assert
        mockMvc.perform(post("/messages/factory/authentication")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.type").value("AUTHENTICATION"))
                .andExpect(jsonPath("$.severity").value("ERROR"))
                .andExpect(jsonPath("$.title").value("Authentication Failed"))
                .andExpect(jsonPath("$.content").value(containsString("jane.smith")))
                .andExpect(jsonPath("$.content").value(containsString("Invalid password")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createAuthenticationMessage_ShouldHandleLockedResult() throws Exception {
        // Arrange
        AuthenticationMessageRequest request = new AuthenticationMessageRequest(
                AuthenticationMessageRequest.AuthenticationResult.LOCKED,
                "bob.wilson"
        );

        // Act & Assert
        mockMvc.perform(post("/messages/factory/authentication")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.type").value("AUTHENTICATION"))
                .andExpect(jsonPath("$.severity").value("CRITICAL"))
                .andExpect(jsonPath("$.title").value("Account Locked"))
                .andExpect(jsonPath("$.content").value(containsString("bob.wilson")))
                .andExpect(jsonPath("$.content").value(containsString("locked")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createAuthenticationMessage_ShouldHandleExpiredResult() throws Exception {
        // Arrange
        AuthenticationMessageRequest request = new AuthenticationMessageRequest(
                AuthenticationMessageRequest.AuthenticationResult.EXPIRED,
                "alice.johnson"
        );

        // Act & Assert
        mockMvc.perform(post("/messages/factory/authentication")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.type").value("AUTHENTICATION"))
                .andExpect(jsonPath("$.severity").value("WARNING"))
                .andExpect(jsonPath("$.title").value("Credentials Expired"))
                .andExpect(jsonPath("$.content").value(containsString("alice.johnson")))
                .andExpect(jsonPath("$.content").value(containsString("expired")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createAuthenticationMessage_ShouldValidateIpAddress() throws Exception {
        // Arrange
        AuthenticationMessageRequest request = new AuthenticationMessageRequest(
                AuthenticationMessageRequest.AuthenticationResult.SUCCESS,
                "john.doe"
        );
        request.setIpAddress("invalid-ip"); // Invalid IP format

        // Act & Assert
        mockMvc.perform(post("/messages/factory/authentication")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.validationErrors").isArray())
                .andExpect(jsonPath("$.validationErrors[?(@.field == 'ipAddress')]").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createAuthenticationMessage_ShouldValidateAttemptCount() throws Exception {
        // Arrange
        AuthenticationMessageRequest request = new AuthenticationMessageRequest(
                AuthenticationMessageRequest.AuthenticationResult.FAILURE,
                "john.doe"
        );
        request.setAttemptCount(-1); // Invalid negative count

        // Act & Assert
        mockMvc.perform(post("/messages/factory/authentication")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.validationErrors").isArray())
                .andExpect(jsonPath("$.validationErrors[?(@.field == 'attemptCount')]").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createAuthenticationMessage_ShouldValidateUsernameLength() throws Exception {
        // Arrange
        AuthenticationMessageRequest request = new AuthenticationMessageRequest(
                AuthenticationMessageRequest.AuthenticationResult.SUCCESS,
                "a".repeat(101) // Exceeds 100 character limit
        );

        // Act & Assert
        mockMvc.perform(post("/messages/factory/authentication")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.validationErrors").isArray())
                .andExpect(jsonPath("$.validationErrors[?(@.field == 'username')]").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createAuthenticationMessage_ShouldValidateFailureReasonLength() throws Exception {
        // Arrange
        AuthenticationMessageRequest request = new AuthenticationMessageRequest(
                AuthenticationMessageRequest.AuthenticationResult.FAILURE,
                "john.doe"
        );
        request.setFailureReason("a".repeat(501)); // Exceeds 500 character limit

        // Act & Assert
        mockMvc.perform(post("/messages/factory/authentication")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.validationErrors").isArray())
                .andExpect(jsonPath("$.validationErrors[?(@.field == 'failureReason')]").exists());
    }
}