package com.bank.fileupload.enums;

/**
 * Enumeration representing different audit actions that can be performed on documents.
 */
public enum AuditAction {
    /**
     * Document upload action
     */
    UPLOAD,
    
    /**
     * Document download action
     */
    DOWNLOAD,
    
    /**
     * Document deletion action
     */
    DELETE,
    
    /**
     * Document view/access action
     */
    VIEW,
    
    /**
     * Document approval action
     */
    APPROVE,
    
    /**
     * Document rejection action
     */
    REJECT
}