package com.bank.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating authentication-related messages.
 * 
 * This class represents the data required to create standardized
 * authentication response messages using the message factory pattern.
 */
public class AuthenticationMessageRequest {

    public enum AuthenticationResult {
        SUCCESS, FAILURE, LOCKED, EXPIRED
    }

    @NotNull(message = "Authentication result is required")
    @JsonProperty("authenticationResult")
    private AuthenticationResult authenticationResult;

    @NotBlank(message = "Username is required")
    @Size(max = 100, message = "Username cannot exceed 100 characters")
    @JsonProperty("username")
    private String username;

    @Size(max = 500, message = "Failure reason cannot exceed 500 characters")
    @JsonProperty("failureReason")
    private String failureReason;

    @Min(value = 0, message = "Attempt count cannot be negative")
    @JsonProperty("attemptCount")
    private Integer attemptCount;

    @Pattern(regexp = "^(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$", 
             message = "Invalid IP address format")
    @JsonProperty("ipAddress")
    private String ipAddress;

    // Constructors
    public AuthenticationMessageRequest() {}

    public AuthenticationMessageRequest(AuthenticationResult authenticationResult, String username) {
        this.authenticationResult = authenticationResult;
        this.username = username;
    }

    // Getters and Setters
    public AuthenticationResult getAuthenticationResult() {
        return authenticationResult;
    }

    public void setAuthenticationResult(AuthenticationResult authenticationResult) {
        this.authenticationResult = authenticationResult;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public Integer getAttemptCount() {
        return attemptCount;
    }

    public void setAttemptCount(Integer attemptCount) {
        this.attemptCount = attemptCount;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    @Override
    public String toString() {
        return "AuthenticationMessageRequest{" +
                "authenticationResult=" + authenticationResult +
                ", username='" + username + '\'' +
                ", attemptCount=" + attemptCount +
                ", ipAddress='" + ipAddress + '\'' +
                '}';
    }
}