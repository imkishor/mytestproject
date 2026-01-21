package com.bank.fileupload.enums;

/**
 * Enumeration representing the different contexts for file uploads.
 * Each context has specific validation rules and processing workflows.
 */
public enum ContextType {
    /**
     * Payment-related document uploads
     */
    PAYMENT,
    
    /**
     * Beneficiary-related document uploads
     */
    BENEFICIARY
}