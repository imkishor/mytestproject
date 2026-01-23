package com.bank.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

/**
 * Request DTO for creating authorization-related messages.
 * 
 * This class represents the data required to create standardized
 * authorization response messages using the message factory pattern.
 */
public class AuthorizationMessageRequest {

    public enum AuthorizationResult {
        GRANTED, DENIED, INSUFFICIENT_PRIVILEGES
    }

    @NotNull(message = "Authorization result is required")
    @JsonProperty("authorizationResult")
    private AuthorizationResult authorizationResult;

    @NotBlank(message = "Resource is required")
    @Size(max = 200, message = "Resource cannot exceed 200 characters")
    @JsonProperty("resource")
    private String resource;

    @NotBlank(message = "Action is required")
    @Size(max = 100, message = "Action cannot exceed 100 characters")
    @JsonProperty("action")
    private String action;

    @JsonProperty("userId")
    private UUID userId;

    @JsonProperty("requiredPermissions")
    private List<String> requiredPermissions;

    // Constructors
    public AuthorizationMessageRequest() {}

    public AuthorizationMessageRequest(AuthorizationResult authorizationResult, String resource, String action) {
        this.authorizationResult = authorizationResult;
        this.resource = resource;
        this.action = action;
    }

    // Getters and Setters
    public AuthorizationResult getAuthorizationResult() {
        return authorizationResult;
    }

    public void setAuthorizationResult(AuthorizationResult authorizationResult) {
        this.authorizationResult = authorizationResult;
    }

    public String getResource() {
        return resource;
    }

    public void setResource(String resource) {
        this.resource = resource;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public List<String> getRequiredPermissions() {
        return requiredPermissions;
    }

    public void setRequiredPermissions(List<String> requiredPermissions) {
        this.requiredPermissions = requiredPermissions;
    }

    @Override
    public String toString() {
        return "AuthorizationMessageRequest{" +
                "authorizationResult=" + authorizationResult +
                ", resource='" + resource + '\'' +
                ", action='" + action + '\'' +
                ", userId=" + userId +
                ", requiredPermissions=" + requiredPermissions +
                '}';
    }
}