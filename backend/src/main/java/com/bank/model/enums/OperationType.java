package com.bank.model.enums;

/**
 * Enumeration representing different types of banking operations.
 * 
 * This enum defines the various banking operations that can trigger
 * message creation in the system, covering account management,
 * transactions, authentication, and user management scenarios.
 */
public enum OperationType {
    /**
     * Creating a new bank account
     */
    ACCOUNT_CREATION,
    
    /**
     * Updating existing account information
     */
    ACCOUNT_UPDATE,
    
    /**
     * Processing financial transactions
     */
    TRANSACTION_PROCESSING,
    
    /**
     * Money transfer operations
     */
    TRANSFER,
    
    /**
     * Payment processing operations
     */
    PAYMENT,
    
    /**
     * User login operations
     */
    LOGIN,
    
    /**
     * User logout operations
     */
    LOGOUT,
    
    /**
     * Password change operations
     */
    PASSWORD_CHANGE,
    
    /**
     * User profile update operations
     */
    PROFILE_UPDATE,
    
    /**
     * Account balance inquiry operations
     */
    BALANCE_INQUIRY,
    
    /**
     * Statement generation operations
     */
    STATEMENT_GENERATION
}