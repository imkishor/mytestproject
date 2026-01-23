package com.bank.model.enums;

/**
 * Enumeration representing the severity levels of messages in the banking system.
 * 
 * This enum defines the importance and urgency levels of messages,
 * helping to categorize and prioritize different types of communications.
 */
public enum SeverityLevel {
    /**
     * Informational messages providing general information
     */
    INFO,
    
    /**
     * Success messages indicating successful operations
     */
    SUCCESS,
    
    /**
     * Warning messages indicating potential issues or important notices
     */
    WARNING,
    
    /**
     * Error messages indicating failures or problems
     */
    ERROR,
    
    /**
     * Critical messages indicating severe issues requiring immediate attention
     */
    CRITICAL
}