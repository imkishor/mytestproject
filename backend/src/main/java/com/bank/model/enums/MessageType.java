package com.bank.model.enums;

/**
 * Enumeration representing different types of messages in the banking system.
 * 
 * This enum defines the various categories of messages that can be created
 * and managed through the API, supporting different operational scenarios
 * including authentication, authorization, validation, and notifications.
 */
public enum MessageType {
    /**
     * Messages related to user authentication processes
     */
    AUTHENTICATION,
    
    /**
     * Messages related to user authorization and access control
     */
    AUTHORIZATION,
    
    /**
     * Messages related to input validation and data verification
     */
    VALIDATION,
    
    /**
     * Messages confirming successful completion of operations
     */
    OPERATION_CONFIRMATION,
    
    /**
     * Messages notifying about entity state changes
     */
    ENTITY_STATE_NOTIFICATION,
    
    /**
     * System-generated notifications and alerts
     */
    SYSTEM_NOTIFICATION,
    
    /**
     * User-specific notifications and messages
     */
    USER_NOTIFICATION
}