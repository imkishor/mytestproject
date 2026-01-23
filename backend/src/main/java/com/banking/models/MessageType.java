package com.banking.models;

/**
 * Enumeration defining the standardized message types for API responses
 * Supporting multiple operation types as per the functional requirements
 */
public enum MessageType {
    /**
     * Authentication-related messages (login, logout, credential validation)
     */
    AUTHENTICATION,
    
    /**
     * Authorization messages (permission checks, access control)
     */
    AUTHORIZATION,
    
    /**
     * Validation messages (input validation, business rule validation)
     */
    VALIDATION,
    
    /**
     * Operation success confirmations
     */
    OPERATION_SUCCESS,
    
    /**
     * Entity state notifications (creation, update, deletion, existence)
     */
    ENTITY_STATE,
    
    /**
     * System error messages
     */
    SYSTEM_ERROR
}