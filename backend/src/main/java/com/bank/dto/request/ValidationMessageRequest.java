package com.bank.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request DTO for creating validation-related messages.
 * 
 * This class represents the data required to create standardized
 * validation error messages using the message factory pattern.
 */
public class ValidationMessageRequest {

    /**
     * Represents a single validation error.
     */
    public static class ValidationError {
        @NotBlank(message = "Error code is required")
        @JsonProperty("errorCode")
        private String errorCode;

        @NotBlank(message = "Error message is required")
        @JsonProperty("errorMessage")
        private String errorMessage;

        @JsonProperty("rejectedValue")
        private String rejectedValue;

        // Constructors
        public ValidationError() {}

        public ValidationError(String errorCode, String errorMessage) {
            this.errorCode = errorCode;
            this.errorMessage = errorMessage;
        }

        public ValidationError(String errorCode, String errorMessage, String rejectedValue) {
            this.errorCode = errorCode;
            this.errorMessage = errorMessage;
            this.rejectedValue = rejectedValue;
        }

        // Getters and Setters
        public String getErrorCode() {
            return errorCode;
        }

        public void setErrorCode(String errorCode) {
            this.errorCode = errorCode;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }

        public String getRejectedValue() {
            return rejectedValue;
        }

        public void setRejectedValue(String rejectedValue) {
            this.rejectedValue = rejectedValue;
        }

        @Override
        public String toString() {
            return "ValidationError{" +
                    "errorCode='" + errorCode + '\'' +
                    ", errorMessage='" + errorMessage + '\'' +
                    ", rejectedValue='" + rejectedValue + '\'' +
                    '}';
        }
    }

    @NotBlank(message = "Field name is required")
    @Size(max = 100, message = "Field name cannot exceed 100 characters")
    @JsonProperty("fieldName")
    private String fieldName;

    @NotEmpty(message = "Validation errors are required")
    @Valid
    @JsonProperty("validationErrors")
    private List<ValidationError> validationErrors;

    @JsonProperty("formId")
    private String formId;

    // Constructors
    public ValidationMessageRequest() {}

    public ValidationMessageRequest(String fieldName, List<ValidationError> validationErrors) {
        this.fieldName = fieldName;
        this.validationErrors = validationErrors;
    }

    // Getters and Setters
    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public List<ValidationError> getValidationErrors() {
        return validationErrors;
    }

    public void setValidationErrors(List<ValidationError> validationErrors) {
        this.validationErrors = validationErrors;
    }

    public String getFormId() {
        return formId;
    }

    public void setFormId(String formId) {
        this.formId = formId;
    }

    @Override
    public String toString() {
        return "ValidationMessageRequest{" +
                "fieldName='" + fieldName + '\'' +
                ", validationErrors=" + validationErrors +
                ", formId='" + formId + '\'' +
                '}';
    }
}