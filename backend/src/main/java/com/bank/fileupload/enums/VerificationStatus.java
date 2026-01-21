package com.bank.fileupload.enums;

/**
 * Enumeration representing the verification status of uploaded documents.
 */
public enum VerificationStatus {
    /**
     * Document is pending verification
     */
    PENDING,
    
    /**
     * Document has been approved
     */
    APPROVED,
    
    /**
     * Document has been rejected
     */
    REJECTED,
    
    /**
     * Document has expired
     */
    EXPIRED
}