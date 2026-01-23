package com.bank.model.enums;

/**
 * Enumeration representing the status of messages in the banking system.
 * 
 * This enum defines the lifecycle states of messages,
 * helping to track their current state and manage their visibility.
 */
public enum MessageStatus {
    /**
     * Message is currently active and visible
     */
    ACTIVE,
    
    /**
     * Message has expired and is no longer relevant
     */
    EXPIRED,
    
    /**
     * Message has been acknowledged by the user
     */
    ACKNOWLEDGED,
    
    /**
     * Message has been dismissed by the user
     */
    DISMISSED
}